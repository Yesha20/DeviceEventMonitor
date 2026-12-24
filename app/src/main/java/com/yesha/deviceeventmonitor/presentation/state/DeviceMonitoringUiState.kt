package com.yesha.deviceeventmonitor.presentation.state

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.EventSeverity

/**
 * Represents the current state of the device monitoring screen.
 */
data class DeviceMonitoringUiState(
    val isMonitoring: Boolean = false,
    val events: List<DeviceEvent> = emptyList(),
    val totalEventsReceived: Int = 0,
    val warningCount: Int = 0,
    val selectedSeverity: EventSeverity? = null
)