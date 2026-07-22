package com.campusswap.app.ui.profile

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
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import kotlinx.coroutines.flow.flowOf

// Items the user marked "interested in" join this screen in the next build phase.
@Composable
fun MyListingsScreen(
    itemRepository: ItemRepository,
    authRepository: AuthRepository,
    onItemClick: (String) -> Unit
) {
    val userId = authRepository.currentUserId
    val itemsFlow = if (userId != null) itemRepository.observeItemsByUser(userId) else flowOf(emptyList())
    val items by itemsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Listings", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Text("You haven't posted anything yet.")
        } else {
            LazyColumn {
                items(items, key = { it.id }) { item ->
                    ListItem(
                        headlineContent = { Text(item.title) },
                        supportingContent = { Text(item.status.name) },
                        modifier = Modifier.clickable { onItemClick(item.id) }
                    )
                }
            }
        }
    }
}
