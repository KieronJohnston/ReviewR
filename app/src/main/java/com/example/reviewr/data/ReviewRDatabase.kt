package com.example.reviewr.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ReviewR database
@Database(entities = [Entry::class], version = 1, exportSchema = false)
abstract class ReviewRDatabase : RoomDatabase() {

    // DAO
    abstract fun entryDao(): EntryDao

    // One shared database for the whole app
    companion object {
        @Volatile
        private var instance: ReviewRDatabase? = null

        fun getDatabase(context: Context): ReviewRDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReviewRDatabase::class.java,
                    "reviewr_database"
                ).build().also { instance = it }
            }
        }
    }
}
