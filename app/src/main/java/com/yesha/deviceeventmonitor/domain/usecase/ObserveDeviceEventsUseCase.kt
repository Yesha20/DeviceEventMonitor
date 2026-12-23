package com.yesha.deviceeventmonitor.domain.usecase

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.repository.DeviceEventRepository
import kotlinx.coroutines.flow.Flow

/**
 * Provides a stream of incoming device events.
 */
class ObserveDeviceEventsUseCase(
    private val repository: DeviceEventRepository
) {

    operator fun invoke(): Flow<List<DeviceEvent>>{
        return repository.observeEvents()
    }
}