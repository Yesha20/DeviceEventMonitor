package com.yesha.deviceeventmonitor.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DeviceEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DeviceEventDatabase : RoomDatabase() {

    abstract fun deviceEventDao(): DeviceEventDao
}