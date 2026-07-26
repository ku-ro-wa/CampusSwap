package com.campusswap.app.ui.postitem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostItemViewModel(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostItemUiState())
    val uiState: StateFlow<PostItemUiState> = _uiState.asStateFlow()

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, errorMessage = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value, errorMessage = null) }
    fun onPriceChange(value: String) = _uiState.update { it.copy(price = value, errorMessage = null) }
    fun onCategoryChange(value: String) = _uiState.update { it.copy(category = value) }
    fun onConditionChange(value: String) = _uiState.update { it.copy(condition = value) }

    fun submit() {
        val state = _uiState.value
        val price = state.price.toDoubleOrNull()

        if (state.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a title") }
            return
        }
        if (price == null || price < 0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid price") }
            return
        }

        val userId = authRepository.currentUserId
        if (userId == null) {
            _uiState.update { it.copy(errorMessage = "You must be signed in to post an item") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val userName = authRepository.getCurrentUserName().orEmpty()
                val now = System.currentTimeMillis()
                itemRepository.createItem(
                    Item(
                        title = state.title.trim(),
                        description = state.description.trim(),
                        category = state.category,
                        price = price,
                        condition = state.condition,
                        postedBy = userId,
                        postedByName = userName,
                        createdAt = now,
                        updatedAt = now
                    )
                )
                _uiState.update { it.copy(isLoading = false, isDone = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Failed to post item") }
            }
        }
    }

    companion object {
        fun factory(itemRepository: ItemRepository, authRepository: AuthRepository) = viewModelFactory {
            initializer { PostItemViewModel(itemRepository, authRepository) }
        }
    }
}
