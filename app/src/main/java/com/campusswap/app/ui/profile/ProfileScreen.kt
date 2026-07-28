package com.campusswap.app.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.campusswap.app.BuildConfig
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import com.campusswap.app.data.repository.UserRepository

@Composable
fun ProfileScreen(
    userRepository: UserRepository,
    authRepository: AuthRepository,
    itemRepository: ItemRepository,
    onConversationsClick: () -> Unit,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.factory(
            userRepository,
            authRepository,
            itemRepository,
            LocalContext.current.applicationContext
        )
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> viewModel.onPhotoSelected(uri) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineSmall)

        if (uiState.isLoading) {
            Text("Loading...")
        } else {
            val avatarModifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)

            Box(
                modifier = if (uiState.isEditing) {
                    avatarModifier.clickable {
                        pickImage.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                } else {
                    avatarModifier
                },
                contentAlignment = Alignment.Center
            ) {
                val photoModel = if (uiState.isEditing) uiState.editSelectedImageUri ?: uiState.photoUrl else uiState.photoUrl
                if (photoModel != null) {
                    AsyncImage(
                        model = photoModel,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(48.dp))
                }
            }

            if (uiState.isEditing) {
                OutlinedTextField(
                    value = uiState.editName,
                    onValueChange = viewModel::onEditNameChange,
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uiState.editMajor,
                    onValueChange = viewModel::onEditMajorChange,
                    label = { Text("Major") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(uiState.email, style = MaterialTheme.typography.bodyMedium)

                uiState.errorMessage?.let { message ->
                    Text(message, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = viewModel::saveProfile,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Save")
                    }
                }
                TextButton(onClick = viewModel::cancelEditing, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel")
                }
            } else {
                Text(uiState.name.ifBlank { "No name set" }, style = MaterialTheme.typography.titleLarge)
                Text(uiState.major?.takeIf { it.isNotBlank() } ?: "No major set")
                Text(uiState.email, style = MaterialTheme.typography.bodyMedium)

                uiState.errorMessage?.let { message ->
                    Text(message, color = MaterialTheme.colorScheme.error)
                }

                OutlinedButton(onClick = viewModel::startEditing, modifier = Modifier.fillMaxWidth()) {
                    Text("Edit Profile")
                }
                OutlinedButton(onClick = onConversationsClick, modifier = Modifier.fillMaxWidth()) {
                    Text("My Conversations")
                }
            }
        }

        Button(onClick = { authRepository.signOut() }) {
            Text("Sign Out")
        }

        if (BuildConfig.DEBUG) {
            OutlinedButton(
                onClick = viewModel::seedDemoData,
                enabled = !uiState.isSeeding,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (uiState.isSeeding) "Seeding..." else "Seed Demo Data")
            }
        }
    }
}
