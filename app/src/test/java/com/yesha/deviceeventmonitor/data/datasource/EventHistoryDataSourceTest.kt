
package com.yesha.deviceeventmonitor.data.datasource

import com.yesha.deviceeventmonitor.MockDeviceEventFactory
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class EventHistoryDataSourceTest {

    private var currentTime = 5_000L

    private lateinit var dataSource: EventHistoryDataSource

    @Before
    fun setUp() {
        val retentionConfig = EventRetentionConfig(
            maxEvents = 2,
            maxAgeMillis = 1_000L,
            cleanupIntervalMillis = 500L
        )

        dataSource = EventHistoryDataSource(
            retentionConfig = retentionConfig,
            currentTimeMillis = { currentTime }
        )
    }

    @Test
    fun `adding event should update event history`() {
        val event = createEvent("EVT-001")

        dataSource.addEvent(event)

        assertEquals(
            listOf(event),
            dataSource.events.value
        )
    }

    @Test
    fun `adding more than maximum events should retain latest events`() {
        val firstEvent = createEvent("EVT-001")
        val secondEvent = createEvent("EVT-002")
        val thirdEvent = createEvent("EVT-003")

        dataSource.addEvent(firstEvent)
        dataSource.addEvent(secondEvent)
        dataSource.addEvent(thirdEvent)

        assertEquals(
            listOf(secondEvent, thirdEvent),
            dataSource.events.value
        )
    }

    @Test
    fun `cleanup should remove expired events`() {
        val expiredEvent = createEvent(
            id = "EVT-001",
            timestamp = 3_500L
        )

        val validEvent = createEvent(
            id = "EVT-002",
            timestamp = 4_500L
        )

        dataSource.addEvent(expiredEvent)
        dataSource.addEvent(validEvent)

        dataSource.cleanupExpiredEvents()

        assertEquals(
            listOf(validEvent),
            dataSource.events.value
        )
    }

    @Test
    fun `clearing events should empty event history`() {
        dataSource.addEvent(createEvent("EVT-001"))
        dataSource.addEvent(createEvent("EVT-002"))

        dataSource.clearEvents()

        assertEquals(
            emptyList<DeviceEvent>(),
            dataSource.events.value
        )
    }


    /**
     * Verifies that adding five predefined mock events
     * updates the event history and retains all five events.
     */
    @Test
    fun `adding mock events should update event history`() {
        // Arrange: Configure history to retain all five mock events.
        val testDataSource = EventHistoryDataSource(
            retentionConfig = EventRetentionConfig(maxEvents = 10)
        )
        val mockEvents = MockDeviceEventFactory.createMockEvents()

        // Act: Add all predefined mock events.
        mockEvents.forEach { testDataSource.addEvent(it) }

        // Assert: Verify that all events are retained.
        assertEquals(5, testDataSource.events.value.size)
        assertEquals("EVT-001", testDataSource.events.value.first().id)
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
