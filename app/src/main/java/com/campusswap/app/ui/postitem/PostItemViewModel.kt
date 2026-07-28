package com.campusswap.app.ui.postitem

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import com.campusswap.app.util.compressImageForUpload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostItemViewModel(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository,
    private val appContext: Context,
    private val editItemId: String? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostItemUiState())
    val uiState: StateFlow<PostItemUiState> = _uiState.asStateFlow()

    init {
        val itemId = editItemId
        if (itemId != null) {
            viewModelScope.launch {
                itemRepository.observeItem(itemId).firstOrNull()?.let { item ->
                    _uiState.update {
                        it.copy(
                            title = item.title,
                            description = item.description,
                            price = item.price.toString(),
                            category = item.category,
                            condition = item.condition,
                            existingImageUrl = item.imageUrl,
                            openToSwap = item.openToSwap,
                            swapPreferences = item.swapPreferences.orEmpty(),
                            editingItem = item
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, errorMessage = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value, errorMessage = null) }
    fun onPriceChange(value: String) = _uiState.update { it.copy(price = value, errorMessage = null) }
    fun onCategoryChange(value: String) = _uiState.update { it.copy(category = value) }
    fun onConditionChange(value: String) = _uiState.update { it.copy(condition = value) }
    fun onImageSelected(uri: Uri?) = _uiState.update { it.copy(selectedImageUri = uri, errorMessage = null) }
    fun onOpenToSwapChange(value: Boolean) = _uiState.update { it.copy(openToSwap = value) }
    fun onSwapPreferencesChange(value: String) = _uiState.update { it.copy(swapPreferences = value) }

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
                val now = System.currentTimeMillis()
                val imageUri = state.selectedImageUri
                val imageUrl = if (imageUri != null) {
                    val bytes = compressImageForUpload(appContext, imageUri)
                    itemRepository.uploadItemImage(userId, bytes)
                } else {
                    state.existingImageUrl
                }
                val editingItem = state.editingItem
                if (editingItem != null) {
                    itemRepository.updateItem(
                        editingItem.copy(
                            title = state.title.trim(),
                            description = state.description.trim(),
                            category = state.category,
                            price = price,
                            condition = state.condition,
                            imageUrl = imageUrl,
                            openToSwap = state.openToSwap,
                            swapPreferences = state.swapPreferences.trim().ifBlank { null },
                            updatedAt = now
                        )
                    )
                } else {
                    val userName = authRepository.getCurrentUserName().orEmpty()
                    itemRepository.createItem(
                        Item(
                            title = state.title.trim(),
                            description = state.description.trim(),
                            category = state.category,
                            price = price,
                            condition = state.condition,
                            imageUrl = imageUrl,
                            postedBy = userId,
                            postedByName = userName,
                            openToSwap = state.openToSwap,
                            swapPreferences = state.swapPreferences.trim().ifBlank { null },
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                }
                _uiState.update { it.copy(isLoading = false, isDone = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Failed to post item") }
            }
        }
    }

    companion object {
        fun factory(
            itemRepository: ItemRepository,
            authRepository: AuthRepository,
            appContext: Context,
            editItemId: String? = null
        ) = viewModelFactory {
            initializer { PostItemViewModel(itemRepository, authRepository, appContext, editItemId) }
        }
    }
}
