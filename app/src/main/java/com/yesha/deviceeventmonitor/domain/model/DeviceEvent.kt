package com.yesha.deviceeventmonitor.domain.model

/**
 * Represents an event received from a monitored device.
 */
data class DeviceEvent(
    val id: String,
    val type: DeviceEventType,
    val severity: EventSeverity,
    val timestamp: Long
)

/**
 * Represents the severity level of a device event.
 */
enum class EventSeverity {
    INFO,
    WARNING,
    ERROR
}

/**
 * Represents the Device event type.
 */
enum class DeviceEventType {
    DEVICE_CONNECTED,
    SENSOR_READING,
    STATUS_UPDATED,
    TEMPERATURE_WARNING,
    LOW_BATTERY,
    UNEXPECTED_RESPONSE,
    COMMUNICATION_TIMEOUT
}