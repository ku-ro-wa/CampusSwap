package com.campusswap.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ChatRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ConversationListViewModel(
    chatRepository: ChatRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val currentUserId = authRepository.currentUserId

    val uiState: StateFlow<ConversationListUiState> = (
        currentUserId?.let { chatRepository.observeConversations(it) } ?: flowOf(emptyList())
    ).map { conversations ->
        ConversationListUiState(
            conversations = conversations.map { conversation ->
                ConversationListItemUi(
                    conversationId = conversation.id,
                    itemTitle = conversation.itemTitle,
                    otherParticipantName = if (currentUserId == conversation.buyerId) {
                        conversation.sellerName
                    } else {
                        conversation.buyerName
                    },
                    lastMessageText = conversation.lastMessageText
                )
            },
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConversationListUiState())

    companion object {
        fun factory(chatRepository: ChatRepository, authRepository: AuthRepository) = viewModelFactory {
            initializer { ConversationListViewModel(chatRepository, authRepository) }
        }
    }
}
