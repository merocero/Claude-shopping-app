package com.example.shoppingassistant.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Trgovina (store), e.g. Lidl, Hofer, Interspar, Leclerc. */
@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val id: String,
    val name: String,
    val displayName: String,
    val color: Long,
)

/** Akcija/popust v določeni trgovini za določeno obdobje. */
@Entity(
    tableName = "offers",
    indices = [Index("storeId"), Index("productKey")]
)
data class OfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storeId: String,
    val productKey: String,
    val title: String,
    val brand: String?,
    val pricePerUnit: Double,
    val unit: String,
    val packageSize: Double,
    val regularPrice: Double?,
    val discountPercent: Int?,
    val validFrom: Long,
    val validUntil: Long,
    val sourceUrl: String?,
    val fetchedAt: Long,
)

/** Artikel na nakupovalnem seznamu. */
@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productKey: String,
    val title: String,
    val quantity: Double,
    val unit: String,
    val checked: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
    val source: String = "manual", // manual | daily | suggestion
    val preferredStoreId: String? = null,
)

/** Vsakodnevni potrebni izdelki - kruh, mleko itd. */
@Entity(tableName = "daily_needs")
data class DailyNeedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productKey: String,
    val title: String,
    val unit: String,
    val typicalQuantity: Double,
    val intervalDays: Int,
    val lastReminded: Long? = null,
    val active: Boolean = true,
)

/** Zapomnjena uporabnikova preferenca: ta artikel je boljši v tej trgovini. */
@Entity(
    tableName = "preferences",
    indices = [Index(value = ["productKey", "storeId"], unique = true)]
)
data class PreferenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productKey: String,
    val storeId: String,
    val rating: Int, // -2..+2
    val note: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

/** Lokacija - npr. dom in mesto za priporočila (Grosuplje). */
@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,            // "Dom" or "Grosuplje"
    val isHome: Boolean,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Float = 150f,
)
