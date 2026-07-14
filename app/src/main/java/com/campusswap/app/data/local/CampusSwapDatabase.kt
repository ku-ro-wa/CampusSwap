package com.campusswap.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ItemEntity::class], version = 1, exportSchema = true)
abstract class CampusSwapDatabase : RoomDatabase() {

    abstract fun itemDao(): ItemDao

    companion object {
        @Volatile
        private var instance: CampusSwapDatabase? = null

        fun getInstance(context: Context): CampusSwapDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CampusSwapDatabase::class.java,
                    "campusswap.db"
                ).build().also { instance = it }
            }
    }
}
