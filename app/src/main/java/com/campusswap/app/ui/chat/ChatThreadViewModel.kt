package com.campusswap.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class LocalState(
    val draftText: String = "",
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

class ChatThreadViewModel(
    private val conversationId: String,
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _localState = MutableStateFlow(LocalState())
    private val currentUserId = authRepository.currentUserId

    val uiState: StateFlow<ChatThreadUiState> = combine(
        chatRepository.observeConversation(conversationId),
        chatRepository.observeMessages(conversationId),
        _localState
    ) { conversation, messages, local ->
        ChatThreadUiState(
            conversationId = conversationId,
            itemTitle = conversation?.itemTitle.orEmpty(),
            otherParticipantName = when {
                conversation == null -> ""
                currentUserId == conversation.buyerId -> conversation.sellerName
                else -> conversation.buyerName
            },
            messages = messages,
            currentUserId = currentUserId,
            draftText = local.draftText,
            isSending = local.isSending,
            errorMessage = local.errorMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChatThreadUiState())

    fun onDraftChange(value: String) = _localState.update { it.copy(draftText = value, errorMessage = null) }

    fun sendMessage() {
        val text = _localState.value.draftText.trim()
        val userId = currentUserId
        if (text.isBlank() || userId == null) return

        _localState.update { it.copy(isSending = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val userName = authRepository.getCurrentUserName().orEmpty()
                chatRepository.sendMessage(conversationId, userId, userName, text)
                _localState.update { it.copy(isSending = false, draftText = "") }
            } catch (e: Exception) {
                _localState.update { it.copy(isSending = false, errorMessage = e.message ?: "Failed to send message") }
            }
        }
    }

    companion object {
        fun factory(conversationId: String, chatRepository: ChatRepository, authRepository: AuthRepository) =
            viewModelFactory {
                initializer { ChatThreadViewModel(conversationId, chatRepository, authRepository) }
            }
    }
}
