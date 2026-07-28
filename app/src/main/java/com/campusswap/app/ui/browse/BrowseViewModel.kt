package com.campusswap.app.ui.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class BrowseViewModel(itemRepository: ItemRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow(ALL_CATEGORIES_OPTION)

    val uiState: StateFlow<BrowseUiState> = combine(
        itemRepository.observeActiveItems(),
        _searchQuery,
        _selectedCategory
    ) { items, query, category ->
        val filtered = items.filter { item ->
            val matchesCategory = category == ALL_CATEGORIES_OPTION || item.category == category
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.description.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
        BrowseUiState(items = filtered, searchQuery = query, selectedCategory = category)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrowseUiState())

    fun onSearchQueryChange(query: String) = _searchQuery.update { query }
    fun onCategorySelected(category: String) = _selectedCategory.update { category }

    companion object {
        fun factory(itemRepository: ItemRepository) = viewModelFactory {
            initializer { BrowseViewModel(itemRepository) }
        }
    }
}
