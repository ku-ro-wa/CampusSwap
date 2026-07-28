package com.campusswap.app.data.repository

import com.campusswap.app.data.model.User
import com.campusswap.app.data.remote.FirestoreUserDataSource
import com.campusswap.app.data.remote.StorageDataSource

/** Single source of truth for user profiles. No Room caching - this doc has exactly one
 * reader/writer (the owner, on their own device), unlike [ItemRepository]'s multi-user data. */
class UserRepository(
    private val remoteDataSource: FirestoreUserDataSource,
    private val storageDataSource: StorageDataSource
) {
    suspend fun getUser(userId: String): User? = remoteDataSource.getUser(userId)

    suspend fun updateUser(user: User) = remoteDataSource.updateUser(user)

    suspend fun uploadProfilePhoto(userId: String, imageBytes: ByteArray): String =
        storageDataSource.uploadProfileImage(userId, imageBytes)
}
