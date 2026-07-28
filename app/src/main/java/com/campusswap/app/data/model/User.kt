package com.campusswap.app.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val major: String? = null,
    val photoUrl: String? = null,
    val createdAt: Long = 0L
)
