# DeviceEventMonitor

An Android application built with Kotlin and Jetpack Compose to simulate, monitor, and display device events using Clean Architecture and MVVM.

## Features

- Start and stop device event monitoring.
- Generates simulated device events at random intervals of **2–3 seconds** while monitoring is active.
- Generates the first event after an initial 2–3-second delay.
- Appends new events to existing event history without replacing previous events.
- Displays event ID, type, severity, and timestamp.
- Supports INFO, WARNING, and ERROR severity levels.
- Provides severity-based filtering: All, INFO, WARNING, and ERROR.
- Displays newest events first.
- Shows total events received and warning count independently of the selected filter.
- Supports background monitoring through an Android Foreground Service.
- Provides a persistent notification with a Stop action.
- Supports clearing event history.
- Persists event history using Room Database.
- Automatically removes expired events and enforces event retention limits.

## Application Workflow

1. User taps **Start Monitoring**.
2. The application starts the Foreground Service.
3. The simulated data source waits 2–3 seconds before generating the first event.
4. New events are generated at random intervals of 2–3 seconds while monitoring remains active.
5. Each event is appended to the existing event history.
6. Events are persisted in Room Database.
7. The UI automatically updates with the newest event displayed first.
8. Total event and warning counts are updated.
9. Users can filter displayed events by All, INFO, WARNING, or ERROR severity.
10. Filtering is performed in memory and does not modify stored database records.
11. Monitoring continues when the application is minimized or the screen is locked, subject to Android restrictions.
12. The user can stop monitoring from the application or notification.
13. The user can clear event history without stopping monitoring.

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

## Severity Filtering

The application provides four filter options:

- **All:** Displays events of every severity.
- **INFO:** Displays informational events only.
- **WARNING:** Displays warning events only.
- **ERROR:** Displays error events only.

Filtering is performed on the in-memory event list in the ViewModel.

- Changing filters does not trigger additional database queries.
- Filtering does not delete or modify persisted events.
- Selecting All restores the complete event list.
- Event statistics remain independent of the selected filter.

## Event Retention

- Maximum events retained: 500.
- Maximum event age: 24 hours.
- Automatic cleanup interval: 5 minutes.
- Expired events are also checked when a new event is added.
- Maximum event count is enforced after insertion and during cleanup.
- Events are displayed newest first.
- Event history is persisted in Room Database and remains available after application process termination.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Clean Architecture
- Koin Dependency Injection
- Kotlin Coroutines and Flow
- StateFlow
- Room Database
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
- Severity-based event filtering.

### Domain Layer

- DeviceEvent and event-related models.
- DeviceEventRepository interface.
- Use cases for starting, stopping, observing and clearing events.

### Data Layer

- SimulatedDeviceDataSource for generating device events.
- EventHistoryDataSource for managing event history.
- Room Database for persistent event storage.
- DeviceEventEntity for mapping domain events to database records.
- DeviceEventDao for database operations.
- DeviceEventDatabase for Room configuration.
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
│   ├── local/
│   │   ├── DeviceEventDao.kt
│   │   ├── DeviceEventDatabase.kt
│   │   └── DeviceEventEntity.kt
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

- Data sources, database, DAO and repository are registered as singletons.
- Use cases are registered as factories.
- ViewModel dependencies are provided through Koin.
- Shared repository instances ensure that the Activity and Foreground Service access the same monitoring state and event history.

## Testing

### Unit Tests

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

### Room Instrumented Tests

Android instrumented tests verify actual Room database operations:

- Event insertion and retrieval.
- Clearing database records.
- Event persistence after closing and reopening the database.

### Mock Event Testing

A `MockDeviceEventFactory` generates predefined test events covering INFO, WARNING and ERROR severities.

These mock events are used in unit tests to verify event handling without waiting for the production event-generation interval.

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

Run Android instrumented tests on a connected device or emulator:

```bash
./gradlew connectedDebugAndroidTest
```

Install the debug application:

```bash
./gradlew installDebug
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

Room Database is used for persistent event history.

- Events are stored locally using Room.
- Room Flow exposes database changes to the data layer.
- The ViewModel observes event history and updates the UI.
- Event history remains available after application process termination.
- Event retention policies limit stored event history to 500 events and a maximum age of 24 hours.

### Design Rationale

Room Database was introduced to provide persistent event storage while maintaining the existing Clean Architecture boundaries.

The repository abstraction keeps database implementation details separate from the domain and presentation layers.

Severity filtering is performed in the ViewModel using the in-memory event list. This avoids unnecessary database queries when users switch between severity filters.

## Future Enhancements

- Integration with real hardware or Bluetooth devices.
- Export event logs.
- Support for multiple devices.
- Improved event analytics and monitoring dashboards.