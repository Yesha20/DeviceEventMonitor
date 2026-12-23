# DeviceEventMonitor

An Android application built with Kotlin and Jetpack Compose to simulate, monitor, and display device events using Clean Architecture and MVVM.

## Features

- Start and stop device event monitoring.
- Generates **one new simulated device event every 1 minute (60 seconds)** while monitoring is active.
- Generates the first event after an initial 60-second delay.
- Appends new events to existing event history without replacing previous events.
- Displays event ID, type, severity, and timestamp.
- Supports INFO, WARNING, and ERROR severity levels.
- Displays newest events first.
- Shows total events received and warning count.
- Supports background monitoring through an Android Foreground Service.
- Provides a persistent notification with a Stop action.
- Supports clearing event history.
- Automatically removes expired events.

## Application Workflow

1. User taps **Start Monitoring**.
2. The application starts the Foreground Service.
3. The simulated data source waits **1 minute (60 seconds)** before generating the first event.
4. A new event is generated **every 1 minute (60 seconds)** while monitoring remains active.
5. Each event is appended to the existing event history; previous events are not replaced.
6. The UI automatically updates with the newest event displayed first.
7. Total event and warning counts are updated.
8. Monitoring continues when the application is minimized or the screen is locked, subject to Android restrictions.
9. The user can stop monitoring from the application or notification.
10. The user can clear event history without stopping monitoring.

## Event Details

Each generated event contains:

- **Event ID:** Unique identifier for the event.
- **Event Type:** Represents the device activity or condition.
- **Severity:** INFO, WARNING or ERROR.
- **Timestamp:** Time at which the event was generated.

### Supported Event Types

| Event Type | Severity |
|---|---|
| DEVICE_CONNECTED | INFO |
| SENSOR_READING | INFO |
| STATUS_UPDATED | INFO |
| TEMPERATURE_WARNING | WARNING |
| LOW_BATTERY | WARNING |
| UNEXPECTED_RESPONSE | ERROR |
| COMMUNICATION_TIMEOUT | ERROR |

## Event Retention

- Maximum events retained: 500.
- Maximum event age: 24 hours.
- Automatic cleanup interval: 5 minutes.
- Expired events are also checked when a new event is added.
- Events are displayed newest first.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Clean Architecture
- Koin Dependency Injection
- Kotlin Coroutines and Flow
- StateFlow
- Android Foreground Service
- JUnit
- MockK
- Turbine
- Coroutines Test

## Architecture

The application follows Clean Architecture with three main layers.

### Presentation Layer

- Jetpack Compose UI components.
- DeviceMonitoringScreen.
- DeviceMonitoringViewModel.
- UI state management using StateFlow.

### Domain Layer

- DeviceEvent and event-related models.
- DeviceEventRepository interface.
- Use cases for starting, stopping, observing and clearing events.

### Data Layer

- SimulatedDeviceDataSource for generating device events.
- EventHistoryDataSource for managing event history.
- EventCleanupManager for periodic cleanup.
- DeviceEventRepositoryImpl for coordinating event generation and storage.

## Project Structure

```text
com.yesha.deviceeventmonitor/
├── data/
│   ├── datasource/
│   │   ├── EventCleanupManager.kt
│   │   ├── EventHistoryDataSource.kt
│   │   ├── EventRetentionConfig.kt
│   │   └── SimulatedDeviceDataSource.kt
│   └── repository/
│       └── DeviceEventRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   └── DeviceEvent.kt
│   ├── repository/
│   │   └── DeviceEventRepository.kt
│   └── usecase/
├── presentation/
│   ├── components/
│   ├── screen/
│   ├── state/
│   └── viewmodel/
├── service/
│   └── DeviceMonitoringService.kt
├── di/
│   └── AppModule.kt
├── MainActivity.kt
└── DeviceEventMonitorApp.kt
```

## Dependency Injection

Koin is used for dependency injection.

- Data sources and repository are registered as singletons.
- Use cases are registered as factories.
- ViewModel dependencies are provided through Koin.
- Shared repository instances ensure that the Activity and Foreground Service access the same monitoring state and event history.

## Testing

Unit tests cover:

- Event history management and retention.
- Adding and clearing events.
- Expired event cleanup.
- Repository monitoring operations.
- Duplicate monitoring prevention.
- Event collection and clearing.
- ViewModel state updates and statistics.
- Event ordering and warning count calculations.
- Predefined mock event handling.

### Mock Event Testing

A `MockDeviceEventFactory` generates predefined test events covering INFO, WARNING and ERROR severities.

These mock events are used in unit tests to verify event handling without waiting for the 60-second production event-generation interval.

Mock data is maintained separately from production event generation.

## Build and Run

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle.
4. Run the application on an Android device or emulator.

Run unit tests and build the application:

```bash
./gradlew clean testDebugUnitTest assembleDebug
```

## Design Principles

- Single Responsibility Principle.
- Open/Closed Principle.
- Liskov Substitution Principle.
- Interface Segregation Principle.
- Dependency Inversion Principle.
- Separation of concerns.
- Repository and Use Case patterns.
- Dependency injection using Koin.

## Technical Decisions and Limitations

### Foreground Service

The application uses an Android Foreground Service with the `specialUse` service type to support continuous device event monitoring when the application is minimized or the screen is locked.

A persistent notification is displayed while monitoring is active, allowing users to stop monitoring directly from the notification.

The `specialUse` service type is subject to Android platform restrictions and Google Play policies. Its eligibility must be reviewed before production distribution.

### Event Storage

Currently, event history is maintained in memory using Kotlin StateFlow.

- Events remain available while the application process is alive.
- Event history is not persisted across process termination or device restart.
- The Foreground Service does not guarantee that Android will keep the application process alive indefinitely.

### Design Rationale

In-memory storage was chosen because the assignment focuses on real-time event generation, monitoring and UI updates rather than persistent storage.

The repository abstraction allows Room Database to be introduced later without requiring major changes to the domain or presentation layers.

## Future Enhancements

- Integration with real hardware or Bluetooth devices.
- Room Database for persistent event history.
- Event filtering and search.
- Export event logs.
- Support for multiple devices.
- Improved event analytics and monitoring dashboards.