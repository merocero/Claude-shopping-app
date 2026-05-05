package com.example.shoppingassistant.data.scraper

import com.example.shoppingassistant.data.db.OfferEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.util.concurrent.TimeUnit

/**
 * Bazna implementacija; pridobi HTML in vrne dokument prek Jsoup-a.
 * Posamezni scraperji nadgradijo [parse] metodo.
 */
abstract class HttpHtmlScraper(
    protected val client: OkHttpClient,
    private val pageUrl: String,
) : OfferScraper {

    protected open val userAgent: String =
        "Mozilla/5.0 (Linux; Android 13) ShoppingAssistant/0.1 (+offers)"

    protected open val validityDays: Int = 7

    override suspend fun fetchOffers(): List<OfferEntity> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(pageUrl)
            .header("User-Agent", userAgent)
            .header("Accept-Language", "sl-SI,sl;q=0.9")
            .build()
        val html = runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()
            }
        }.getOrNull()
        if (html.isNullOrBlank()) return@withContext sampleOffers()
        runCatching { parse(html) }.getOrElse { sampleOffers() }
    }

    protected abstract fun parse(html: String): List<OfferEntity>

    /**
     * Vzorčne ponudbe se uporabijo, kadar pravi vir ni dosegljiv (offline,
     * zaprt selektor itd.). To zagotavlja, da je UX uporabne tudi na začetku
     * preden razvijalec doda specifičen parser.
     */
    protected abstract fun sampleOffers(): List<OfferEntity>

    protected fun newOffer(
        productKey: String,
        title: String,
        brand: String?,
        pricePerUnit: Double,
        unit: String,
        packageSize: Double,
        regularPrice: Double?,
        discountPercent: Int?,
        sourceUrl: String? = null,
    ): OfferEntity {
        val now = System.currentTimeMillis()
        return OfferEntity(
            storeId = storeId,
            productKey = productKey,
            title = title,
            brand = brand,
            pricePerUnit = pricePerUnit,
            unit = unit,
            packageSize = packageSize,
            regularPrice = regularPrice,
            discountPercent = discountPercent,
            validFrom = now,
            validUntil = now + TimeUnit.DAYS.toMillis(validityDays.toLong()),
            sourceUrl = sourceUrl,
            fetchedAt = now,
        )
    }

    protected fun parseDocument(html: String) = Jsoup.parse(html)
}

class LidlScraper(client: OkHttpClient) : HttpHtmlScraper(
    client = client,
    pageUrl = "https://www.lidl.si/c/akcijska-ponudba/a10006",
) {
    override val storeId = "lidl"
    override val storeName = "Lidl"

    override fun parse(html: String): List<OfferEntity> {
        val doc = parseDocument(html)
        val cards = doc.select("[data-grid-item], .product-grid-box, article")
        if (cards.isEmpty()) return sampleOffers()
        return cards.mapNotNull { el ->
            val title = el.select(".grid-box__headline, h3, .product-title").firstOrNull()?.text()?.trim()
                ?: return@mapNotNull null
            val priceText = el.select(".m-price__price, .price__main, .price").firstOrNull()?.text().orEmpty()
            val price = priceText.replace(",", ".").replace("[^0-9.]".toRegex(), "").toDoubleOrNull()
                ?: return@mapNotNull null
            val productKey = title.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
            newOffer(
                productKey = productKey,
                title = title,
                brand = null,
                pricePerUnit = price,
                unit = "kos",
                packageSize = 1.0,
                regularPrice = null,
                discountPercent = null,
                sourceUrl = "https://www.lidl.si/c/akcijska-ponudba/a10006",
            )
        }.take(40)
    }

    override fun sampleOffers(): List<OfferEntity> = listOf(
        newOffer("mleko-1l", "Mleko 1L Alpsko", "Alpsko", 0.99, "L", 1.0, 1.19, 17),
        newOffer("kruh-500g", "Polnozrnati kruh 500g", null, 1.49, "kos", 1.0, 1.79, 17),
        newOffer("jajca-10", "Jajca M, 10 kos", null, 2.29, "kos", 10.0, 2.79, 18),
        newOffer("paradiznik-kg", "Paradižnik 1kg", null, 1.79, "kg", 1.0, 2.29, 22),
    )
}

