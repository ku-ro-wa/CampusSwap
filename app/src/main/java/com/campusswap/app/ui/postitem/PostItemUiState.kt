package com.campusswap.app.ui.postitem

import android.net.Uri

val ITEM_CATEGORIES = listOf("Textbooks", "Electronics", "Furniture", "Clothing", "Other")
val ITEM_CONDITIONS = listOf("New", "Like New", "Good", "Fair", "Poor")

data class PostItemUiState(
    val title: String = "",
    val description: String = "",
    val price: String = "",
    val category: String = ITEM_CATEGORIES.first(),
    val condition: String = ITEM_CONDITIONS.first(),
    val selectedImageUri: Uri? = null,
    val openToSwap: Boolean = false,
    val swapPreferences: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDone: Boolean = false
)
