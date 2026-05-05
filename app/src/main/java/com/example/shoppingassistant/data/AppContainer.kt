package com.example.shoppingassistant.data

import android.content.Context
import com.example.shoppingassistant.data.db.AppDatabase
import com.example.shoppingassistant.data.db.StoreEntity
import com.example.shoppingassistant.data.scraper.HoferScraper
import com.example.shoppingassistant.data.scraper.IntersparScraper
import com.example.shoppingassistant.data.scraper.LeclercScraper
import com.example.shoppingassistant.data.scraper.LidlScraper
import com.example.shoppingassistant.data.scraper.OfferScraper
import com.example.shoppingassistant.domain.RecommendationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {

    val db: AppDatabase = AppDatabase.get(context)

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    val scrapers: List<OfferScraper> = listOf(
        LidlScraper(httpClient),
        HoferScraper(httpClient),
        IntersparScraper(httpClient),
        LeclercScraper(httpClient),
    )

    val offerRepository = OfferRepository(db.offerDao(), db.storeDao(), scrapers)
    val shoppingRepository = ShoppingRepository(db.shoppingItemDao(), db.dailyNeedDao())
    val preferenceRepository = PreferenceRepository(db.preferenceDao())
    val locationRepository = LocationRepository(db.locationDao())

    val recommendationEngine = RecommendationEngine(
        offerRepository,
        preferenceRepository,
        shoppingRepository,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch { seedDefaultStores() }
    }

    private suspend fun seedDefaultStores() {
        val existing = db.storeDao().getAll().map { it.id }.toSet()
        val defaults = listOf(
            StoreEntity("lidl", "Lidl", "Lidl", 0xFF0050AAL),
            StoreEntity("hofer", "Hofer", "Hofer", 0xFFD7282FL),
            StoreEntity("interspar", "Interspar", "Interspar", 0xFFE3000FL),
            StoreEntity("leclerc", "Leclerc", "E.Leclerc", 0xFF0066CCL),
        )
        val toInsert = defaults.filter { it.id !in existing }
        if (toInsert.isNotEmpty()) db.storeDao().upsertAll(toInsert)
    }
}
