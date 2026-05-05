package com.example.shoppingassistant.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.shoppingassistant.work.ListReminderWorker
import com.example.shoppingassistant.work.RefreshOffersWorker
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

/**
 * Sproženo, ko se naprava približa "domu" - takrat osvežimo akcije in
 * zagonimo opomnik za seznam.
 */
class GeofenceBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return
        if (event.geofenceTransition != Geofence.GEOFENCE_TRANSITION_ENTER) return

        val wm = WorkManager.getInstance(context)
        wm.enqueue(OneTimeWorkRequestBuilder<RefreshOffersWorker>().build())
        wm.enqueue(OneTimeWorkRequestBuilder<ListReminderWorker>().build())
    }
}
