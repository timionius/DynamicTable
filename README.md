# DynamicTable

An Android tablet application demonstrating clean architecture, feature-driven development, and modern Android development practices with Jetpack Compose.

## Overview

DynamicTable is a tablet-only app that allows users to configure and interact with a dynamically generated table of random text values. Users can specify table dimensions (rows × columns), view the generated table in a scrollable grid, highlight cells with single clicks, and edit cell values via double-click.

## Architecture

### Module Structure

The project follows a clean architecture pattern with three Gradle modules:

```
ui (Android application module)
├── Screens (ConfigScreen, TableScreen)
├── ViewModels (ConfigScreenViewModel, TableScreenViewModel)
├── MainActivity (composition root)
└── AndroidManifest.xml

domain (pure Kotlin)
├── Models (CellId, CellState)
├── Use Cases (GenerateRandomTextsUseCase)
└── Repository Interface (TableRepository)

data (pure Kotlin)
└── Repository Implementation (RandomTableRepository, RandomTextGenerator)
```

### Dependency Direction

- **ui → domain**: UI layer depends on domain for use cases and models
- **ui → data**: UI layer depends on data for repository implementations (wired in MainActivity)
- **domain → nothing**: Domain layer has no dependencies (pure business logic)
- **data → domain**: Data layer implements domain's repository interface

**Note on composition root**: There is deliberately no separate `app` module or DI framework (Hilt/Dagger). The `ui` module itself serves as the application module and hosts the composition root in `MainActivity`, where dependencies are manually wired. This keeps the project simple and explicit for demonstration purposes.

## Development Approach

This project was built using **Feature-Driven Development (FDD)**, where each commit represents a single, independently reviewable increment that leaves the app in a working, buildable state. Stubs and placeholders were used explicitly when features weren't yet implemented (e.g., the dummy table screen before real table rendering existed).

### Commit Sequence

The project evolved through the following high-level phases:

1. **Project skeleton** (`dd9d824`): Initial Android project setup with `ui` module and Compose
2. **Config screen UI** (`ef6874a`): Numeric input fields for rows/columns with "Build table" button
3. **Navigation setup** (`2fc995d`): Compose Navigation with config and table routes
4. **Input validation** (`00e0baf`): ConfigScreenViewModel with SavedStateHandle and validation logic
5. **Base table cell** (`7549ad9`): Reusable TableCell composable with sample display
6. **Single-click interaction** (`f619a40`): CellId-based state management with highlight toggle
7. **Cell rendering refactor** (`6764754`): Iterate cellStates map instead of hardcoded IDs
8. **Color scheme fix** (`bc46dd3`): Black base with dark green highlight
9. **Double-click editing** (`6dcc177`): Edit dialog with cell value modification
10. **Random text generation** (`7d2f8af`): Random string generator in ViewModel
11. **Domain extraction** (`b6c5588`): Move random text logic to domain use case
12. **Full table generator** (`61d1092`): Generate complete table with row-major grid layout
13. **Repository pattern** (`8e19157`): Move generation to data layer with TableRepository
14. **Test fixtures** (`282af4f`): Enable FakeTableRepository sharing between modules
15. **Loading state fix** (`fd45ced`): Correct async initialization handling
16. **Tablet-only gate** (`af98c79`): Runtime smallest-width check in MainActivity

Each commit can be reviewed independently to understand the incremental evolution of the codebase.

## Key Design Decisions

### SavedStateHandle in ConfigScreenViewModel

The config screen uses `SavedStateHandle` to persist the rows and columns input values. **This is technically more than the feature strictly requires** — a simpler in-memory ViewModel property would survive configuration changes (screen rotation) on its own, since ViewModels are retained across configuration changes by default.

SavedStateHandle was deliberately kept to **exercise and demonstrate process-death state restoration**, not because the config screen needs it to function correctly. This is a conscious learning/demonstration choice to show proper Android state management patterns, not an oversight.

### Tablet-Only Enforcement

The app enforces tablet-only usage through a **runtime check in MainActivity** that computes the device's smallest screen width in dp. If the width is under 600dp, users see a "This app requires a tablet" message instead of the app UI.

**Importantly, there is no `<supports-screens>` restriction in AndroidManifest.xml.** This is a deliberate choice:

- A manifest-level `requiresSmallestWidthDp` restriction would block installation on phones entirely
- This would prevent testing the app on physical phone devices during development/review
- The runtime check achieves the same product requirement (phone users see a clear message) without the install-time restriction

The manifest-level restriction was **considered and deliberately omitted**, not forgotten.

### CellId as Stable Identity

Cells are identified by `CellId(row: Int, column: Int)` rather than by index or value. This design choice ensures:

- Stable identity independent of cell content (values can change via editing)
- Efficient targeted updates (clicking one cell doesn't require recomposing others)
- Scalability to large tables (1000 rows × 6 columns = 6000 cells)

The ViewModel maintains state as `Map<CellId, CellState>`, allowing O(1) lookups and targeted updates without full-list transformations.

### Async Table Generation

Table generation runs on `Dispatchers.Default` (via the repository) to avoid blocking the main thread when building large tables (e.g., 1000×6 = 6000 cells). The UI shows a loading indicator while generation is in progress.

## Testing

The project includes comprehensive unit tests:

- **domain**: Use case tests with `FakeTableRepository` (shared via testFixtures)
- **data**: Repository and random text generator tests
- **ui**: ViewModel tests with fake dependencies and coroutine test dispatchers

Run tests with:
```bash
./gradlew test
```

## Building and Running

### Requirements

- Android Studio Hedgehog or later
- JDK 17
- Android SDK with API 35

### Build

```bash
./gradlew assembleDebug
```

### Run

The app is designed for tablets (smallest width ≥ 600dp). To test on an emulator:

1. Create a tablet AVD (e.g., Pixel Tablet, 10" tablet)
2. Run the app from Android Studio or via:
```bash
./gradlew installDebug
```

On phone-sized devices, the app will display a "This app requires a tablet" message.

## Technology Stack

- **Kotlin**: 1.9.20
- **Jetpack Compose**: Material3 with Compose BOM 2024.02.00
- **Compose Navigation**: Type-safe navigation with arguments
- **Coroutines**: Async table generation with structured concurrency
- **ViewModel**: State management with SavedStateHandle
- **StateFlow**: Reactive UI state updates
- **JUnit 4**: Unit testing framework
- **Coroutines Test**: Testing coroutines with StandardTestDispatcher

## License

This is a demonstration project for educational purposes.
