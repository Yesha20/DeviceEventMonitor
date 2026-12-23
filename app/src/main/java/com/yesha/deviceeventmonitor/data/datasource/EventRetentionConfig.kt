package com.yesha.deviceeventmonitor.data.datasource

/**
 * Defines event history limits and periodic cleanup intervals.
 *
 * @param maxEvents Maximum number of events retained in history.
 * @param maxAgeMillis Maximum age of an event before it expires.
 * @param cleanupIntervalMillis Interval between periodic cleanup operations.
 */
data class EventRetentionConfig(
    val maxEvents: Int = 500,
    val maxAgeMillis: Long = 24 * 60 * 60 * 1000L,
    val cleanupIntervalMillis: Long = 5 * 60 * 1000L
) {

    init {
        // Ensures event history always has a valid capacity.
        require(maxEvents > 0) {
            "Maximum event count must be greater than zero."
        }

        // Prevents invalid or zero event retention periods.
        require(maxAgeMillis > 0) {
            "Maximum event age must be greater than zero."
        }

        // Ensures periodic cleanup runs at a valid interval.
        require(cleanupIntervalMillis > 0) {
            "Cleanup interval must be greater than zero."
        }
    }
}
