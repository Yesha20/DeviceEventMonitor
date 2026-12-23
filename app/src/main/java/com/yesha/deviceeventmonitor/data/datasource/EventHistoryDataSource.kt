package com.yesha.deviceeventmonitor.data.datasource

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Maintains device event history and applies configured retention limits.
 *
 * Events are stored in insertion order. The UI can reverse this order
 * when displaying the newest events first.
 */
class EventHistoryDataSource(
    private val retentionConfig: EventRetentionConfig,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis
) {

    private val _events = MutableStateFlow<List<DeviceEvent>>(emptyList())

    // Exposes event history as read-only observable state.
    val events: StateFlow<List<DeviceEvent>> = _events.asStateFlow()

    /**
     * Adds a new event after removing expired entries.
     * Retains only the configured maximum number of events.
     */
    fun addEvent(event: DeviceEvent) {
        _events.update { currentEvents ->
            val validEvents = removeExpiredEvents(currentEvents)

            (validEvents + event)
                .takeLast(retentionConfig.maxEvents)
        }
    }

    /**
     * Removes all retained events without affecting monitoring.
     */
    fun clearEvents() {
        _events.value = emptyList()
    }

    /**
     * Removes events that have exceeded the configured retention age.
     */
    fun cleanupExpiredEvents() {
        _events.update { currentEvents ->
            removeExpiredEvents(currentEvents)
        }
    }

    // Filters events using the configured maximum age.
    private fun removeExpiredEvents(
        events: List<DeviceEvent>
    ): List<DeviceEvent> {
        val cutoffTime = currentTimeMillis() - retentionConfig.maxAgeMillis

        return events.filter { event ->
            event.timestamp >= cutoffTime
        }
    }
}
