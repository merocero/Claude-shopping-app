package com.example.shoppingassistant.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.shoppingassistant.work.ScheduleWork

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        ScheduleWork.scheduleAll(context)
    }
}
