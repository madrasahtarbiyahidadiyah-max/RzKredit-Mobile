package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Nasabah::class, Setoran::class], version = 1, exportSchema = false)
abstract class KreditDatabase : RoomDatabase() {
    abstract fun kreditDao(): KreditDao

    companion object {
        @Volatile
        private var INSTANCE: KreditDatabase? = null

        fun getDatabase(context: Context): KreditDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KreditDatabase::class.java,
                    "rzkredit_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
