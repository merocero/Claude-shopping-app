package com.example.shoppingassistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores ORDER BY displayName")
    fun observeAll(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM stores")
    suspend fun getAll(): List<StoreEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(stores: List<StoreEntity>)
}

@Dao
interface OfferDao {
    @Query("SELECT * FROM offers WHERE validUntil >= :now ORDER BY discountPercent DESC")
    fun observeActive(now: Long = System.currentTimeMillis()): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers WHERE storeId = :storeId AND validUntil >= :now")
    suspend fun activeForStore(storeId: String, now: Long = System.currentTimeMillis()): List<OfferEntity>

    @Query("SELECT * FROM offers WHERE productKey = :productKey AND validUntil >= :now")
    suspend fun activeForProduct(productKey: String, now: Long = System.currentTimeMillis()): List<OfferEntity>

    @Query("SELECT COUNT(*) FROM offers WHERE fetchedAt >= :since")
    suspend fun countSince(since: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(offers: List<OfferEntity>)

    @Query("DELETE FROM offers WHERE storeId = :storeId AND validUntil < :now")
    suspend fun pruneExpired(storeId: String, now: Long = System.currentTimeMillis())
}

@Dao
interface ShoppingItemDao {
    @Query("SELECT * FROM shopping_items ORDER BY checked ASC, addedAt DESC")
    fun observeAll(): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items WHERE checked = 0")
    suspend fun openItems(): List<ShoppingItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ShoppingItemEntity): Long

    @Update
    suspend fun update(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM shopping_items WHERE checked = 1")
    suspend fun clearChecked()
}

@Dao
interface DailyNeedDao {
    @Query("SELECT * FROM daily_needs WHERE active = 1 ORDER BY title")
    fun observeAll(): Flow<List<DailyNeedEntity>>

    @Query("SELECT * FROM daily_needs WHERE active = 1")
    suspend fun activeNeeds(): List<DailyNeedEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(need: DailyNeedEntity): Long

    @Update
    suspend fun update(need: DailyNeedEntity)

    @Query("DELETE FROM daily_needs WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface PreferenceDao {
    @Query("SELECT * FROM preferences")
    fun observeAll(): Flow<List<PreferenceEntity>>

    @Query("SELECT * FROM preferences WHERE productKey = :productKey")
    suspend fun forProduct(productKey: String): List<PreferenceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pref: PreferenceEntity)

    @Query("DELETE FROM preferences WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface LocationDao {
    @Query("SELECT * FROM locations")
    fun observeAll(): Flow<List<LocationEntity>>

    @Query("SELECT * FROM locations WHERE isHome = 1 LIMIT 1")
    suspend fun home(): LocationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(location: LocationEntity): Long

    @Query("DELETE FROM locations WHERE id = :id")
    suspend fun delete(id: Long)
}
