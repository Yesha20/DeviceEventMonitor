
package com.yesha.deviceeventmonitor.data.datasource

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

/**
 * Generates simulated device events at random intervals.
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
     * Emits a new simulated device event every 2–3 seconds.
     */
    fun observeDeviceEvents(): Flow<DeviceEvent> = flow {
        while (true) {
            // Wait for a random interval between 2 and 3 seconds.
            delay(Random.nextLong(MIN_EVENT_INTERVAL_MILLIS, MAX_EVENT_INTERVAL_MILLIS + 1).milliseconds)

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
        private const val MIN_EVENT_INTERVAL_MILLIS = 2_000L
        private const val MAX_EVENT_INTERVAL_MILLIS = 3_000L
    }
}
