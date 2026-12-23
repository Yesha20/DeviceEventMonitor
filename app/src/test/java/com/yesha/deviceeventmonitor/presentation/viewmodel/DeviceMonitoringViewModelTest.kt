
package com.yesha.deviceeventmonitor.presentation.viewmodel

import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.usecase.ClearEventsUseCase
import com.yesha.deviceeventmonitor.domain.usecase.ObserveDeviceEventsUseCase
import com.yesha.deviceeventmonitor.domain.usecase.ObserveMonitoringStatusUseCase
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import com.yesha.deviceeventmonitor.domain.model.DeviceEventType
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import io.mockk.verify

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceMonitoringViewModelTest {

    // Uses a controllable dispatcher for predictable ViewModel coroutine execution.
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var observeEventsUseCase: ObserveDeviceEventsUseCase
    private lateinit var observeMonitoringStatusUseCase: ObserveMonitoringStatusUseCase
    private lateinit var clearEventsUseCase: ClearEventsUseCase

    // Mutable flows let each test simulate repository updates.
    private lateinit var eventsFlow: MutableStateFlow<List<DeviceEvent>>
    private lateinit var monitoringStatusFlow: MutableStateFlow<Boolean>

    private lateinit var viewModel: DeviceMonitoringViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        eventsFlow = MutableStateFlow(emptyList())
        monitoringStatusFlow = MutableStateFlow(false)

        observeEventsUseCase = mockk()
        observeMonitoringStatusUseCase = mockk()
        clearEventsUseCase = mockk()

        every { observeEventsUseCase() } returns eventsFlow
        every { observeMonitoringStatusUseCase() } returns monitoringStatusFlow
        every { clearEventsUseCase() } just runs

        viewModel = DeviceMonitoringViewModel(
            observeDeviceEventsUseCase = observeEventsUseCase,
            observeMonitoringStatusUseCase = observeMonitoringStatusUseCase,
            clearEventsUseCase = clearEventsUseCase
        )
    }

    @After
    fun tearDown() {
        // Restore the original Main dispatcher after each test.
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should contain empty events and stopped monitoring`() =
        runTest(testDispatcher) {

            // Allow the ViewModel's initial collection coroutines to execute.
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(false, state.isMonitoring)
            assertEquals(emptyList<DeviceEvent>(), state.events)
            assertEquals(0, state.totalEventsReceived)
            assertEquals(0, state.warningCount)
        }

    // Verifies that the UI state reflects monitoring status changes from the repository.
    @Test
    fun `monitoring status update should reflect in ui state`() = runTest(testDispatcher) {
        // Simulate the repository reporting that monitoring has started.
        monitoringStatusFlow.value = true

        advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.isMonitoring)

        // Simulate the repository reporting that monitoring has stopped.
        monitoringStatusFlow.value = false
        advanceUntilIdle()

        assertEquals(false, viewModel.uiState.value.isMonitoring)
    }


    // Verifies that newly received device events are reflected in the UI state.
    @Test
    fun `new events should be added to ui state`() = runTest(testDispatcher) {

        val event = DeviceEvent(
            id = "EVT-001",
            type = DeviceEventType.DEVICE_CONNECTED,
            severity = EventSeverity.INFO,
            timestamp = 1_000L
        )

        // Simulate the repository emitting a new device event.
        eventsFlow.value = listOf(event)
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(1, state.events.size)
        assertEquals(event, state.events.first())
        assertEquals(1, state.totalEventsReceived)
        assertEquals(0, state.warningCount)
    }


    // Verifies that the UI displays the newest device event before older events.
    @Test
    fun `events should be displayed in newest first order`() = runTest(testDispatcher) {

        val olderEvent = DeviceEvent(
            id = "EVT-001",
            type = DeviceEventType.DEVICE_CONNECTED,
            severity = EventSeverity.INFO,
            timestamp = 1_000L
        )

        val newerEvent = DeviceEvent(
            id = "EVT-002",
            type = DeviceEventType.LOW_BATTERY,
            severity = EventSeverity.WARNING,
            timestamp = 2_000L
        )

        // Simulate the repository emitting events in chronological order.
        eventsFlow.value = listOf(olderEvent, newerEvent)
        advanceUntilIdle()

        val displayedEvents = viewModel.uiState.value.events

        assertEquals(2, displayedEvents.size)
        assertEquals(newerEvent, displayedEvents[0])
        assertEquals(olderEvent, displayedEvents[1])
    }


    // Verifies that total event and warning counters are updated correctly when new events arrive.
    @Test
    fun `event counters should update when new events arrive`() = runTest(testDispatcher) {

        val events = listOf(
            DeviceEvent(
                id = "EVT-001",
                type = DeviceEventType.DEVICE_CONNECTED,
                severity = EventSeverity.INFO,
                timestamp = 1_000L
            ),
            DeviceEvent(
                id = "EVT-002",
                type = DeviceEventType.LOW_BATTERY,
                severity = EventSeverity.WARNING,
                timestamp = 2_000L
            ),
            DeviceEvent(
                id = "EVT-003",
                type = DeviceEventType.UNEXPECTED_RESPONSE,
                severity = EventSeverity.ERROR,
                timestamp = 3_000L
            ),
            DeviceEvent(
                id = "EVT-004",
                type = DeviceEventType.TEMPERATURE_WARNING,
                severity = EventSeverity.WARNING,
                timestamp = 4_000L
            )
        )

        // Simulate receiving four events with two warnings.
        eventsFlow.value = events
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(4, state.totalEventsReceived)
        assertEquals(2, state.warningCount)
    }


    // Verifies that the clear events action is delegated to the ClearEventsUseCase.
    @Test
    fun `clear events should invoke clear events use case`() = runTest(testDispatcher) {

        // Trigger the clear events action from the ViewModel.
        viewModel.clearEvents()

        verify(exactly = 1) {
            clearEventsUseCase()
        }
    }


    // Verifies that clearing events resets the dashboard counters and event history without stopping monitoring.
    @Test
    fun `clear events should reset counters and preserve monitoring status`() =
        runTest(testDispatcher) {

            val events = listOf(
                DeviceEvent(
                    id = "EVT-001",
                    type = DeviceEventType.DEVICE_CONNECTED,
                    severity = EventSeverity.INFO,
                    timestamp = 1_000L
                ),
                DeviceEvent(
                    id = "EVT-002",
                    type = DeviceEventType.LOW_BATTERY,
                    severity = EventSeverity.WARNING,
                    timestamp = 2_000L
                )
            )

            // Populate the dashboard with events and start monitoring.
            eventsFlow.value = events
            monitoringStatusFlow.value = true
            advanceUntilIdle()

            // Clear the event history through the ViewModel.
            viewModel.clearEvents()

            // Simulate the repository emitting the cleared event history.
            eventsFlow.value = emptyList()
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(emptyList<DeviceEvent>(), state.events)
            assertEquals(0, state.totalEventsReceived)
            assertEquals(0, state.warningCount)
            assertEquals(true, state.isMonitoring)
        }




}
