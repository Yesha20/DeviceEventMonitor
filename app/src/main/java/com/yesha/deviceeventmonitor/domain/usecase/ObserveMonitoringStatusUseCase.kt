package com.yesha.deviceeventmonitor.domain.usecase

import com.yesha.deviceeventmonitor.domain.repository.DeviceEventRepository
import kotlinx.coroutines.flow.StateFlow

/**
 * Exposes the current monitoring status to the presentation layer.
 */
class ObserveMonitoringStatusUseCase(
    private val repository: DeviceEventRepository
) {
    operator fun invoke(): StateFlow<Boolean> {
        return repository.isMonitoring
    }
}