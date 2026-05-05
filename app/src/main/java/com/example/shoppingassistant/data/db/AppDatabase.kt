package com.example.shoppingassistant.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StoreEntity::class,
        OfferEntity::class,
        ShoppingItemEntity::class,
        DailyNeedEntity::class,
        PreferenceEntity::class,
        LocationEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun storeDao(): StoreDao
    abstract fun offerDao(): OfferDao
    abstract fun shoppingItemDao(): ShoppingItemDao
    abstract fun dailyNeedDao(): DailyNeedDao
    abstract fun preferenceDao(): PreferenceDao
    abstract fun locationDao(): LocationDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "shopping.db",
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
        }
    }
}
