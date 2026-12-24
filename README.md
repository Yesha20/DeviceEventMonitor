# DeviceEventMonitor

An Android application built using **Kotlin, Jetpack Compose, Clean Architecture, MVVM, Kotlin Coroutines, Flow, Room Database, and Koin**.

The application simulates a device that asynchronously generates events and displays them in real time. Users can start or stop monitoring, filter events by severity, clear event history, and retain events across application restarts using Room Database.

## Features

- **Asynchronous Event Generation:** Simulates device events at random intervals of 2–3 seconds.
- **Real-Time Monitoring:** Displays incoming events using Kotlin Flow.
- **Start and Stop Monitoring:** Allows users to control device monitoring.
- **Background Monitoring:** Uses an Android foreground service to support monitoring while the application is in the background.
- **Event Severity:** Supports INFO, WARNING, and ERROR event levels.
- **Severity Filtering:** Filter events using All, INFO, WARNING, and ERROR options.
- **Event Counters:** Displays the total number of events received and warning count.
- **Room Database Persistence:** Stores events locally so that event history survives application restarts.
- **Event Retention:** Maintains a maximum of 500 events and removes events older than 24 hours.
- **Periodic Cleanup:** Performs expired-event cleanup every 5 minutes.
- **Clear Events:** Allows users to clear stored event history.
- **Dependency Injection:** Uses Koin for dependency management.
- **Unit and Instrumented Testing:** Includes tests for application logic and Room database operations.

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Declarative UI |
| Clean Architecture | Separation of responsibilities |
| MVVM | Presentation architecture |
| Kotlin Coroutines | Asynchronous operations |
| Kotlin Flow | Reactive event streams |
| StateFlow | Observable UI state |
| Room Database | Local event persistence |
| Koin | Dependency injection |
| JUnit | Unit testing |
| MockK | Dependency mocking |
| Turbine | Flow testing |
| AndroidX Test | Instrumented testing |
| KSP | Room annotation processing |

## Architecture

The application follows Clean Architecture with MVVM.

### 1. Presentation Layer

Responsible for displaying the monitoring interface and handling user interactions.

Components:
- `DeviceMonitoringScreen` – Jetpack Compose UI.
- `DeviceMonitoringViewModel` – Manages UI state and user actions.
- `DeviceMonitoringUiState` – Represents the current screen state.

### 2. Domain Layer

Contains the application's business logic and contracts.

Components:
- `DeviceEvent` – Domain model representing a device event.
- `DeviceEventRepository` – Repository contract.
- Use cases – Encapsulate application operations such as starting monitoring, stopping monitoring, observing events, and clearing events.

### 3. Data Layer

Responsible for event generation, persistence, and repository implementation.

Components:
- `SimulatedDeviceDataSource` – Generates simulated device events.
- `EventHistoryDataSource` – Manages event history using Room.
- `EventCleanupManager` – Handles periodic event cleanup.
- `EventRetentionConfig` – Defines event retention policies.
- `DeviceEventRepositoryImpl` – Implements the domain repository contract.

### 4. Dependency Injection

Koin is used to provide dependencies across application layers, including repositories, data sources, use cases, Room database components, and ViewModels.

## Project Structure

```text
com.yesha.deviceeventmonitor/
│
├── data/
│   │
│   ├── datasource/
│   │   ├── EventCleanupManager.kt
│   │   ├── EventHistoryDataSource.kt
│   │   ├── EventRetentionConfig.kt
│   │   └── SimulatedDeviceDataSource.kt
│   │
│   ├── local/                         
│   │   ├── DeviceEventEntity.kt      
│   │   ├── DeviceEventDao.kt          
│   │   └── DeviceEventDatabase.kt     
│   │
│   └── repository/
│       └── DeviceEventRepositoryImpl.kt
│
├── domain/
│   ├── model/
│   │   └── DeviceEvent.kt
│   ├── repository/
│   │   └── DeviceEventRepository.kt
│   └── usecase/
│
├── presentation/
│   ├── components/
│   ├── screen/
│   │   └── DeviceMonitoringScreen.kt
│   ├── state/
│   │   └── DeviceMonitoringUiState.kt
│   └── viewmodel/
│       └── DeviceMonitoringViewModel.kt
│
├── service/
│   └── DeviceMonitoringService.kt
│
├── di/
│   └── AppModule.kt
│
├── MainActivity.kt
└── DeviceEventMonitorApp.kt
```

