package com.example.stash.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Save::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class StashDatabase : RoomDatabase() {
    abstract fun saves(): SaveDao

    companion object {
        @Volatile
        private var instance: StashDatabase? = null

        fun get(context: Context): StashDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StashDatabase::class.java,
                    "stash.db"
                ).build().also { instance = it }
            }
    }
}
