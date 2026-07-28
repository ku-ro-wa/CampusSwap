package com.campusswap.app.data.remote

import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Uploads item photos to Firebase Storage. Returns plain download URL strings -
 * callers never see Storage types.
 */
class StorageDataSource(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    suspend fun uploadItemImage(ownerId: String, imageBytes: ByteArray): String {
        val ref = storage.reference.child("item_images/$ownerId/${UUID.randomUUID()}.jpg")
        ref.putBytes(imageBytes).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun uploadProfileImage(userId: String, imageBytes: ByteArray): String {
        val ref = storage.reference.child("profile_images/$userId.jpg")
        ref.putBytes(imageBytes).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun deleteImage(imageUrl: String) {
        storage.getReferenceFromUrl(imageUrl).delete().await()
    }
}
