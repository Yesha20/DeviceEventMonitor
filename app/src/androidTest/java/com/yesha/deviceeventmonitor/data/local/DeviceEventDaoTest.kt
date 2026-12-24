package com.yesha.deviceeventmonitor.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeviceEventDaoTest {

    private lateinit var database: DeviceEventDatabase
    private lateinit var dao: DeviceEventDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            DeviceEventDatabase::class.java
        ).allowMainThreadQueries().build()

        dao = database.deviceEventDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    // Verifies that an inserted event can be retrieved from the database.
    @Test
    fun insertingEventShouldMakeItAvailableInDatabase() = runTest {
        val event = DeviceEventEntity(
            id = "EVT-001",
            type = "DEVICE_CONNECTED",
            severity = "INFO",
            timestamp = 1_000L
        )

        dao.insertEvent(event)

        val events = dao.observeAllEvents().first()

        assertEquals(1, events.size)
        assertEquals(event, events.first())
    }

    // Verifies that clearing the database removes all stored events.
    @Test
    fun clearingEventsShouldRemoveAllDatabaseRecords() = runTest {
        dao.insertEvent(
            DeviceEventEntity(
                id = "EVT-001",
                type = "DEVICE_CONNECTED",
                severity = "INFO",
                timestamp = 1_000L
            )
        )

        dao.clearAllEvents()

        val events = dao.observeAllEvents().first()

        assertTrue(events.isEmpty())
    }

    // Verifies that events remain available after closing and reopening the database.
    @Test
    fun eventsShouldPersistAfterDatabaseReopened()  = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "persistence_test_database"

        var persistentDatabase = Room.databaseBuilder(
            context,
            DeviceEventDatabase::class.java,
            databaseName
        ).build()

        try {
            val event = DeviceEventEntity(
                id = "EVT-PERSIST-001",
                type = "DEVICE_CONNECTED",
                severity = "INFO",
                timestamp = 2_000L
            )

            persistentDatabase.deviceEventDao().insertEvent(event)
            persistentDatabase.close()

            persistentDatabase = Room.databaseBuilder(
                context,
                DeviceEventDatabase::class.java,
                databaseName
            ).build()

            val events = persistentDatabase.deviceEventDao()
                .observeAllEvents()
                .first()

            assertEquals(1, events.size)
            assertEquals(event, events.first())
        } finally {
            persistentDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }
}