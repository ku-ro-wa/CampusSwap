package com.campusswap.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.campusswap.app.data.model.Item
import com.campusswap.app.data.model.ItemStatus

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val condition: String,
    val imageUrl: String?,
    val postedBy: String,
    val postedByName: String,
    val status: String,
    val openToSwap: Boolean,
    val swapPreferences: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val lastSynced: Long
)

fun ItemEntity.toItem(): Item = Item(
    id = id,
    title = title,
    description = description,
    category = category,
    price = price,
    condition = condition,
    imageUrl = imageUrl,
    postedBy = postedBy,
    postedByName = postedByName,
    status = ItemStatus.fromString(status),
    openToSwap = openToSwap,
    swapPreferences = swapPreferences,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Item.toEntity(lastSynced: Long): ItemEntity = ItemEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    price = price,
    condition = condition,
    imageUrl = imageUrl,
    postedBy = postedBy,
    postedByName = postedByName,
    status = status.name,
    openToSwap = openToSwap,
    swapPreferences = swapPreferences,
    createdAt = createdAt,
    updatedAt = updatedAt,
    lastSynced = lastSynced
)
