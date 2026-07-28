package com.campusswap.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ItemEntity::class], version = 2, exportSchema = true)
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
                )
                    // Room is a pure cache here (repopulated from Firestore on next sync), so a
                    // destructive wipe on schema bump is cheap pre-launch - not worth hand-written Migrations yet.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { instance = it }
            }
    }
}
