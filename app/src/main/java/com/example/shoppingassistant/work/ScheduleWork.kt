package com.example.shoppingassistant.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ScheduleWork {
    private const val OFFERS_NAME = "refresh_offers"
    private const val DAILY_NAME = "daily_reminder"

    fun scheduleAll(context: Context) {
        val wm = WorkManager.getInstance(context)

        val networkConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val refresh = PeriodicWorkRequestBuilder<RefreshOffersWorker>(6, TimeUnit.HOURS)
            .setConstraints(networkConstraints)
            .build()
        wm.enqueueUniquePeriodicWork(OFFERS_NAME, ExistingPeriodicWorkPolicy.KEEP, refresh)

        val daily = PeriodicWorkRequestBuilder<ListReminderWorker>(12, TimeUnit.HOURS).build()
        wm.enqueueUniquePeriodicWork(DAILY_NAME, ExistingPeriodicWorkPolicy.KEEP, daily)
    }
}
