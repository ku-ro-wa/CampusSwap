package com.campusswap.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Query("SELECT * FROM items WHERE status = 'ACTIVE' ORDER BY createdAt DESC")
    fun observeActiveItems(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE postedBy = :userId ORDER BY createdAt DESC")
    fun observeItemsByUser(userId: String): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE id = :itemId")
    fun observeItem(itemId: String): Flow<ItemEntity?>

    @Query("SELECT * FROM items WHERE id IN (:itemIds) ORDER BY createdAt DESC")
    fun observeItemsByIds(itemIds: List<String>): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ItemEntity>)

    @Delete
    suspend fun delete(item: ItemEntity)

    @Query("DELETE FROM items WHERE id = :itemId")
    suspend fun deleteById(itemId: String)

    @Query("DELETE FROM items")
    suspend fun clearAll()
}
