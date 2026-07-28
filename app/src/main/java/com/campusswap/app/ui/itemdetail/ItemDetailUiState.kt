package com.campusswap.app.ui.itemdetail

import com.campusswap.app.data.model.InterestEntry
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.model.ItemStatus
import com.campusswap.app.data.model.SwapOffer

data class MakeOfferState(
    val isDialogOpen: Boolean = false,
    val selectedOfferedItemId: String? = null,
    val cashAmountText: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

data class ItemDetailUiState(
    val item: Item? = null,
    val interests: List<InterestEntry> = emptyList(),
    val swapOffers: List<SwapOffer> = emptyList(),
    val myActiveItems: List<Item> = emptyList(),
    val currentUserId: String? = null,
    val isActionInProgress: Boolean = false,
    val errorMessage: String? = null,
    val makeOfferState: MakeOfferState = MakeOfferState(),
    val openConversationId: String? = null,
    val isDeleteDialogOpen: Boolean = false,
    val isDeleted: Boolean = false
) {
    val isOwner: Boolean get() = item != null && currentUserId != null && item.postedBy == currentUserId
    val isInterested: Boolean get() = interests.any { it.userId == currentUserId }
    val canMakeOffer: Boolean
        get() = item != null && !isOwner && item.status == ItemStatus.ACTIVE && item.openToSwap
}
