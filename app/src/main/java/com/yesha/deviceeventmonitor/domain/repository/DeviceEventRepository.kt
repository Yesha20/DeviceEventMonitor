package com.yesha.deviceeventmonitor.domain.repository

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Defines the operations and observable state for device event monitoring.
 */
interface DeviceEventRepository {

    fun observeEvents(): Flow<List<DeviceEvent>>

    val isMonitoring: StateFlow<Boolean>

    suspend fun startMonitoring()

    suspend fun stopMonitoring()

    fun clearEvents()
}
