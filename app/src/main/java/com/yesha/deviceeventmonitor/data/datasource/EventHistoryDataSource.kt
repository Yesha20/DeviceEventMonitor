package com.yesha.deviceeventmonitor.data.datasource

import com.yesha.deviceeventmonitor.data.local.DeviceEventDao
import com.yesha.deviceeventmonitor.data.local.toDomain
import com.yesha.deviceeventmonitor.data.local.toEntity
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Manages device event history using Room Database.
 *
 * Applies configured event retention limits and exposes
 * database changes as a Flow.
 */
class EventHistoryDataSource(
    private val deviceEventDao: DeviceEventDao,
    private val retentionConfig: EventRetentionConfig,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis
) {

    // Observes persisted events and converts them into domain models.
    val events: Flow<List<DeviceEvent>> =
        deviceEventDao.observeAllEvents().map { entities ->
            entities.map { it.toDomain() }
        }

    /**
     * Adds an event after removing expired entries.
     * Retains only the configured maximum number of events.
     */
    suspend fun addEvent(event: DeviceEvent) {
        val cutoffTime = currentTimeMillis() - retentionConfig.maxAgeMillis

        deviceEventDao.deleteExpiredEvents(cutoffTime)
        deviceEventDao.insertEvent(event.toEntity())
        deviceEventDao.deleteEventsExceedingLimit(retentionConfig.maxEvents)
    }

    /**
     * Removes all retained events without affecting monitoring.
     */
    suspend fun clearEvents() {
        deviceEventDao.clearAllEvents()
    }

    /**
     * Removes events that have exceeded the configured retention age.
     */
    suspend fun cleanupExpiredEvents() {
        val cutoffTime = currentTimeMillis() - retentionConfig.maxAgeMillis
        deviceEventDao.deleteExpiredEvents(cutoffTime)
        deviceEventDao.deleteEventsExceedingLimit(retentionConfig.maxEvents)
    }
}