package com.campusswap.app.ui.postitem

import android.net.Uri
import com.campusswap.app.data.model.Item

val ITEM_CATEGORIES = listOf("Textbooks", "Electronics", "Furniture", "Clothing", "Other")
val ITEM_CONDITIONS = listOf("New", "Like New", "Good", "Fair", "Poor")

data class PostItemUiState(
    val title: String = "",
    val description: String = "",
    val price: String = "",
    val category: String = ITEM_CATEGORIES.first(),
    val condition: String = ITEM_CONDITIONS.first(),
    val selectedImageUri: Uri? = null,
    val existingImageUrl: String? = null,
    val openToSwap: Boolean = false,
    val swapPreferences: String = "",
    val editingItem: Item? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDone: Boolean = false
) {
    val isEditMode: Boolean get() = editingItem != null
}
