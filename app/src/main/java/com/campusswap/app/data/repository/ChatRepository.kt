package com.campusswap.app.data.repository

import com.campusswap.app.data.model.ChatMessage
import com.campusswap.app.data.model.Conversation
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.remote.FirestoreChatDataSource
import kotlinx.coroutines.flow.Flow

/** Thin passthrough to [FirestoreChatDataSource] - no Room caching, messages/conversations
 * are low-volume and always viewed live, same as [ItemRepository]'s interests/offers. */
class ChatRepository(
    private val remoteDataSource: FirestoreChatDataSource
) {
    suspend fun getOrCreateConversation(item: Item, buyerId: String, buyerName: String): Conversation =
        remoteDataSource.getOrCreateConversation(item, buyerId, buyerName)

    fun observeConversation(conversationId: String): Flow<Conversation?> =
        remoteDataSource.observeConversation(conversationId)

    fun observeConversations(userId: String): Flow<List<Conversation>> =
        remoteDataSource.observeConversations(userId)

    fun observeMessages(conversationId: String): Flow<List<ChatMessage>> =
        remoteDataSource.observeMessages(conversationId)

    suspend fun sendMessage(conversationId: String, senderId: String, senderName: String, text: String) =
        remoteDataSource.sendMessage(conversationId, senderId, senderName, text)
}
