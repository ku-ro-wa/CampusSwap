package com.campusswap.app.ui.itemdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.model.ItemStatus
import com.campusswap.app.data.model.SwapOffer
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ChatRepository
import com.campusswap.app.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class LocalState(
    val isActionInProgress: Boolean = false,
    val errorMessage: String? = null,
    val makeOfferState: MakeOfferState = MakeOfferState(),
    val openConversationId: String? = null,
    val isDeleteDialogOpen: Boolean = false,
    val isDeleted: Boolean = false
)

class ItemDetailViewModel(
    private val itemId: String,
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _localState = MutableStateFlow(LocalState())

    private val myActiveItemsFlow = authRepository.currentUserId
        ?.let { itemRepository.observeItemsByUser(it) }
        ?: flowOf(emptyList())

    val uiState: StateFlow<ItemDetailUiState> = combine(
        itemRepository.observeItem(itemId),
        itemRepository.observeInterests(itemId),
        itemRepository.observeSwapOffers(itemId),
        myActiveItemsFlow,
        _localState
    ) { item, interests, swapOffers, myItems, local ->
        ItemDetailUiState(
            item = item,
            interests = interests,
            swapOffers = swapOffers,
            myActiveItems = myItems.filter { it.status == ItemStatus.ACTIVE && it.id != itemId },
            currentUserId = authRepository.currentUserId,
            isActionInProgress = local.isActionInProgress,
            errorMessage = local.errorMessage,
            makeOfferState = local.makeOfferState,
            openConversationId = local.openConversationId,
            isDeleteDialogOpen = local.isDeleteDialogOpen,
            isDeleted = local.isDeleted
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ItemDetailUiState())

    fun toggleInterest() {
        val state = uiState.value
        val item = state.item ?: return
        val userId = state.currentUserId ?: return

        _localState.update { it.copy(isActionInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                if (state.isInterested) {
                    itemRepository.unmarkInterested(item.id, userId)
                } else {
                    val userName = authRepository.getCurrentUserName().orEmpty()
                    itemRepository.markInterested(item.id, userId, userName)
                }
                _localState.update { it.copy(isActionInProgress = false) }
            } catch (e: Exception) {
                _localState.update { it.copy(isActionInProgress = false, errorMessage = e.message ?: "Something went wrong") }
            }
        }
    }

    fun markAsSold() {
        val item = uiState.value.item ?: return

        _localState.update { it.copy(isActionInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                itemRepository.updateItem(item.copy(status = ItemStatus.SOLD, updatedAt = System.currentTimeMillis()))
                _localState.update { it.copy(isActionInProgress = false) }
            } catch (e: Exception) {
                _localState.update { it.copy(isActionInProgress = false, errorMessage = e.message ?: "Failed to mark as sold") }
            }
        }
    }

    fun openMakeOfferDialog() = _localState.update {
        it.copy(makeOfferState = MakeOfferState(isDialogOpen = true))
    }

    fun dismissMakeOfferDialog() = _localState.update {
        it.copy(makeOfferState = MakeOfferState())
    }

    fun onOfferedItemSelected(itemId: String) = _localState.update {
        it.copy(makeOfferState = it.makeOfferState.copy(selectedOfferedItemId = itemId, errorMessage = null))
    }

    fun onCashAmountChange(text: String) = _localState.update {
        it.copy(makeOfferState = it.makeOfferState.copy(cashAmountText = text, errorMessage = null))
    }

    fun submitOffer() {
        val state = uiState.value
        val item = state.item ?: return
        val userId = state.currentUserId ?: return
        val offerState = state.makeOfferState

        val selectedItemId = offerState.selectedOfferedItemId
        val offeredItem = selectedItemId?.let { id -> state.myActiveItems.firstOrNull { it.id == id } }
        if (offeredItem == null) {
            _localState.update {
                it.copy(makeOfferState = it.makeOfferState.copy(errorMessage = "Select one of your items to offer"))
            }
            return
        }

        val cashText = offerState.cashAmountText.trim()
        val cashAmount = cashText.ifBlank { null }?.toDoubleOrNull()
        if (cashText.isNotEmpty() && cashAmount == null) {
            _localState.update {
                it.copy(makeOfferState = it.makeOfferState.copy(errorMessage = "Enter a valid cash amount"))
            }
            return
        }

        _localState.update {
            it.copy(makeOfferState = it.makeOfferState.copy(isSubmitting = true, errorMessage = null))
        }
        viewModelScope.launch {
            try {
                val userName = authRepository.getCurrentUserName().orEmpty()
                itemRepository.createSwapOffer(
                    itemId = item.id,
                    offererId = userId,
                    offererName = userName,
                    offeredItemId = offeredItem.id,
                    offeredItemTitle = offeredItem.title,
                    cashAmount = cashAmount
                )
                _localState.update { it.copy(makeOfferState = MakeOfferState()) }
            } catch (e: Exception) {
                _localState.update {
                    it.copy(
                        makeOfferState = it.makeOfferState.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "Failed to submit offer"
                        )
                    )
                }
            }
        }
    }

    fun acceptOffer(offer: SwapOffer) {
        val item = uiState.value.item ?: return
        _localState.update { it.copy(isActionInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                itemRepository.acceptSwapOffer(item, offer)
                _localState.update { it.copy(isActionInProgress = false) }
            } catch (e: Exception) {
                _localState.update { it.copy(isActionInProgress = false, errorMessage = e.message ?: "Failed to accept offer") }
            }
        }
    }

    fun declineOffer(offer: SwapOffer) {
        val item = uiState.value.item ?: return
        _localState.update { it.copy(isActionInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                itemRepository.declineSwapOffer(item.id, offer.id)
                _localState.update { it.copy(isActionInProgress = false) }
            } catch (e: Exception) {
                _localState.update { it.copy(isActionInProgress = false, errorMessage = e.message ?: "Failed to decline offer") }
            }
        }
    }

    fun messageSeller() {
        val item = uiState.value.item ?: return
        val userId = uiState.value.currentUserId ?: return

        _localState.update { it.copy(isActionInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val userName = authRepository.getCurrentUserName().orEmpty()
                val conversation = chatRepository.getOrCreateConversation(item, userId, userName)
                _localState.update { it.copy(isActionInProgress = false, openConversationId = conversation.id) }
            } catch (e: Exception) {
                _localState.update { it.copy(isActionInProgress = false, errorMessage = e.message ?: "Failed to start conversation") }
            }
        }
    }

    fun clearOpenConversation() = _localState.update { it.copy(openConversationId = null) }

    fun openDeleteDialog() = _localState.update { it.copy(isDeleteDialogOpen = true) }

    fun dismissDeleteDialog() = _localState.update { it.copy(isDeleteDialogOpen = false) }

    fun deleteItem() {
        val item = uiState.value.item ?: return
        _localState.update { it.copy(isActionInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                itemRepository.deleteItem(item)
                _localState.update { it.copy(isActionInProgress = false, isDeleteDialogOpen = false, isDeleted = true) }
            } catch (e: Exception) {
                _localState.update {
                    it.copy(
                        isActionInProgress = false,
                        isDeleteDialogOpen = false,
                        errorMessage = e.message ?: "Failed to delete listing"
                    )
                }
            }
        }
    }

    companion object {
        fun factory(
            itemId: String,
            itemRepository: ItemRepository,
            authRepository: AuthRepository,
            chatRepository: ChatRepository
        ) = viewModelFactory {
            initializer { ItemDetailViewModel(itemId, itemRepository, authRepository, chatRepository) }
        }
    }
}
