package com.yesha.deviceeventmonitor.data.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Manages periodic cleanup of expired device events.
 *
 * Uses the provided CoroutineScope so the cleanup lifecycle
 * remains controlled by the repository.
 */
class EventCleanupManager(
    private val eventHistoryDataSource: EventHistoryDataSource,
    private val retentionConfig: EventRetentionConfig
) {

    private var cleanupJob: Job? = null

    /**
     * Starts a single periodic cleanup job.
     * Avoids creating duplicate cleanup jobs.
     */
    fun start(scope: CoroutineScope) {
        if (cleanupJob?.isActive == true) return

        cleanupJob = scope.launch {
            while (isActive) {
                delay(retentionConfig.cleanupIntervalMillis)
                eventHistoryDataSource.cleanupExpiredEvents()
            }
        }
    }

    /**
     * Stops the periodic cleanup job and waits for cancellation.
     */
    suspend fun stop() {
        cleanupJob?.cancelAndJoin()
        cleanupJob = null
    }
}
