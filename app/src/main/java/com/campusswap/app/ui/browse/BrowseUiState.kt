package com.campusswap.app.ui.browse

import com.campusswap.app.data.model.Item
import com.campusswap.app.ui.postitem.ITEM_CATEGORIES

const val ALL_CATEGORIES_OPTION = "All"
val CATEGORY_FILTER_OPTIONS = listOf(ALL_CATEGORIES_OPTION) + ITEM_CATEGORIES

data class BrowseUiState(
    val items: List<Item> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = ALL_CATEGORIES_OPTION
)
