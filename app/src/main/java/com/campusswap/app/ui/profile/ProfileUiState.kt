package com.campusswap.app.ui.profile

import android.net.Uri

data class ProfileUiState(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val major: String? = null,
    val photoUrl: String? = null,
    val createdAt: Long = 0L,
    val isEditing: Boolean = false,
    val editName: String = "",
    val editMajor: String = "",
    val editSelectedImageUri: Uri? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSeeding: Boolean = false,
    val errorMessage: String? = null
)
