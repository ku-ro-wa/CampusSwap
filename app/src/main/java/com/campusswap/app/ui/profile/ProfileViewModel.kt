package com.campusswap.app.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.campusswap.app.data.model.User
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import com.campusswap.app.data.repository.UserRepository
import com.campusswap.app.util.compressImageForUpload
import com.campusswap.app.util.seedDemoItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val itemRepository: ItemRepository,
    private val appContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        val userId = authRepository.currentUserId
        if (userId == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Not signed in") }
        } else {
            viewModelScope.launch {
                try {
                    val user = userRepository.getUser(userId)
                    _uiState.update {
                        it.copy(
                            userId = userId,
                            name = user?.name.orEmpty(),
                            email = user?.email.orEmpty(),
                            major = user?.major,
                            photoUrl = user?.photoUrl,
                            createdAt = user?.createdAt ?: 0L,
                            isLoading = false
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Failed to load profile") }
                }
            }
        }
    }

    fun startEditing() = _uiState.update {
        it.copy(
            isEditing = true,
            editName = it.name,
            editMajor = it.major.orEmpty(),
            editSelectedImageUri = null,
            errorMessage = null
        )
    }

    fun cancelEditing() = _uiState.update { it.copy(isEditing = false, errorMessage = null) }

    fun onEditNameChange(value: String) = _uiState.update { it.copy(editName = value, errorMessage = null) }
    fun onEditMajorChange(value: String) = _uiState.update { it.copy(editMajor = value) }
    fun onPhotoSelected(uri: Uri?) = _uiState.update { it.copy(editSelectedImageUri = uri) }

    fun saveProfile() {
        val state = _uiState.value

        if (state.editName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a name") }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val imageUri = state.editSelectedImageUri
                val photoUrl = if (imageUri != null) {
                    val bytes = compressImageForUpload(appContext, imageUri, maxDimension = 512)
                    userRepository.uploadProfilePhoto(state.userId, bytes)
                } else {
                    state.photoUrl
                }
                userRepository.updateUser(
                    User(
                        id = state.userId,
                        name = state.editName.trim(),
                        email = state.email,
                        major = state.editMajor.trim().ifBlank { null },
                        photoUrl = photoUrl,
                        createdAt = state.createdAt
                    )
                )
                _uiState.update {
                    it.copy(
                        name = state.editName.trim(),
                        major = state.editMajor.trim().ifBlank { null },
                        photoUrl = photoUrl,
                        isEditing = false,
                        isSaving = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message ?: "Failed to save profile") }
            }
        }
    }

    fun seedDemoData() {
        val userId = authRepository.currentUserId
        if (userId == null) {
            _uiState.update { it.copy(errorMessage = "Not signed in") }
            return
        }
        _uiState.update { it.copy(isSeeding = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                seedDemoItems(itemRepository, userId)
                _uiState.update { it.copy(isSeeding = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSeeding = false, errorMessage = e.message ?: "Failed to seed demo data") }
            }
        }
    }

    companion object {
        fun factory(
            userRepository: UserRepository,
            authRepository: AuthRepository,
            itemRepository: ItemRepository,
            appContext: Context
        ) = viewModelFactory {
            initializer { ProfileViewModel(userRepository, authRepository, itemRepository, appContext) }
        }
    }
}
