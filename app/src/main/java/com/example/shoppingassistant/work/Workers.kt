package com.example.shoppingassistant.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.shoppingassistant.ShoppingApp
import com.example.shoppingassistant.data.db.ShoppingItemEntity
import com.example.shoppingassistant.notify.Notifier
import java.util.concurrent.TimeUnit

/**
 * Periodično (vsakih nekaj ur) osveži ponudbe iz vseh trgovin in
 * obvesti uporabnika, če so prišle nove.
 */
class RefreshOffersWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as ShoppingApp
        val inserted = runCatching { app.container.offerRepository.refreshAll() }
            .getOrElse { return Result.retry() }
        if (inserted > 0) Notifier.newOffers(applicationContext, inserted)
        return Result.success()
    }
}

/**
 * Pregleda dnevne potrebe in po potrebi avtomatsko doda artikle na seznam,
 * nato poda obvestilo, da je čas za nakup.
 */
class ListReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as ShoppingApp
        val now = System.currentTimeMillis()
        val needs = app.container.shoppingRepository.activeNeeds()
        val openItems = app.container.shoppingRepository.openItems()
        val openKeys = openItems.map { it.productKey }.toSet()

        for (need in needs) {
            val intervalMs = TimeUnit.DAYS.toMillis(need.intervalDays.toLong())
            val due = (need.lastReminded ?: 0L) + intervalMs <= now
            if (!due) continue
            if (need.productKey in openKeys) continue
            app.container.shoppingRepository.addItem(
                ShoppingItemEntity(
                    productKey = need.productKey,
                    title = need.title,
                    quantity = need.typicalQuantity,
                    unit = need.unit,
                    source = "daily",
                )
            )
            app.container.shoppingRepository.updateNeed(need.copy(lastReminded = now))
        }

        val items = app.container.shoppingRepository.openItems()
        if (items.isEmpty()) return Result.success()

        val plan = runCatching { app.container.recommendationEngine.plan() }.getOrNull()
        val summary = buildString {
            val titles = items.take(4).joinToString { it.title }
            append(titles)
            if (items.size > 4) append(" + ${items.size - 4} več")
            plan?.primary?.let { p ->
                append("\nPredlog: ").append(p.storeId.replaceFirstChar { it.uppercase() })
                if (p.totalSavings > 0) append(" (prihranek %.2f €)".format(p.totalSavings))
            }
            plan?.secondary?.let { s ->
                append(" + ").append(s.storeId.replaceFirstChar { it.uppercase() })
            }
        }
        Notifier.listReady(applicationContext, items.size, summary)
        return Result.success()
    }
}
