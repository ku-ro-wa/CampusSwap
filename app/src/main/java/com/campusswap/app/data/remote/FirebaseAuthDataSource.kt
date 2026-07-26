package com.campusswap.app.data.remote

import com.campusswap.app.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthDataSource(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val currentUserId: String? get() = auth.currentUser?.uid

    fun observeAuthState(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): String {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        return result.user?.uid ?: error("Sign in succeeded but no user was returned")
    }

    suspend fun signUp(name: String, email: String, password: String): String {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("Sign up succeeded but no user was returned")

        val user = User(id = uid, name = name, email = email, createdAt = System.currentTimeMillis())
        firestore.collection("users").document(uid).set(
            mapOf(
                "name" to user.name,
                "email" to user.email,
                "createdAt" to user.createdAt
            )
        ).await()

        return uid
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun getCurrentUserName(): String? {
        val uid = currentUserId ?: return null
        return firestore.collection("users").document(uid).get().await().getString("name")
    }
}
