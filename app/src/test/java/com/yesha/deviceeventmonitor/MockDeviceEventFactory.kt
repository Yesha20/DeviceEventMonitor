package com.yesha.deviceeventmonitor

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity

/**
 * Generates predefined device events for unit testing.
 */
object MockDeviceEventFactory {

    fun createMockEvents(): List<DeviceEvent> {
        val currentTime = System.currentTimeMillis()

        return listOf(
            DeviceEvent(
                id = "EVT-001",
                type = DeviceEventType.DEVICE_CONNECTED,
                severity = EventSeverity.INFO,
                timestamp = currentTime
            ),
            DeviceEvent(
                id = "EVT-002",
                type = DeviceEventType.SENSOR_READING,
                severity = EventSeverity.INFO,
                timestamp = currentTime - 1000
            ),
            DeviceEvent(
                id = "EVT-003",
                type = DeviceEventType.LOW_BATTERY,
                severity = EventSeverity.WARNING,
                timestamp = currentTime - 2000
            ),
            DeviceEvent(
                id = "EVT-004",
                type = DeviceEventType.TEMPERATURE_WARNING,
                severity = EventSeverity.WARNING,
                timestamp = currentTime - 3000
            ),
            DeviceEvent(
                id = "EVT-005",
                type = DeviceEventType.COMMUNICATION_TIMEOUT,
                severity = EventSeverity.ERROR,
                timestamp = currentTime - 4000
            )
        )
    }
}