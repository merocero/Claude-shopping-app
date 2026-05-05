package com.example.shoppingassistant.notify

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.shoppingassistant.R
import com.example.shoppingassistant.ui.MainActivity

object Notifier {

    private fun canPost(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= 33) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun newOffers(context: Context, count: Int) {
        if (!canPost(context) || count <= 0) return
        val n = NotificationCompat.Builder(context, NotificationChannels.OFFERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Nove akcije v trgovinah")
            .setContentText("$count novih ponudb v Lidl/Hofer/Interspar/Leclerc")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(NotificationIds.OFFERS, n)
    }

    fun listReady(context: Context, itemCount: Int, summary: String) {
        if (!canPost(context)) return
        val n = NotificationCompat.Builder(context, NotificationChannels.LIST_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Čas je za nakup")
            .setContentText("$itemCount artiklov • $summary")
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(NotificationIds.LIST_REMINDER, n)
    }

    fun dailyNeed(context: Context, title: String) {
        if (!canPost(context)) return
        val n = NotificationCompat.Builder(context, NotificationChannels.DAILY_NEEDS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Verjetno potrebuješ: $title")
            .setContentText("Dodano na nakupovalni seznam.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(
            NotificationIds.DAILY_BASE + (title.hashCode() and 0xFFFF), n,
        )
    }
}

object NotificationIds {
    const val OFFERS = 1001
    const val LIST_REMINDER = 1002
    const val DAILY_BASE = 2000
}
