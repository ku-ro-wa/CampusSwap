package com.campusswap.app.ui.itemdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.campusswap.app.data.model.ItemStatus
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    itemId: String,
    itemRepository: ItemRepository,
    authRepository: AuthRepository,
    onBack: () -> Unit,
    viewModel: ItemDetailViewModel = viewModel(
        factory = ItemDetailViewModel.factory(itemId, itemRepository, authRepository)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val item = uiState.item
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (item == null) {
                Text("Loading...")
            } else {
                Text(item.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(item.description)
                Spacer(Modifier.height(8.dp))
                Text("$${item.price} · ${item.condition} · ${item.category}")
                Text("Posted by ${item.postedByName}")
                if (item.status == ItemStatus.SOLD) {
                    Spacer(Modifier.height(8.dp))
                    Text("SOLD", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                }

                uiState.errorMessage?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(16.dp))

                if (uiState.isOwner) {
                    Text("Interested (${uiState.interests.size})", style = MaterialTheme.typography.titleMedium)
                    if (uiState.interests.isEmpty()) {
                        Text("No one has expressed interest yet.")
                    } else {
                        LazyColumn {
                            items(uiState.interests, key = { it.userId }) { interest ->
                                ListItem(headlineContent = { Text(interest.userName) })
                                HorizontalDivider()
                            }
                        }
                    }
                    if (item.status == ItemStatus.ACTIVE) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = viewModel::markAsSold,
                            enabled = !uiState.isActionInProgress,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Mark as Sold")
                        }
                    }
                } else if (item.status == ItemStatus.ACTIVE) {
                    if (uiState.isInterested) {
                        OutlinedButton(
                            onClick = viewModel::toggleInterest,
                            enabled = !uiState.isActionInProgress,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Remove Interest")
                        }
                    } else {
                        Button(
                            onClick = viewModel::toggleInterest,
                            enabled = !uiState.isActionInProgress,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("I'm Interested")
                        }
                    }
                }
            }
        }
    }
}
