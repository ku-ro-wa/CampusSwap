package com.campusswap.app.ui.itemdetail

import com.campusswap.app.data.model.InterestEntry
import com.campusswap.app.data.model.Item

data class ItemDetailUiState(
    val item: Item? = null,
    val interests: List<InterestEntry> = emptyList(),
    val currentUserId: String? = null,
    val isActionInProgress: Boolean = false,
    val errorMessage: String? = null
) {
    val isOwner: Boolean get() = item != null && currentUserId != null && item.postedBy == currentUserId
    val isInterested: Boolean get() = interests.any { it.userId == currentUserId }
}
