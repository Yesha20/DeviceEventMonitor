package com.yesha.deviceeventmonitor.data.repository

import com.yesha.deviceeventmonitor.data.datasource.EventCleanupManager
import com.yesha.deviceeventmonitor.data.datasource.EventHistoryDataSource
import com.yesha.deviceeventmonitor.data.datasource.SimulatedDeviceDataSource
import com.yesha.deviceeventmonitor.domain.model.DeviceEvent
import com.yesha.deviceeventmonitor.domain.repository.DeviceEventRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates event generation, event history and periodic cleanup.
 */
class DeviceEventRepositoryImpl(
    private val simulatedDeviceDataSource: SimulatedDeviceDataSource,
    private val eventHistoryDataSource: EventHistoryDataSource,
    private val eventCleanupManager: EventCleanupManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO
) : DeviceEventRepository {

    private val repositoryScope = CoroutineScope(
        SupervisorJob() + dispatcher
    )

    private val monitoringMutex = Mutex()

    private val _isMonitoring = MutableStateFlow(false)
    override val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    private var monitoringJob: Job? = null

    override fun observeEvents(): Flow<List<DeviceEvent>> {
        return eventHistoryDataSource.events
    }

    /**
     * Starts event generation and periodic history cleanup.
     * Prevents multiple monitoring jobs from running simultaneously.
     */
    override suspend fun startMonitoring() {
        monitoringMutex.withLock {
            if (monitoringJob?.isActive == true) return

            eventCleanupManager.start(repositoryScope)

            monitoringJob = repositoryScope.launch {
                try {
                    simulatedDeviceDataSource
                        .observeDeviceEvents()
                        .collect { event ->
                            eventHistoryDataSource.addEvent(event)
                        }
                } finally {
                    eventCleanupManager.stop()
                    _isMonitoring.value = false
                }
            }

            _isMonitoring.value = true
        }
    }

    /**
     * Stops event generation and waits for periodic cleanup to finish.
     */
    override suspend fun stopMonitoring() {
        monitoringMutex.withLock {
            monitoringJob?.cancelAndJoin()
            monitoringJob = null
            _isMonitoring.value = false
        }
    }

    /**
     * Clears event history
     */
    override fun clearEvents() {
        repositoryScope.launch {
            eventHistoryDataSource.clearEvents()
        }
    }
}
