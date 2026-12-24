package com.yesha.deviceeventmonitor.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: DeviceEventEntity)

    @Query("SELECT * FROM device_events ORDER BY timestamp DESC")
    fun observeAllEvents(): Flow<List<DeviceEventEntity>>

    @Query("DELETE FROM device_events")
    suspend fun clearAllEvents()

    @Query("DELETE FROM device_events WHERE timestamp < :cutoffTime")
    suspend fun deleteExpiredEvents(cutoffTime: Long)

    @Query("""
        DELETE FROM device_events
        WHERE id NOT IN (
            SELECT id FROM device_events
            ORDER BY timestamp DESC
            LIMIT :maxEvents
        )
    """)
    suspend fun deleteEventsExceedingLimit(maxEvents: Int)
}