package com.campusswap.app.data.remote

import com.campusswap.app.data.model.User
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Talks to the `users` collection in Firestore for profile CRUD (separate concern from
 * [FirebaseAuthDataSource], which owns the auth session and the sign-up-time bootstrapping write).
 */
class FirestoreUserDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCollection get() = firestore.collection("users")

    suspend fun getUser(userId: String): User? =
        usersCollection.document(userId).get().await().toUser(userId)

    suspend fun updateUser(user: User) {
        usersCollection.document(user.id).set(user.toFirestoreMap()).await()
    }
}

private fun DocumentSnapshot.toUser(userId: String): User? {
    if (!exists()) return null
    return User(
        id = userId,
        name = getString("name").orEmpty(),
        email = getString("email").orEmpty(),
        major = getString("major"),
        photoUrl = getString("photoUrl"),
        createdAt = getLong("createdAt") ?: 0L
    )
}

private fun User.toFirestoreMap(): Map<String, Any?> = mapOf(
    "name" to name,
    "email" to email,
    "major" to major,
    "photoUrl" to photoUrl,
    "createdAt" to createdAt
)
