
package com.yesha.deviceeventmonitor.di

import com.yesha.deviceeventmonitor.data.datasource.EventCleanupManager
import com.yesha.deviceeventmonitor.data.datasource.EventHistoryDataSource
import com.yesha.deviceeventmonitor.data.datasource.EventRetentionConfig
import com.yesha.deviceeventmonitor.data.datasource.SimulatedDeviceDataSource
import com.yesha.deviceeventmonitor.data.repository.DeviceEventRepositoryImpl
import com.yesha.deviceeventmonitor.domain.repository.DeviceEventRepository
import com.yesha.deviceeventmonitor.domain.usecase.ClearEventsUseCase
import com.yesha.deviceeventmonitor.domain.usecase.ObserveDeviceEventsUseCase
import com.yesha.deviceeventmonitor.domain.usecase.ObserveMonitoringStatusUseCase
import com.yesha.deviceeventmonitor.domain.usecase.StartMonitoringUseCase
import com.yesha.deviceeventmonitor.domain.usecase.StopMonitoringUseCase
import com.yesha.deviceeventmonitor.presentation.viewmodel.DeviceMonitoringViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import androidx.room.Room
import com.yesha.deviceeventmonitor.data.local.DeviceEventDatabase
import com.yesha.deviceeventmonitor.data.local.DeviceEventDao
import org.koin.android.ext.koin.androidContext

/**
 * Defines application dependencies and their lifecycle scopes using Koin.
 */
val appModule = module {

    // Provides the dispatcher used for background data operations.
    single<CoroutineDispatcher> {
        Dispatchers.IO
    }

    // Room Database: provides persistent event storage.
    single<DeviceEventDatabase> {
        Room.databaseBuilder(
            androidContext(),
            DeviceEventDatabase::class.java,
            "device_event_database"
        ).build()
    }

// Provides the DAO used to access event records.
    single<DeviceEventDao> {
        get<DeviceEventDatabase>().deviceEventDao()
    }

    // Data layer: shared data sources and event retention configuration.
    single {
        EventRetentionConfig()
    }

    single {
        EventHistoryDataSource(
            deviceEventDao = get(),
            retentionConfig = get(),
            currentTimeMillis = System::currentTimeMillis
        )
    }

    single {
        SimulatedDeviceDataSource()
    }

    single {
        EventCleanupManager(
            eventHistoryDataSource = get(),
            retentionConfig = get()
        )
    }

    // Repository: maintains shared monitoring and event history state.
    single<DeviceEventRepository> {
        DeviceEventRepositoryImpl(
            simulatedDeviceDataSource = get(),
            eventHistoryDataSource = get(),
            eventCleanupManager = get(),
            dispatcher = get()
        )
    }

    // Domain layer: use cases encapsulate individual application operations.
    factory {
        StartMonitoringUseCase(get())
    }

    factory {
        StopMonitoringUseCase(get())
    }

    factory {
        ObserveDeviceEventsUseCase(get())
    }

    factory {
        ClearEventsUseCase(get())
    }

    factory {
        ObserveMonitoringStatusUseCase(get())
    }

    // Presentation layer: Koin manages the ViewModel lifecycle.
    viewModel {
        DeviceMonitoringViewModel(
            observeDeviceEventsUseCase = get(),
            observeMonitoringStatusUseCase = get(),
            clearEventsUseCase = get()
        )
    }
}
