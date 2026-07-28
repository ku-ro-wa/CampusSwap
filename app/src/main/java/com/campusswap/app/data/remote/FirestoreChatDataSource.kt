package com.campusswap.app.data.remote

import com.campusswap.app.data.model.ChatMessage
import com.campusswap.app.data.model.Conversation
import com.campusswap.app.data.model.Item
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Talks to the top-level `conversations` collection (and its `messages` sub-collection) in
 * Firestore. Conversation IDs are deterministic (`"${itemId}_${buyerId}"`) so repeated
 * "Message Seller" taps reuse the same thread instead of duplicating it.
 */
class FirestoreChatDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val conversationsCollection get() = firestore.collection("conversations")

    suspend fun getOrCreateConversation(item: Item, buyerId: String, buyerName: String): Conversation {
        val conversationId = "${item.id}_$buyerId"
        val docRef = conversationsCollection.document(conversationId)

        val existing = docRef.get().await().toConversation()
        if (existing != null) return existing

        val conversation = Conversation(
            id = conversationId,
            itemId = item.id,
            itemTitle = item.title,
            buyerId = buyerId,
            buyerName = buyerName,
            sellerId = item.postedBy,
            sellerName = item.postedByName,
            participantIds = listOf(buyerId, item.postedBy),
            lastMessageText = "",
            lastMessageAt = System.currentTimeMillis(),
            createdAt = System.currentTimeMillis()
        )
        docRef.set(conversation.toFirestoreMap()).await()
        return conversation
    }

    fun observeConversation(conversationId: String): Flow<Conversation?> = callbackFlow {
        val registration = conversationsCollection.document(conversationId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toConversation())
            }
        awaitClose { registration.remove() }
    }

    fun observeConversations(userId: String): Flow<List<Conversation>> = callbackFlow {
        val registration = conversationsCollection
            .whereArrayContains("participantIds", userId)
            .orderBy("lastMessageAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val conversations = snapshot?.documents.orEmpty().mapNotNull { it.toConversation() }
                trySend(conversations)
            }
        awaitClose { registration.remove() }
    }

    fun observeMessages(conversationId: String): Flow<List<ChatMessage>> = callbackFlow {
        val registration = conversationsCollection.document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents.orEmpty().map { doc ->
                    ChatMessage(
                        id = doc.id,
                        senderId = doc.getString("senderId").orEmpty(),
                        senderName = doc.getString("senderName").orEmpty(),
                        text = doc.getString("text").orEmpty(),
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                }
                trySend(messages)
            }
        awaitClose { registration.remove() }
    }

    suspend fun sendMessage(conversationId: String, senderId: String, senderName: String, text: String) {
        val conversationRef = conversationsCollection.document(conversationId)
        val messageRef = conversationRef.collection("messages").document()
        val now = System.currentTimeMillis()

        firestore.batch()
            .set(
                messageRef,
                mapOf(
                    "senderId" to senderId,
                    "senderName" to senderName,
                    "text" to text,
                    "timestamp" to now
                )
            )
            .update(
                conversationRef,
                mapOf(
                    "lastMessageText" to text,
                    "lastMessageAt" to now
                )
            )
            .commit()
            .await()
    }
}

private fun DocumentSnapshot.toConversation(): Conversation? {
    if (!exists()) return null
    return Conversation(
        id = id,
        itemId = getString("itemId").orEmpty(),
        itemTitle = getString("itemTitle").orEmpty(),
        buyerId = getString("buyerId").orEmpty(),
        buyerName = getString("buyerName").orEmpty(),
        sellerId = getString("sellerId").orEmpty(),
        sellerName = getString("sellerName").orEmpty(),
        participantIds = (get("participantIds") as? List<*>)?.filterIsInstance<String>().orEmpty(),
        lastMessageText = getString("lastMessageText").orEmpty(),
        lastMessageAt = getLong("lastMessageAt") ?: 0L,
        createdAt = getLong("createdAt") ?: 0L
    )
}

private fun Conversation.toFirestoreMap(): Map<String, Any?> = mapOf(
    "itemId" to itemId,
    "itemTitle" to itemTitle,
    "buyerId" to buyerId,
    "buyerName" to buyerName,
    "sellerId" to sellerId,
    "sellerName" to sellerName,
    "participantIds" to participantIds,
    "lastMessageText" to lastMessageText,
    "lastMessageAt" to lastMessageAt,
    "createdAt" to createdAt
)
