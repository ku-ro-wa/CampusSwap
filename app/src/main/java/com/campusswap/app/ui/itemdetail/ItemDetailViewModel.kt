package com.campusswap.app.ui.itemdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.model.ItemStatus
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class ActionState(val isInProgress: Boolean = false, val errorMessage: String? = null)

class ItemDetailViewModel(
    itemId: String,
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _actionState = MutableStateFlow(ActionState())

    val uiState: StateFlow<ItemDetailUiState> = combine(
        itemRepository.observeItem(itemId),
        itemRepository.observeInterests(itemId),
        _actionState
    ) { item, interests, actionState ->
        ItemDetailUiState(
            item = item,
            interests = interests,
            currentUserId = authRepository.currentUserId,
            isActionInProgress = actionState.isInProgress,
            errorMessage = actionState.errorMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ItemDetailUiState())

    fun toggleInterest() {
        val state = uiState.value
        val item = state.item ?: return
        val userId = state.currentUserId ?: return

        _actionState.update { it.copy(isInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                if (state.isInterested) {
                    itemRepository.unmarkInterested(item.id, userId)
                } else {
                    val userName = authRepository.getCurrentUserName().orEmpty()
                    itemRepository.markInterested(item.id, userId, userName)
                }
                _actionState.update { it.copy(isInProgress = false) }
            } catch (e: Exception) {
                _actionState.update { it.copy(isInProgress = false, errorMessage = e.message ?: "Something went wrong") }
            }
        }
    }

    fun markAsSold() {
        val item = uiState.value.item ?: return

        _actionState.update { it.copy(isInProgress = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                itemRepository.updateItem(item.copy(status = ItemStatus.SOLD, updatedAt = System.currentTimeMillis()))
                _actionState.update { it.copy(isInProgress = false) }
            } catch (e: Exception) {
                _actionState.update { it.copy(isInProgress = false, errorMessage = e.message ?: "Failed to mark as sold") }
            }
        }
    }

    companion object {
        fun factory(itemId: String, itemRepository: ItemRepository, authRepository: AuthRepository) = viewModelFactory {
            initializer { ItemDetailViewModel(itemId, itemRepository, authRepository) }
        }
    }
}
