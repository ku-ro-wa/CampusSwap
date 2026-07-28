package com.campusswap.app.data.repository

import com.campusswap.app.data.local.ItemDao
import com.campusswap.app.data.local.toEntity
import com.campusswap.app.data.local.toItem
import com.campusswap.app.data.model.InterestEntry
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.model.ItemStatus
import com.campusswap.app.data.model.SwapOffer
import com.campusswap.app.data.model.SwapOfferStatus
import android.util.Log
import com.campusswap.app.data.remote.FirestoreItemDataSource
import com.campusswap.app.data.remote.StorageDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val TAG = "ItemRepository"

/**
 * Single source of truth for listings. UI reads only from Room (fast, offline-friendly);
 * [startActiveItemsSync] keeps Room in step with Firestore's real-time listener in the background.
 * Writes go to Firestore first, then mirror into Room so the UI updates immediately.
 */
class ItemRepository(
    private val itemDao: ItemDao,
    private val remoteDataSource: FirestoreItemDataSource,
    private val storageDataSource: StorageDataSource,
    private val externalScope: CoroutineScope
) {
    private var activeSyncJob: Job? = null

    fun observeActiveItems(): Flow<List<Item>> =
        itemDao.observeActiveItems().map { entities -> entities.map { it.toItem() } }

    fun observeItemsByUser(userId: String): Flow<List<Item>> =
        itemDao.observeItemsByUser(userId).map { entities -> entities.map { it.toItem() } }

    fun observeItem(itemId: String): Flow<Item?> =
        itemDao.observeItem(itemId).map { it?.toItem() }

    fun startActiveItemsSync() {
        if (activeSyncJob?.isActive == true) return
        activeSyncJob = externalScope.launch {
            remoteDataSource.observeActiveItems()
                .catch { e -> Log.e(TAG, "Active items sync from Firestore failed, keeping Room cache as-is", e) }
                .collect { items ->
                    itemDao.upsertAll(items.map { it.toEntity(System.currentTimeMillis()) })
                }
        }
    }

    suspend fun createItem(item: Item): String {
        val id = remoteDataSource.createItem(item)
        itemDao.upsert(item.copy(id = id).toEntity(System.currentTimeMillis()))
        return id
    }

    suspend fun updateItem(item: Item) {
        remoteDataSource.updateItem(item)
        itemDao.upsert(item.toEntity(System.currentTimeMillis()))
    }

    suspend fun deleteItem(item: Item) {
        remoteDataSource.deleteItem(item.id)
        item.imageUrl?.let { url ->
            runCatching { storageDataSource.deleteImage(url) }
        }
        itemDao.deleteById(item.id)
    }

    suspend fun markInterested(itemId: String, userId: String, userName: String) {
        remoteDataSource.markInterested(itemId, InterestEntry(userId, userName, System.currentTimeMillis()))
    }

    suspend fun unmarkInterested(itemId: String, userId: String) {
        remoteDataSource.unmarkInterested(itemId, userId)
    }

    fun observeInterests(itemId: String): Flow<List<InterestEntry>> =
        remoteDataSource.observeInterests(itemId)

    suspend fun uploadItemImage(ownerId: String, imageBytes: ByteArray): String =
        storageDataSource.uploadItemImage(ownerId, imageBytes)

    suspend fun createSwapOffer(
        itemId: String,
        offererId: String,
        offererName: String,
        offeredItemId: String,
        offeredItemTitle: String,
        cashAmount: Double?
    ): String = remoteDataSource.createSwapOffer(
        itemId,
        SwapOffer(
            offererId = offererId,
            offererName = offererName,
            offeredItemId = offeredItemId,
            offeredItemTitle = offeredItemTitle,
            cashAmount = cashAmount,
            timestamp = System.currentTimeMillis()
        )
    )

    fun observeSwapOffers(itemId: String): Flow<List<SwapOffer>> =
        remoteDataSource.observeSwapOffers(itemId)

    suspend fun declineSwapOffer(itemId: String, offerId: String) {
        remoteDataSource.updateSwapOfferStatus(itemId, offerId, SwapOfferStatus.DECLINED)
    }

    suspend fun acceptSwapOffer(targetItem: Item, offer: SwapOffer) {
        remoteDataSource.updateSwapOfferStatus(targetItem.id, offer.id, SwapOfferStatus.ACCEPTED)
        val now = System.currentTimeMillis()
        updateItem(targetItem.copy(status = ItemStatus.TRADED, updatedAt = now))
        val offeredItem = remoteDataSource.getItem(offer.offeredItemId) ?: return
        updateItem(offeredItem.copy(status = ItemStatus.TRADED, updatedAt = now))
    }
}
