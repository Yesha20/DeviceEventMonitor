package com.yesha.deviceeventmonitor.domain.usecase

import com.yesha.deviceeventmonitor.domain.repository.DeviceEventRepository

/**
 * Stops the ongoing device monitoring process.
 */
class StopMonitoringUseCase(
    private val repository: DeviceEventRepository
) {

    suspend operator fun invoke() {
        repository.stopMonitoring()
    }
}