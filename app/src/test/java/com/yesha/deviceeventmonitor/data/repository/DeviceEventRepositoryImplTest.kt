
package com.yesha.deviceeventmonitor.data.repository

import com.yesha.deviceeventmonitor.data.datasource.EventCleanupManager
import com.yesha.deviceeventmonitor.data.datasource.EventHistoryDataSource
import com.yesha.deviceeventmonitor.data.datasource.SimulatedDeviceDataSource
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import io.mockk.coVerify

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceEventRepositoryImplTest {

    private lateinit var simulatedDataSource: SimulatedDeviceDataSource
    private lateinit var eventHistoryDataSource: EventHistoryDataSource
    private lateinit var cleanupManager: EventCleanupManager
    private lateinit var repository: DeviceEventRepositoryImpl

    /**
     * Creates mocked dependencies before each test to isolate repository behaviour.
     */
    @Before
    fun setUp() {
        simulatedDataSource = mockk()
        eventHistoryDataSource = mockk(relaxed = true)
        cleanupManager = mockk(relaxed = true)

        repository = DeviceEventRepositoryImpl(
            simulatedDeviceDataSource = simulatedDataSource,
            eventHistoryDataSource = eventHistoryDataSource,
            eventCleanupManager = cleanupManager
        )
    }

    /**
     * Verifies that starting monitoring updates the repository status.
     */
    @Test
    fun `start monitoring should update monitoring status`() = runTest {
        every {
            simulatedDataSource.observeDeviceEvents()
        } returns flow {
            awaitCancellation()
        }

        repository.startMonitoring()

        assertEquals(true, repository.isMonitoring.value)
    }

    /**
     * Ensures repeated start requests do not create multiple event collectors.
     */
    @Test
    fun `starting monitoring twice should not create duplicate jobs`() = runTest {
        every {
            simulatedDataSource.observeDeviceEvents()
        } returns flow {
            awaitCancellation()
        }

        repository.startMonitoring()
        repository.startMonitoring()

        verify(exactly = 1) {
            simulatedDataSource.observeDeviceEvents()
        }
    }

    /**
     * Verifies that stopping monitoring updates the repository status.
     */
    @Test
    fun `stop monitoring should update monitoring status`() = runTest {
        every {
            simulatedDataSource.observeDeviceEvents()
        } returns flow {
            awaitCancellation()
        }

        repository.startMonitoring()
        repository.stopMonitoring()

        assertEquals(false, repository.isMonitoring.value)
    }

    /**
     * Verifies that generated events are forwarded to event history storage.
     */
    @Test
    fun `received event should be added to event history`() = runTest {
        val event = DeviceEvent(
            id = "EVT-001",
            type = DeviceEventType.DEVICE_CONNECTED,
            severity = EventSeverity.INFO,
            timestamp = 5_000L
        )

        every {
            simulatedDataSource.observeDeviceEvents()
        } returns flow {
            emit(event)
            awaitCancellation()
        }

        repository.startMonitoring()

        advanceTimeBy(100)

        coVerify(timeout = 1_000, exactly = 1) {
            eventHistoryDataSource.addEvent(event)
        }
    }

    /**
     * Ensures clearing event history does not stop an active monitoring session.
     */
    @Test
    fun `clear events should clear history without stopping monitoring`() = runTest {
        every {
            simulatedDataSource.observeDeviceEvents()
        } returns flow {
            awaitCancellation()
        }

        repository.startMonitoring()
        repository.clearEvents()

        coVerify(timeout = 1_000, exactly = 1) {
            eventHistoryDataSource.clearEvents()
        }

        assertEquals(true, repository.isMonitoring.value)
    }
}
