package com.campusswap.app.ui.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ChatRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationListScreen(
    chatRepository: ChatRepository,
    authRepository: AuthRepository,
    onBack: () -> Unit,
    onConversationClick: (String) -> Unit,
    viewModel: ConversationListViewModel = viewModel(
        factory = ConversationListViewModel.factory(chatRepository, authRepository)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Conversations") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.conversations.isEmpty() && !uiState.isLoading) {
            Text("No conversations yet.", modifier = Modifier.padding(padding).padding(16.dp))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(uiState.conversations, key = { it.conversationId }) { conversation ->
                    ListItem(
                        headlineContent = { Text(conversation.otherParticipantName) },
                        supportingContent = { Text(conversation.itemTitle) },
                        trailingContent = { Text(conversation.lastMessageText) },
                        modifier = Modifier.clickable { onConversationClick(conversation.conversationId) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
