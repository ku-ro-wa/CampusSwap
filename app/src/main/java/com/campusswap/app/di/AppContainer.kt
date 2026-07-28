package com.campusswap.app.di

import android.content.Context
import com.campusswap.app.data.local.CampusSwapDatabase
import com.campusswap.app.data.remote.FirebaseAuthDataSource
import com.campusswap.app.data.remote.FirestoreChatDataSource
import com.campusswap.app.data.remote.FirestoreItemDataSource
import com.campusswap.app.data.remote.FirestoreUserDataSource
import com.campusswap.app.data.remote.StorageDataSource
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ChatRepository
import com.campusswap.app.data.repository.ItemRepository
import com.campusswap.app.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Manual DI container (no Hilt) - one instance lives on [com.campusswap.app.CampusSwapApp]
 * and hands out the repositories every screen's ViewModel is built from.
 */
class AppContainer(context: Context) {

    private val applicationScope = CoroutineScope(SupervisorJob())

    private val database = CampusSwapDatabase.getInstance(context)
    private val firestoreItemDataSource = FirestoreItemDataSource()
    private val firestoreUserDataSource = FirestoreUserDataSource()
    private val firestoreChatDataSource = FirestoreChatDataSource()
    private val firebaseAuthDataSource = FirebaseAuthDataSource()
    private val storageDataSource = StorageDataSource()

    val itemRepository = ItemRepository(
        itemDao = database.itemDao(),
        remoteDataSource = firestoreItemDataSource,
        storageDataSource = storageDataSource,
        externalScope = applicationScope
    )

    val authRepository = AuthRepository(firebaseAuthDataSource)

    val userRepository = UserRepository(firestoreUserDataSource, storageDataSource)

    val chatRepository = ChatRepository(firestoreChatDataSource)
}