## Room Database Implementation

Room Database is used for persistent local storage of device events.

The implementation consists of three main components:

### DeviceEventEntity

Represents the database table used to store device events.

- Maps the domain event model to a database entity.
- Stores event ID, event type, severity, and timestamp.
- Provides mapping functions to convert between domain models and database entities.

### DeviceEventDao

Defines database operations using Room annotations.

Supported operations:
- Insert or replace an event.
- Observe all events using Kotlin Flow.
- Clear all stored events.
- Delete events older than a specified timestamp.
- Remove events exceeding the configured retention limit.

### DeviceEventDatabase

Defines the Room database configuration and provides access to the `DeviceEventDao`.

The database is initialized through Koin and uses the database name:

`device_event_database`

### Event Persistence Flow

```text
SimulatedDeviceDataSource
          |
          v
DeviceEventRepositoryImpl
          |
          v
EventHistoryDataSource
          |
          v
DeviceEventDao
          |
          v
Room Database
          |
          v
Kotlin Flow
          |
          v
DeviceEventViewModel
          |
          v
Jetpack Compose UI
```

Room's observable Flow allows the application to react to database changes and update the UI automatically.

## Event Generation

The simulated device generates events asynchronously using Kotlin Coroutines.

- Events are generated at random intervals between 2 and 3 seconds.
- Each event contains a unique ID, event type, severity, and timestamp.
- Event severity can be INFO, WARNING, or ERROR.
- Monitoring can be started and stopped by the user.

## Event Filtering

Users can filter displayed events by severity:

- All
- INFO
- WARNING
- ERROR

Filtering is performed in the ViewModel using the in-memory event collection.

The selected filter only affects the displayed events. It does not delete or modify records in the Room database.

Event counters remain independent of the selected severity filter.

## Event Retention and Cleanup

The application implements configurable event retention policies through `EventRetentionConfig`.

| Configuration | Value |
|---|---|
| Maximum stored events | 500 |
| Maximum event age | 24 hours |
| Cleanup interval | 5 minutes |

The `EventCleanupManager` periodically triggers cleanup operations.

Expired events are removed, and the maximum event count is maintained to prevent unlimited database growth.

## Dependency Injection

Koin is used for dependency injection.

The application module provides dependencies for:

- Room Database
- DeviceEventDao
- EventHistoryDataSource
- SimulatedDeviceDataSource
- DeviceEventRepository
- Use cases
- ViewModels

This keeps dependency creation separate from business logic and improves testability.

## Testing

The project includes unit tests and Android instrumented tests.

### Unit Tests

Unit tests cover:
- Event history operations.
- Event retention and cleanup logic.
- Repository operations.
- ViewModel state management.
- Monitoring start and stop behaviour.
- Event filtering and counters.

Testing libraries:
- JUnit
- MockK
- Kotlin Coroutines Test
- Turbine

### Room Instrumented Tests

Room database tests use an in-memory database and a file-backed database where persistence needs to be verified.

Scenarios include:
- Inserting and retrieving events.
- Clearing all stored events.
- Verifying event persistence after closing and reopening the database.

## Build and Run

Clone the repository:

```bash
git clone https://github.com/Yesha20/DeviceEventMonitor.git
```

Open the project in Android Studio and allow Gradle synchronization to complete.

Build the application:

```bash
./gradlew assembleDebug
```

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

Run Android instrumented tests with an emulator or connected device:

```bash
./gradlew connectedDebugAndroidTest
```

Install the debug application:

```bash
./gradlew installDebug
```

## Design Decisions

- **Clean Architecture:** Separates business logic, data operations, and UI responsibilities.
- **MVVM:** Keeps UI state and presentation logic outside composable functions.
- **Coroutines and Flow:** Supports asynchronous event generation and reactive data observation.
- **Room Database:** Provides structured local persistence instead of relying on in-memory storage.
- **Repository Pattern:** Separates data access from domain logic.
- **Koin:** Simplifies dependency management.
- **Event Retention:** Prevents unbounded database growth.
- **ViewModel Filtering:** Keeps severity filtering independent of database operations.

## Future Enhancements

- Integration with real hardware or Bluetooth devices.
- Exporting event logs.
- Support for multiple monitored devices.
- Advanced event search and analytics.
- Additional monitoring and reporting capabilities.

## Repository

GitHub: https://github.com/Yesha20/DeviceEventMonitor