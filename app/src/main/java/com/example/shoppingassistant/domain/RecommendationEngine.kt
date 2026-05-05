package com.example.shoppingassistant.domain

import com.example.shoppingassistant.data.OfferRepository
import com.example.shoppingassistant.data.PreferenceRepository
import com.example.shoppingassistant.data.ShoppingRepository
import com.example.shoppingassistant.data.db.OfferEntity
import com.example.shoppingassistant.data.db.ShoppingItemEntity

/**
 * Predlaga 1-2 trgovini, kjer se najbolj splača opraviti nakup
 * glede na seznam in trenutne akcije.
 *
 * Algoritem:
 *  1. Za vsak izdelek poišči najboljšo akcijo na enoto, upoštevaj
 *     preferenco uporabnika (rating utežen pribl. 5% premije).
 *  2. Razdeli izdelke po trgovinah z največjimi prihranki.
 *  3. Če je drugorazredna trgovina prinese več kot prag prihrankov,
 *     predlagaj split med 2 trgovini.
 */
class RecommendationEngine(
    private val offerRepository: OfferRepository,
    private val preferenceRepository: PreferenceRepository,
    private val shoppingRepository: ShoppingRepository,
) {

    data class StorePlan(
        val storeId: String,
        val items: List<PlannedItem>,
        val totalCost: Double,
        val totalSavings: Double,
    )

    data class PlannedItem(
        val item: ShoppingItemEntity,
        val offer: OfferEntity?,
        val cost: Double,
        val savingsVsRegular: Double,
        val reason: String,
    )

    data class Plan(
        val primary: StorePlan?,
        val secondary: StorePlan? = null,
        val unmatched: List<ShoppingItemEntity> = emptyList(),
    )

    /** Skupna premija (% bolje), pri kateri predlagamo split na 2 trgovini. */
    private val splitThresholdEur = 1.5

    suspend fun plan(): Plan {
        val items = shoppingRepository.openItems()
        if (items.isEmpty()) return Plan(primary = null)

        val itemPlans = items.map { item ->
            val offers = offerRepository.activeForProduct(item.productKey)
            val prefs = preferenceRepository.forProduct(item.productKey).associateBy { it.storeId }
            val scored = offers.map { offer ->
                val pref = prefs[offer.storeId]
                val effective = effectivePrice(offer, item, pref?.rating ?: 0)
                Triple(offer, effective, pref?.rating ?: 0)
            }
            item to scored
        }

        // Greedy assignment: za vsak item izberi trgovino z najnižjo efektivno ceno.
        data class Assignment(val item: ShoppingItemEntity, val offer: OfferEntity?, val rating: Int)
        val assignments = itemPlans.map { (item, scored) ->
            val best = scored.minByOrNull { it.second }
            Assignment(item, best?.first, best?.third ?: 0)
        }

        val byStore = assignments.filter { it.offer != null }.groupBy { it.offer!!.storeId }
        val storePlans = byStore.map { (storeId, asgn) ->
            val planned = asgn.map { (item, offer, rating) ->
                requireNotNull(offer)
                val units = itemUnits(item, offer)
                val cost = offer.pricePerUnit * units
                val savings = ((offer.regularPrice ?: offer.pricePerUnit) - offer.pricePerUnit) * units
                PlannedItem(item, offer, cost, savings.coerceAtLeast(0.0), buildReason(offer, rating))
            }
            StorePlan(storeId, planned, planned.sumOf { it.cost }, planned.sumOf { it.savingsVsRegular })
        }.sortedByDescending { it.totalSavings }

        if (storePlans.isEmpty()) {
            return Plan(primary = null, unmatched = items)
        }

        val primary = storePlans.first()
        val secondary = storePlans.drop(1).firstOrNull()?.takeIf { it.totalSavings >= splitThresholdEur }
        val unmatched = assignments.filter { it.offer == null }.map { it.item }

        return Plan(primary, secondary, unmatched)
    }

    private fun effectivePrice(offer: OfferEntity, item: ShoppingItemEntity, rating: Int): Double {
        val units = itemUnits(item, offer)
        // Vsaka točka ratinga ~5% efektivnega popusta/pribitka.
        val factor = 1.0 - (rating * 0.05)
        return offer.pricePerUnit * units * factor.coerceIn(0.5, 1.5)
    }

    private fun itemUnits(item: ShoppingItemEntity, offer: OfferEntity): Double {
        // Če enoti ujemata, uporabi količino direktno; sicer privzemi 1 paket.
        return if (item.unit.equals(offer.unit, ignoreCase = true)) item.quantity else 1.0
    }

    private fun buildReason(offer: OfferEntity, rating: Int): String {
        val parts = mutableListOf<String>()
        offer.discountPercent?.let { parts += "-$it%" }
        offer.regularPrice?.let { reg ->
            val saved = reg - offer.pricePerUnit
            if (saved > 0) parts += "prihranek %.2f €".format(saved)
        }
        if (offer.packageSize > 1) parts += "pakiranje ${offer.packageSize.toInt()}x"
        when {
            rating >= 2 -> parts += "tvoja najljubša"
            rating >= 1 -> parts += "tu jo imaš raje"
            rating <= -1 -> parts += "raje druga trgovina"
        }
        return parts.joinToString(" • ")
    }
}
