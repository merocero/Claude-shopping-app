package com.example.shoppingassistant.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService

object NotificationChannels {
    const val OFFERS = "offers"
    const val LIST_REMINDER = "list_reminder"
    const val DAILY_NEEDS = "daily_needs"

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService<NotificationManager>() ?: return
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(
                    OFFERS,
                    "Akcije in novosti",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = "Obvestila o novih akcijah v Lidlu, Hoferju, Intersparu in Leclercu." },
                NotificationChannel(
                    LIST_REMINDER,
                    "Opomniki za nakup",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply { description = "Opomnik, da je čas za nakup s pripravljenim seznamom." },
                NotificationChannel(
                    DAILY_NEEDS,
                    "Vsakodnevne potrebe",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = "Mleko, kruh in podobno - opomnik glede na ritem." },
            )
        )
    }
}
