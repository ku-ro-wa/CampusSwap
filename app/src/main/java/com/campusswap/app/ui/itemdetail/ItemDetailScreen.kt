package com.campusswap.app.ui.itemdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.model.ItemStatus
import com.campusswap.app.data.model.SwapOfferStatus
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ChatRepository
import com.campusswap.app.data.repository.ItemRepository
import com.campusswap.app.ui.common.DropdownField
import com.campusswap.app.ui.common.FullscreenImageDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    itemId: String,
    itemRepository: ItemRepository,
    authRepository: AuthRepository,
    chatRepository: ChatRepository,
    onBack: () -> Unit,
    onMessageSeller: (String) -> Unit,
    onEdit: (String) -> Unit,
    viewModel: ItemDetailViewModel = viewModel(
        factory = ItemDetailViewModel.factory(itemId, itemRepository, authRepository, chatRepository)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFullscreenPhoto by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.openConversationId) {
        uiState.openConversationId?.let { conversationId ->
            onMessageSeller(conversationId)
            viewModel.clearOpenConversation()
        }
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }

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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .let { base -> if (item.imageUrl != null) base.clickable { showFullscreenPhoto = true } else base },
                    contentAlignment = Alignment.Center
                ) {
                    val imageUrl = item.imageUrl
                    if (imageUrl != null) {
                        // Fit (not Crop) so the whole photo is visible regardless of its aspect
                        // ratio - a portrait cover no longer gets cropped down to its middle band.
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = { showFullscreenPhoto = true },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(
                                Icons.Default.Fullscreen,
                                contentDescription = "View photo fullscreen",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Icon(Icons.Default.Image, contentDescription = null)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(item.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(item.description)
                Spacer(Modifier.height(8.dp))
                Text("₱${item.price} · ${item.condition} · ${item.category}")
                Text("Posted by ${item.postedByName}")
                if (item.openToSwap) {
                    Spacer(Modifier.height(8.dp))
                    AssistChip(onClick = {}, label = { Text("Open to swap") })
                    item.swapPreferences?.takeIf { it.isNotBlank() }?.let { preferences ->
                        Spacer(Modifier.height(4.dp))
                        Text("Looking for: $preferences")
                    }
                }
                if (item.status != ItemStatus.ACTIVE) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        item.status.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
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
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onEdit(item.id) },
                            enabled = !uiState.isActionInProgress,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Edit Listing")
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("Swap Offers (${uiState.swapOffers.size})", style = MaterialTheme.typography.titleMedium)
                    if (uiState.swapOffers.isEmpty()) {
                        Text("No swap offers yet.")
                    } else {
                        LazyColumn {
                            items(uiState.swapOffers, key = { it.id }) { offer ->
                                ListItem(
                                    headlineContent = { Text(offer.offeredItemTitle) },
                                    supportingContent = {
                                        val cashLine = offer.cashAmount?.let { " + ₱$it" }.orEmpty()
                                        Text("${offer.offererName}$cashLine · ${offer.status.name}")
                                    },
                                    trailingContent = {
                                        if (offer.status == SwapOfferStatus.PENDING && item.status == ItemStatus.ACTIVE) {
                                            Row {
                                                TextButton(
                                                    onClick = { viewModel.acceptOffer(offer) },
                                                    enabled = !uiState.isActionInProgress
                                                ) {
                                                    Text("Accept")
                                                }
                                                TextButton(
                                                    onClick = { viewModel.declineOffer(offer) },
                                                    enabled = !uiState.isActionInProgress
                                                ) {
                                                    Text("Decline")
                                                }
                                            }
                                        }
                                    }
                                )
                                HorizontalDivider()
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = viewModel::openDeleteDialog,
                        enabled = !uiState.isActionInProgress,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete Listing")
                    }
                } else {
                    if (item.status == ItemStatus.ACTIVE) {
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

                        if (uiState.canMakeOffer) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = viewModel::openMakeOfferDialog,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Make an Offer")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    OutlinedButton(
                        onClick = viewModel::messageSeller,
                        enabled = !uiState.isActionInProgress,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Message Seller")
                    }
                }

                if (uiState.makeOfferState.isDialogOpen) {
                    MakeOfferDialog(
                        myActiveItems = uiState.myActiveItems,
                        selectedOfferedItemId = uiState.makeOfferState.selectedOfferedItemId,
                        cashAmountText = uiState.makeOfferState.cashAmountText,
                        isSubmitting = uiState.makeOfferState.isSubmitting,
                        errorMessage = uiState.makeOfferState.errorMessage,
                        onItemSelected = viewModel::onOfferedItemSelected,
                        onCashAmountChange = viewModel::onCashAmountChange,
                        onConfirm = viewModel::submitOffer,
                        onDismiss = viewModel::dismissMakeOfferDialog
                    )
                }

                if (uiState.isDeleteDialogOpen) {
                    AlertDialog(
                        onDismissRequest = viewModel::dismissDeleteDialog,
                        title = { Text("Delete this listing?") },
                        text = { Text("This can't be undone.") },
                        confirmButton = {
                            TextButton(onClick = viewModel::deleteItem, enabled = !uiState.isActionInProgress) {
                                Text("Delete")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = viewModel::dismissDeleteDialog) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }

    if (showFullscreenPhoto) {
        uiState.item?.imageUrl?.let { imageUrl ->
            FullscreenImageDialog(model = imageUrl, onDismiss = { showFullscreenPhoto = false })
        }
    }
}

@Composable
private fun MakeOfferDialog(
    myActiveItems: List<Item>,
    selectedOfferedItemId: String?,
    cashAmountText: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onItemSelected: (String) -> Unit,
    onCashAmountChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Make an Offer") },
        text = {
            Column {
                if (myActiveItems.isEmpty()) {
                    Text("You don't have any active listings to offer.")
                } else {
                    val selectedTitle = myActiveItems.firstOrNull { it.id == selectedOfferedItemId }?.title.orEmpty()
                    DropdownField(
                        label = "Your item to offer",
                        selected = selectedTitle,
                        options = myActiveItems.map { it.title },
                        onSelected = { title ->
                            myActiveItems.firstOrNull { it.title == title }?.let { onItemSelected(it.id) }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cashAmountText,
                        onValueChange = onCashAmountChange,
                        label = { Text("Cash top-up (₱, optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                errorMessage?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isSubmitting && myActiveItems.isNotEmpty()) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
