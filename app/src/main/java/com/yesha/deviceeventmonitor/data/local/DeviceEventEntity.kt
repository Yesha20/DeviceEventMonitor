package com.yesha.deviceeventmonitor.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity

@Entity(tableName = "device_events")
data class DeviceEventEntity(

    @PrimaryKey
    val id: String,

    val type: String,

    val severity: String,

    val timestamp: Long
)

// Converts the domain model into a Room entity.
fun DeviceEvent.toEntity(): DeviceEventEntity {
    return DeviceEventEntity(
        id = id,
        type = type.name,
        severity = severity.name,
        timestamp = timestamp
    )
}

// Converts the Room entity back into the domain model.
fun DeviceEventEntity.toDomain(): DeviceEvent {
    return DeviceEvent(
        id = id,
        type = DeviceEventType.valueOf(type),
        severity = EventSeverity.valueOf(severity),
        timestamp = timestamp
    )
}