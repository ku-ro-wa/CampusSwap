package com.campusswap.app.data.remote

import com.campusswap.app.data.model.InterestEntry
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.model.ItemStatus
import com.campusswap.app.data.model.SwapOffer
import com.campusswap.app.data.model.SwapOfferStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Talks to the `items` collection (and its `interests`/`offers` sub-collections) in Firestore.
 * Returns plain [Item]/[InterestEntry]/[SwapOffer] models - callers never see Firestore types.
 */
class FirestoreItemDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val itemsCollection get() = firestore.collection("items")

    fun observeActiveItems(): Flow<List<Item>> = callbackFlow {
        val registration = itemsCollection
            .whereEqualTo("status", ItemStatus.ACTIVE.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { it.toItem() }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    fun observeItemsByUser(userId: String): Flow<List<Item>> = callbackFlow {
        val registration = itemsCollection
            .whereEqualTo("postedBy", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { it.toItem() }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun getItem(itemId: String): Item? =
        itemsCollection.document(itemId).get().await().toItem()

    suspend fun createItem(item: Item): String {
        val docRef = itemsCollection.document()
        val withId = item.copy(id = docRef.id)
        docRef.set(withId.toFirestoreMap()).await()
        return docRef.id
    }

    suspend fun updateItem(item: Item) {
        itemsCollection.document(item.id).set(item.toFirestoreMap()).await()
    }

    suspend fun deleteItem(itemId: String) {
        itemsCollection.document(itemId).delete().await()
    }

    suspend fun markInterested(itemId: String, entry: InterestEntry) {
        itemsCollection.document(itemId)
            .collection("interests")
            .document(entry.userId)
            .set(
                mapOf(
                    "userId" to entry.userId,
                    "userName" to entry.userName,
                    "timestamp" to entry.timestamp
                )
            ).await()
    }

    suspend fun unmarkInterested(itemId: String, userId: String) {
        itemsCollection.document(itemId)
            .collection("interests")
            .document(userId)
            .delete()
            .await()
    }

    fun observeInterests(itemId: String): Flow<List<InterestEntry>> = callbackFlow {
        val registration = itemsCollection.document(itemId)
            .collection("interests")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val interests = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val userId = doc.getString("userId") ?: return@mapNotNull null
                    InterestEntry(
                        userId = userId,
                        userName = doc.getString("userName").orEmpty(),
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                }
                trySend(interests)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createSwapOffer(itemId: String, offer: SwapOffer): String {
        val docRef = itemsCollection.document(itemId).collection("offers").document()
        docRef.set(
            mapOf(
                "offererId" to offer.offererId,
                "offererName" to offer.offererName,
                "offeredItemId" to offer.offeredItemId,
                "offeredItemTitle" to offer.offeredItemTitle,
                "cashAmount" to offer.cashAmount,
                "status" to offer.status.name,
                "timestamp" to offer.timestamp
            )
        ).await()
        return docRef.id
    }

    suspend fun updateSwapOfferStatus(itemId: String, offerId: String, status: SwapOfferStatus) {
        itemsCollection.document(itemId)
            .collection("offers")
            .document(offerId)
            .update("status", status.name)
            .await()
    }

    fun observeSwapOffers(itemId: String): Flow<List<SwapOffer>> = callbackFlow {
        val registration = itemsCollection.document(itemId)
            .collection("offers")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val offers = snapshot?.documents.orEmpty().map { doc ->
                    SwapOffer(
                        id = doc.id,
                        offererId = doc.getString("offererId").orEmpty(),
                        offererName = doc.getString("offererName").orEmpty(),
                        offeredItemId = doc.getString("offeredItemId").orEmpty(),
                        offeredItemTitle = doc.getString("offeredItemTitle").orEmpty(),
                        cashAmount = doc.getDouble("cashAmount"),
                        status = SwapOfferStatus.fromString(doc.getString("status").orEmpty()),
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                }
                trySend(offers)
            }
        awaitClose { registration.remove() }
    }
}

private fun com.google.firebase.firestore.DocumentSnapshot.toItem(): Item? {
    if (!exists()) return null
    return Item(
        id = id,
        title = getString("title").orEmpty(),
        description = getString("description").orEmpty(),
        category = getString("category").orEmpty(),
        price = getDouble("price") ?: 0.0,
        condition = getString("condition").orEmpty(),
        imageUrl = getString("imageUrl"),
        postedBy = getString("postedBy").orEmpty(),
        postedByName = getString("postedByName").orEmpty(),
        status = ItemStatus.fromString(getString("status").orEmpty()),
        openToSwap = getBoolean("openToSwap") ?: false,
        swapPreferences = getString("swapPreferences"),
        createdAt = getLong("createdAt") ?: 0L,
        updatedAt = getLong("updatedAt") ?: 0L
    )
}

private fun Item.toFirestoreMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "title" to title,
    "description" to description,
    "category" to category,
    "price" to price,
    "condition" to condition,
    "imageUrl" to imageUrl,
    "postedBy" to postedBy,
    "postedByName" to postedByName,
    "status" to status.name,
    "openToSwap" to openToSwap,
    "swapPreferences" to swapPreferences,
    "createdAt" to createdAt,
    "updatedAt" to updatedAt
)
