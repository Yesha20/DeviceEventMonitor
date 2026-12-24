package com.yesha.deviceeventmonitor.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.model.EventSeverity
import com.yesha.deviceeventmonitor.domain.usecase.ClearEventsUseCase
import com.yesha.deviceeventmonitor.domain.usecase.ObserveDeviceEventsUseCase
import com.yesha.deviceeventmonitor.domain.usecase.ObserveMonitoringStatusUseCase
import com.yesha.deviceeventmonitor.presentation.state.DeviceMonitoringUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Observes monitoring data and exposes screen state to the UI.
 */
class DeviceMonitoringViewModel(
    private val observeDeviceEventsUseCase: ObserveDeviceEventsUseCase,
    private val observeMonitoringStatusUseCase: ObserveMonitoringStatusUseCase,
    private val clearEventsUseCase: ClearEventsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeviceMonitoringUiState())
    val uiState: StateFlow<DeviceMonitoringUiState> = _uiState.asStateFlow()

    private val receivedEventIds = mutableSetOf<String>()

    private var allEvents: List<DeviceEvent> = emptyList()

    private var totalEventsReceived = 0
    private var warningCount = 0

    init {
        observeEvents()
        observeMonitoringStatus()
    }

    /**
     * Observes event history and counts newly received events.
     */
    private fun observeEvents() {
        viewModelScope.launch {
            observeDeviceEventsUseCase().collect { events ->

                allEvents = events

                val newEvents = events.filter { event ->
                    receivedEventIds.add(event.id)
                }

                totalEventsReceived += newEvents.size

                warningCount += newEvents.count { event ->
                    event.severity == EventSeverity.WARNING
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        events = allEvents
                            .filter { event ->
                                currentState.selectedSeverity == null ||
                                        event.severity == currentState.selectedSeverity
                            }
                            .asReversed(),
                        totalEventsReceived = totalEventsReceived,
                        warningCount = warningCount
                    )
                }
            }
        }
    }

    /**
     * Keeps the UI monitoring indicator synchronised with the repository.
     */
    private fun observeMonitoringStatus() {
        viewModelScope.launch {
            observeMonitoringStatusUseCase().collect { isMonitoring ->
                _uiState.update {
                    it.copy(isMonitoring = isMonitoring)
                }
            }
        }
    }

    /**
     * Clears event history and resets dashboard counters.
     */
    fun clearEvents() {
        receivedEventIds.clear()
        totalEventsReceived = 0
        warningCount = 0

        clearEventsUseCase()
    }
    /**
     * Updates the selected severity filter and refreshes visible events immediately.
     */
    fun updateSeverityFilter(severity: EventSeverity?) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedSeverity = severity,
                events = allEvents
                    .filter { event ->
                        severity == null || event.severity == severity
                    }
                    .asReversed()
            )
        }
    }
}
