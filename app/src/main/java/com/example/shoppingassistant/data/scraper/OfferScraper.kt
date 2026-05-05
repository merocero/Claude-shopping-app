package com.example.shoppingassistant.data.scraper

import com.example.shoppingassistant.data.db.OfferEntity

/**
 * Vmesnik za črpanje ponudb iz spletnih virov posameznih trgovin.
 * Realne implementacije zaganjajo HTTP klice in parsajo JSON / HTML.
 */
interface OfferScraper {
    val storeId: String
    val storeName: String
    suspend fun fetchOffers(): List<OfferEntity>
}
