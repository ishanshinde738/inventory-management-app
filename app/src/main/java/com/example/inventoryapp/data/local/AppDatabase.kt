package com.example.inventoryapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.inventoryapp.data.model.*


@Database(
    entities = [
        PantryItem::class,
        PantryLogEntry::class,
        EIMStationaryItem::class,
        EIMLogEntry::class,
        HousekeepingItem::class,
        HousekeepingLogEntry::class,
        User::class,
        Admin::class,
        UtilityUsageEntry::class
    ],
    version = 30, // INCREMENTED VERSION
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // DAOs
    abstract fun pantryItemDao(): PantryItemDao
    abstract fun pantryLogDao(): PantryLogDao
    abstract fun eimStationaryItemDao(): EIMStationaryItemDao
    abstract fun eimLogDao(): EIMLogDao
    abstract fun housekeepingItemDao(): HousekeepingItemDao
    abstract fun housekeepingLogDao(): HousekeepingLogDao
    abstract fun userDao(): UserDao
    abstract fun adminDao(): AdminDao
    abstract fun utilityUsageDao(): UtilityUsageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventory_database"
                )
                    .fallbackToDestructiveMigration() // RECREATE DB ON ANY SCHEMA CHANGE
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}