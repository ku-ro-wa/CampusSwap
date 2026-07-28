package com.campusswap.app.ui.chat

import com.campusswap.app.data.model.ChatMessage

data class ChatThreadUiState(
    val conversationId: String = "",
    val itemTitle: String = "",
    val otherParticipantName: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val currentUserId: String? = null,
    val draftText: String = "",
    val isSending: Boolean = false,
    val errorMessage: String? = null
)
