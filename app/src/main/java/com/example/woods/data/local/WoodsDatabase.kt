package com.example.woods.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ObservationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class WoodsDatabase : RoomDatabase() {

    abstract fun observationDao(): ObservationDao

    companion object {

        @Volatile
        private var INSTANCE: WoodsDatabase? = null

        fun getDatabase(context: Context): WoodsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WoodsDatabase::class.java,
                    "woods_database"
                )
                    .build()
                    .also { database ->
                        INSTANCE = database
                    }
            }
        }
    }
}