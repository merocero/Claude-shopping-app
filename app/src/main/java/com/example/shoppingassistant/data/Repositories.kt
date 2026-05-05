package com.example.shoppingassistant.data

import com.example.shoppingassistant.data.db.DailyNeedDao
import com.example.shoppingassistant.data.db.DailyNeedEntity
import com.example.shoppingassistant.data.db.LocationDao
import com.example.shoppingassistant.data.db.LocationEntity
import com.example.shoppingassistant.data.db.OfferDao
import com.example.shoppingassistant.data.db.OfferEntity
import com.example.shoppingassistant.data.db.PreferenceDao
import com.example.shoppingassistant.data.db.PreferenceEntity
import com.example.shoppingassistant.data.db.ShoppingItemDao
import com.example.shoppingassistant.data.db.ShoppingItemEntity
import com.example.shoppingassistant.data.db.StoreDao
import com.example.shoppingassistant.data.db.StoreEntity
import com.example.shoppingassistant.data.scraper.OfferScraper
import kotlinx.coroutines.flow.Flow

class OfferRepository(
    private val offerDao: OfferDao,
    private val storeDao: StoreDao,
    private val scrapers: List<OfferScraper>,
) {
    fun observeStores(): Flow<List<StoreEntity>> = storeDao.observeAll()
    fun observeActiveOffers(): Flow<List<OfferEntity>> = offerDao.observeActive()

    suspend fun activeForStore(storeId: String): List<OfferEntity> = offerDao.activeForStore(storeId)
    suspend fun activeForProduct(productKey: String): List<OfferEntity> = offerDao.activeForProduct(productKey)
    suspend fun countSince(since: Long): Int = offerDao.countSince(since)

    /**
     * Triggers a refresh from all configured scrapers.
     * Returns the number of newly inserted offer rows across stores.
     */
    suspend fun refreshAll(): Int {
        var inserted = 0
        for (scraper in scrapers) {
            runCatching {
                val now = System.currentTimeMillis()
                offerDao.pruneExpired(scraper.storeId, now)
                val offers = scraper.fetchOffers()
                offerDao.insertAll(offers)
                inserted += offers.size
            }
        }
        return inserted
    }

    suspend fun refreshOne(storeId: String): Int {
        val scraper = scrapers.firstOrNull { it.storeId == storeId } ?: return 0
        val now = System.currentTimeMillis()
        offerDao.pruneExpired(scraper.storeId, now)
        val offers = scraper.fetchOffers()
        offerDao.insertAll(offers)
        return offers.size
    }
}

class ShoppingRepository(
    private val itemDao: ShoppingItemDao,
    private val needDao: DailyNeedDao,
) {
    fun observeItems(): Flow<List<ShoppingItemEntity>> = itemDao.observeAll()
    fun observeDailyNeeds(): Flow<List<DailyNeedEntity>> = needDao.observeAll()

    suspend fun openItems(): List<ShoppingItemEntity> = itemDao.openItems()
    suspend fun activeNeeds(): List<DailyNeedEntity> = needDao.activeNeeds()

    suspend fun addItem(item: ShoppingItemEntity): Long = itemDao.insert(item)
    suspend fun updateItem(item: ShoppingItemEntity) = itemDao.update(item)
    suspend fun deleteItem(id: Long) = itemDao.delete(id)
    suspend fun clearChecked() = itemDao.clearChecked()

    suspend fun addNeed(need: DailyNeedEntity): Long = needDao.insert(need)
    suspend fun updateNeed(need: DailyNeedEntity) = needDao.update(need)
    suspend fun deleteNeed(id: Long) = needDao.delete(id)
}

class PreferenceRepository(private val dao: PreferenceDao) {
    fun observeAll(): Flow<List<PreferenceEntity>> = dao.observeAll()
    suspend fun forProduct(productKey: String): List<PreferenceEntity> = dao.forProduct(productKey)
    suspend fun upsert(pref: PreferenceEntity) = dao.upsert(pref)
    suspend fun delete(id: Long) = dao.delete(id)
}

class LocationRepository(private val dao: LocationDao) {
    fun observeAll(): Flow<List<LocationEntity>> = dao.observeAll()
    suspend fun home(): LocationEntity? = dao.home()
    suspend fun upsert(location: LocationEntity): Long = dao.upsert(location)
    suspend fun delete(id: Long) = dao.delete(id)
}
