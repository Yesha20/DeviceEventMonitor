
package com.yesha.deviceeventmonitor.data.datasource

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.concurrent.atomic.AtomicLong

/**
 * Generates simulated device events at regular intervals.
 */
class SimulatedDeviceDataSource {

    // Keeps event IDs unique across monitoring sessions.
    private val eventCounter = AtomicLong(0)

    // Defines the available event types and their corresponding severity.
    private val eventOptions = listOf(
        DeviceEventType.DEVICE_CONNECTED to EventSeverity.INFO,
        DeviceEventType.SENSOR_READING to EventSeverity.INFO,
        DeviceEventType.STATUS_UPDATED to EventSeverity.INFO,
        DeviceEventType.TEMPERATURE_WARNING to EventSeverity.WARNING,
        DeviceEventType.LOW_BATTERY to EventSeverity.WARNING,
        DeviceEventType.UNEXPECTED_RESPONSE to EventSeverity.ERROR,
        DeviceEventType.COMMUNICATION_TIMEOUT to EventSeverity.ERROR
    )

    /**
     * Emits a new simulated device event every minute.
     */
    fun observeDeviceEvents(): Flow<DeviceEvent> = flow {
        while (true) {
            // Wait one minute before generating the next event.
            delay(EVENT_INTERVAL_MILLIS)

            val (eventType, severity) = generateEventDetails()

            val event = DeviceEvent(
                id = "EVT-${eventCounter.incrementAndGet().toString().padStart(3, '0')}",
                type = eventType,
                severity = severity,
                timestamp = System.currentTimeMillis()
            )

            emit(event)
        }
    }

    /**
     * Selects a random event type and its corresponding severity.
     */
    private fun generateEventDetails(): Pair<DeviceEventType, EventSeverity> {
        return eventOptions.random()
    }

    companion object {
        private const val EVENT_INTERVAL_MILLIS = 60_000L
    }
}
