package com.zyvo.liquidos

import android.app.Application
import com.zyvo.liquidos.storage.SettingsStore

class LiquidOSApp : Application() {
    lateinit var settings: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        settings = SettingsStore(this)
    }

    companion object {
        lateinit var instance: LiquidOSApp
            private set
    }
}
