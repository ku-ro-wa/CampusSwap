package com.campusswap.app.ui.browse

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campusswap.app.data.repository.ItemRepository

// Search bar + category filter chips land here in the next build phase.
@Composable
fun BrowseScreen(itemRepository: ItemRepository, onItemClick: (String) -> Unit) {
    val items by itemRepository.observeActiveItems().collectAsStateWithLifecycle(initialValue = emptyList())

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Browse", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Text("No listings yet. Tap + to post the first one.")
        } else {
            LazyColumn {
                items(items, key = { it.id }) { item ->
                    ListItem(
                        headlineContent = { Text(item.title) },
                        supportingContent = { Text("$${item.price}") },
                        modifier = Modifier.clickable { onItemClick(item.id) }
                    )
                }
            }
        }
    }
}
