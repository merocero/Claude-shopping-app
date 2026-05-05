package com.example.shoppingassistant

import android.app.Application
import androidx.work.Configuration
import com.example.shoppingassistant.data.AppContainer
import com.example.shoppingassistant.notify.NotificationChannels
import com.example.shoppingassistant.work.ScheduleWork

class ShoppingApp : Application(), Configuration.Provider {

    lateinit var container: AppContainer
        private set

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()

    override fun onCreate() {
        super.onCreate()
        instance = this
        container = AppContainer(this)
        NotificationChannels.ensureCreated(this)
        ScheduleWork.scheduleAll(this)
    }

    companion object {
        @Volatile
        lateinit var instance: ShoppingApp
            private set
    }
}
