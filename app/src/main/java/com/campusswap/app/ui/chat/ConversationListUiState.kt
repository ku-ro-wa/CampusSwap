package com.campusswap.app.ui.chat

data class ConversationListItemUi(
    val conversationId: String,
    val itemTitle: String,
    val otherParticipantName: String,
    val lastMessageText: String
)

data class ConversationListUiState(
    val conversations: List<ConversationListItemUi> = emptyList(),
    val isLoading: Boolean = true
)
