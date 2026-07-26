package com.campusswap.app.data.repository

import com.campusswap.app.data.remote.FirebaseAuthDataSource
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val authDataSource: FirebaseAuthDataSource
) {
    val currentUserId: String? get() = authDataSource.currentUserId

    fun observeAuthState(): Flow<String?> = authDataSource.observeAuthState()

    suspend fun signIn(email: String, password: String): String =
        authDataSource.signIn(email, password)

    suspend fun signUp(name: String, email: String, password: String): String =
        authDataSource.signUp(name, email, password)

    fun signOut() = authDataSource.signOut()

    suspend fun getCurrentUserName(): String? = authDataSource.getCurrentUserName()
}
