
package com.yesha.deviceeventmonitor.data.datasource

import com.yesha.deviceeventmonitor.MockDeviceEventFactory
import com.yesha.deviceeventmonitor.data.local.DeviceEventDao
import com.yesha.deviceeventmonitor.data.local.DeviceEventEntity
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class EventHistoryDataSourceTest {

    private var currentTime = 5_000L

    private lateinit var deviceEventDao: DeviceEventDao
    private lateinit var dataSource: EventHistoryDataSource

    @Before
    fun setUp() {
        deviceEventDao = mockk()

        coEvery { deviceEventDao.deleteExpiredEvents(any()) } returns Unit
        coEvery { deviceEventDao.insertEvent(any()) } returns Unit
        coEvery { deviceEventDao.deleteEventsExceedingLimit(any()) } returns Unit
        coEvery { deviceEventDao.clearAllEvents() } returns Unit

        every { deviceEventDao.observeAllEvents() } returns flowOf(emptyList())

        dataSource = EventHistoryDataSource(
            deviceEventDao = deviceEventDao,
            retentionConfig = EventRetentionConfig(
                maxEvents = 2,
                maxAgeMillis = 1_000L,
                cleanupIntervalMillis = 500L
            ),
            currentTimeMillis = { currentTime }
        )
    }

    // Verifies that adding an event persists it and applies retention rules.
    @Test
    fun `adding event should insert event into database`() = runTest {
        val event = createEvent("EVT-001")

        dataSource.addEvent(event)

        coVerify(exactly = 1) {
            deviceEventDao.deleteExpiredEvents(4_000L)
        }
        coVerify(exactly = 1) {
            deviceEventDao.insertEvent(
                DeviceEventEntity(
                    id = event.id,
                    type = event.type.name,
                    severity = event.severity.name,
                    timestamp = event.timestamp
                )
            )
        }
        coVerify(exactly = 1) {
            deviceEventDao.deleteEventsExceedingLimit(2)
        }
    }

    // Verifies that the configured maximum event count is applied after insertion.
    @Test
    fun `adding event should enforce maximum event limit`() = runTest {
        dataSource.addEvent(createEvent("EVT-001"))

        coVerify(exactly = 1) {
            deviceEventDao.deleteEventsExceedingLimit(2)
        }
    }

    // Verifies that database entities are converted into domain events.
    @Test
    fun `observing events should return domain models`() = runTest {
        val entity = DeviceEventEntity(
            id = "EVT-001",
            type = DeviceEventType.DEVICE_CONNECTED.name,
            severity = EventSeverity.INFO.name,
            timestamp = currentTime
        )

        every {
            deviceEventDao.observeAllEvents()
        } returns flowOf(listOf(entity))

// Recreate the data source after configuring the DAO response.
        dataSource = EventHistoryDataSource(
            deviceEventDao = deviceEventDao,
            retentionConfig = EventRetentionConfig(
                maxEvents = 2,
                maxAgeMillis = 1_000L,
                cleanupIntervalMillis = 500L
            ),
            currentTimeMillis = { currentTime }
        )

        val events = dataSource.events.first()

        assertEquals(
            listOf(createEvent("EVT-001")),
            events
        )
    }

    // Verifies that cleanup removes expired events and enforces the event limit.
    @Test
    fun `cleanup should remove expired events and enforce maximum limit`() = runTest {
        dataSource.cleanupExpiredEvents()

        coVerify(exactly = 1) {
            deviceEventDao.deleteExpiredEvents(4_000L)
        }
        coVerify(exactly = 1) {
            deviceEventDao.deleteEventsExceedingLimit(2)
        }
    }

    // Verifies that clearing event history deletes all database records.
    @Test
    fun `clearing events should clear database history`() = runTest {
        dataSource.clearEvents()

        coVerify(exactly = 1) {
            deviceEventDao.clearAllEvents()
        }
    }

    // Verifies that predefined mock events are persisted individually.
    @Test
    fun `adding mock events should persist all events`() = runTest {
        val mockEvents = MockDeviceEventFactory.createMockEvents()

        mockEvents.forEach { event ->
            dataSource.addEvent(event)
        }

        coVerify(exactly = 5) {
            deviceEventDao.insertEvent(any())
        }
    }

    private fun createEvent(
        id: String,
        timestamp: Long = currentTime
    ): DeviceEvent {
        return DeviceEvent(
            id = id,
            type = DeviceEventType.DEVICE_CONNECTED,
            severity = EventSeverity.INFO,
            timestamp = timestamp
        )
    }
}
