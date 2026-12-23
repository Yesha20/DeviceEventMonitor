package com.yesha.deviceeventmonitor.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.yesha.deviceeventmonitor.MainActivity
import com.yesha.deviceeventmonitor.R
import com.yesha.deviceeventmonitor.domain.usecase.StartMonitoringUseCase
import com.yesha.deviceeventmonitor.domain.usecase.StopMonitoringUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.android.ext.android.inject

/**
 * Keeps device monitoring active independently of the Activity lifecycle.
 */
class DeviceMonitoringService : Service() {

    private val startMonitoringUseCase: StartMonitoringUseCase by inject()
    private val stopMonitoringUseCase: StopMonitoringUseCase by inject()

    // Service-owned scope keeps service operations independent of the UI.
    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    // Prevents start and stop operations from executing concurrently.
    private val monitoringMutex = Mutex()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_STOP_MONITORING -> stopMonitoring(startId)
            else -> startForegroundMonitoring()
        }

        return START_NOT_STICKY
    }

    /**
     * Promotes the service to foreground before starting monitoring.
     */
    private fun startForegroundMonitoring() {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            createNotification(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
        )

        serviceScope.launch {
            monitoringMutex.withLock {
                startMonitoringUseCase()
            }
        }
    }

    /**
     * Stops event generation and removes the foreground notification.
     */
    private fun stopMonitoring(startId: Int) {
        serviceScope.launch {
            monitoringMutex.withLock {
                stopMonitoringUseCase()
            }

            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
        }
    }

    /**
     * Creates the notification channel required by Android 8.0 and above.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(
                    R.string.notification_channel_description
                )
            }

            val notificationManager =
                getSystemService(NotificationManager::class.java)

            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Builds the persistent notification with an action to stop monitoring.
     */
    private fun createNotification(): Notification {
        val activityIntent = Intent(this, MainActivity::class.java)

        val activityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(
            this,
            DeviceMonitoringService::class.java
        ).apply {
            action = ACTION_STOP_MONITORING
        }

        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_active_message))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(activityPendingIntent)
            .setOngoing(true)
            .addAction(
                0,
                getString(R.string.notification_stop_action),
                stopPendingIntent
            )
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP_MONITORING =
            "com.yesha.deviceeventmonitor.ACTION_STOP_MONITORING"

        private const val CHANNEL_ID = "device_monitoring_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
