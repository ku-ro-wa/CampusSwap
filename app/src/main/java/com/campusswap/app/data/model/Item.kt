package com.campusswap.app.data.model

enum class ItemStatus {
    ACTIVE,
    SOLD,
    TRADED;

    companion object {
        fun fromString(value: String): ItemStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ACTIVE
    }
}

data class Item(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val condition: String = "",
    val imageUrl: String? = null,
    val postedBy: String = "",
    val postedByName: String = "",
    val status: ItemStatus = ItemStatus.ACTIVE,
    val openToSwap: Boolean = false,
    val swapPreferences: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
