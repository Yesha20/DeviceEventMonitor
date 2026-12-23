package com.yesha.deviceeventmonitor.domain.usecase

import com.yesha.deviceeventmonitor.domain.repository.DeviceEventRepository

/**
 * Clears the retained device event history.
 */
class ClearEventsUseCase(
    private val repository: DeviceEventRepository
) {

    operator fun invoke() {
        repository.clearEvents()
    }
}