package com.campusswap.app.data.model

data class Conversation(
    val id: String = "",
    val itemId: String = "",
    val itemTitle: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val participantIds: List<String> = emptyList(),
    val lastMessageText: String = "",
    val lastMessageAt: Long = 0L,
    val createdAt: Long = 0L
)
