package com.yesha.deviceeventmonitor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.core.content.ContextCompat
import com.yesha.deviceeventmonitor.presentation.screen.DeviceMonitoringScreen
import com.yesha.deviceeventmonitor.service.DeviceMonitoringService

/**
 * Hosts the Compose UI and manages foreground monitoring service interactions.
 */
class MainActivity : ComponentActivity() {

    private var pendingMonitoringStart = false

    // Handles the notification permission result before starting monitoring.
    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (!isGranted) {
                Toast.makeText(
                    this,
                    R.string.notification_permission_denied,
                    Toast.LENGTH_LONG
                ).show()
            }

            // Notification permission is optional for starting a foreground service.
            if (pendingMonitoringStart) {
                startMonitoringService()
            }

            pendingMonitoringStart = false
        }

    // Initializes the Compose UI and connects monitoring actions to the service.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                DeviceMonitoringScreen(
                    onStartMonitoring = {
                        requestNotificationPermissionAndStart()
                    },
                    onStopMonitoring = {
                        stopMonitoringService()
                    }
                )
            }
        }
    }

    // Requests notification permission before starting monitoring on Android 13+.
    private fun requestNotificationPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val permissionGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!permissionGranted) {
                pendingMonitoringStart = true
                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
                return
            }
        }

        startMonitoringService()
    }

    // Starts the monitoring service using the foreground-service API.
    private fun startMonitoringService() {
        val serviceIntent = Intent(
            this,
            DeviceMonitoringService::class.java
        )

        ContextCompat.startForegroundService(this, serviceIntent)
    }

    // Sends a stop action to the running monitoring service.
    private fun stopMonitoringService() {
        val serviceIntent = Intent(
            this,
            DeviceMonitoringService::class.java
        ).apply {
            action = DeviceMonitoringService.ACTION_STOP_MONITORING
        }

        startService(serviceIntent)
    }
}