class HoferScraper(client: OkHttpClient) : HttpHtmlScraper(
    client = client,
    pageUrl = "https://www.hofer.si/sl/ponudba.html",
) {
    override val storeId = "hofer"
    override val storeName = "Hofer"

    override fun parse(html: String): List<OfferEntity> {
        val doc = parseDocument(html)
        val cards = doc.select(".product-tile, article, .at-product-tile")
        if (cards.isEmpty()) return sampleOffers()
        return cards.mapNotNull { el ->
            val title = el.select(".at-product-tile__title, h3, h2").firstOrNull()?.text()?.trim()
                ?: return@mapNotNull null
            val priceText = el.select(".price, .at-product-tile__price").firstOrNull()?.text().orEmpty()
            val price = priceText.replace(",", ".").replace("[^0-9.]".toRegex(), "").toDoubleOrNull()
                ?: return@mapNotNull null
            val productKey = title.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
            newOffer(productKey, title, null, price, "kos", 1.0, null, null,
                sourceUrl = "https://www.hofer.si/sl/ponudba.html")
        }.take(40)
    }

    override fun sampleOffers(): List<OfferEntity> = listOf(
        newOffer("mleko-1l", "Mleko Zelene Doline 1L", "Zelene Doline", 1.05, "L", 1.0, 1.25, 16),
        newOffer("maslo-250g", "Maslo 250g", null, 2.49, "kos", 0.25, 2.99, 17),
        newOffer("krompir-2kg", "Krompir 2kg", null, 1.99, "kg", 2.0, 2.49, 20),
        newOffer("kava-250g", "Kava mleta 250g", "Cafet", 3.49, "kos", 0.25, 4.29, 19),
    )
}

class IntersparScraper(client: OkHttpClient) : HttpHtmlScraper(
    client = client,
    pageUrl = "https://www.spar.si/online/aktualne-ponudbe",
) {
    override val storeId = "interspar"
    override val storeName = "Interspar"

    override fun parse(html: String): List<OfferEntity> {
        val doc = parseDocument(html)
        val cards = doc.select(".productBox, .product-card, article")
        if (cards.isEmpty()) return sampleOffers()
        return cards.mapNotNull { el ->
            val title = el.select(".productBox-title, .product-title, h3").firstOrNull()?.text()?.trim()
                ?: return@mapNotNull null
            val priceText = el.select(".price, .productBox-price").firstOrNull()?.text().orEmpty()
            val price = priceText.replace(",", ".").replace("[^0-9.]".toRegex(), "").toDoubleOrNull()
                ?: return@mapNotNull null
            val productKey = title.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
            newOffer(productKey, title, null, price, "kos", 1.0, null, null,
                sourceUrl = "https://www.spar.si/online/aktualne-ponudbe")
        }.take(40)
    }

    override fun sampleOffers(): List<OfferEntity> = listOf(
        // Mleko - paket 12, ugodno za zaloge
        newOffer("mleko-1l", "Mleko Ljubljanske Mlekarne 12x1L", "Lj. mlekarne", 0.85, "L", 12.0, 1.10, 23),
        newOffer("jogurt-180g", "Jogurt 180g", "Mu", 0.49, "kos", 0.18, 0.69, 29),
        newOffer("olivno-olje-1l", "Olivno olje ekstra deviško 1L", "Costa d'Oro", 8.99, "L", 1.0, 11.99, 25),
        newOffer("toaletni-papir-16", "Toaletni papir 16 rolic", "Zewa", 7.99, "kos", 16.0, 9.49, 16),
    )
}

class LeclercScraper(client: OkHttpClient) : HttpHtmlScraper(
    client = client,
    pageUrl = "https://www.eleclerc.si/akcije",
) {
    override val storeId = "leclerc"
    override val storeName = "E.Leclerc"

    override fun parse(html: String): List<OfferEntity> {
        val doc = parseDocument(html)
        val cards = doc.select(".product, article, .promo-card")
        if (cards.isEmpty()) return sampleOffers()
        return cards.mapNotNull { el ->
            val title = el.select(".product__title, h3, h2").firstOrNull()?.text()?.trim()
                ?: return@mapNotNull null
            val priceText = el.select(".price, .product__price").firstOrNull()?.text().orEmpty()
            val price = priceText.replace(",", ".").replace("[^0-9.]".toRegex(), "").toDoubleOrNull()
                ?: return@mapNotNull null
            val productKey = title.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
            newOffer(productKey, title, null, price, "kos", 1.0, null, null,
                sourceUrl = "https://www.eleclerc.si/akcije")
        }.take(40)
    }

    override fun sampleOffers(): List<OfferEntity> = listOf(
        newOffer("kruh-500g", "Domači kruh 500g", null, 1.39, "kos", 1.0, 1.69, 18),
        newOffer("piscanec-kg", "Piščančje prsi 1kg", null, 6.49, "kg", 1.0, 7.99, 19),
        newOffer("salata-glavnata", "Solata glavnata", null, 0.79, "kos", 1.0, 0.99, 20),
        newOffer("testenine-500g", "Testenine 500g", "Barilla", 0.99, "kos", 0.5, 1.39, 29),
    )
}
