package com.yesha.deviceeventmonitor.domain.usecase

import com.yesha.deviceeventmonitor.domain.repository.DeviceEventRepository

/**
 * Starts monitoring the device for incoming events.
 */
class StartMonitoringUseCase(
    private val repository: DeviceEventRepository
) {

    suspend operator fun invoke() {
        repository.startMonitoring()
    }
}