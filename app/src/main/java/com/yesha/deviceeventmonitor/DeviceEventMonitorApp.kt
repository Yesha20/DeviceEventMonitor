package com.yesha.deviceeventmonitor

import android.app.Application
import com.yesha.deviceeventmonitor.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Application entry point responsible for initializing dependency injection.
 */
class DeviceEventMonitorApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initializes Koin once for the application lifecycle.
        startKoin {
            androidContext(this@DeviceEventMonitorApp)
            modules(appModule)
        }
    }
}
