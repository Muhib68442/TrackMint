# 02 — Architecture

## 1. Recommended technology

| Layer         | Choice                                                       | Why                                                |
| ------------- | ------------------------------------------------------------ | -------------------------------------------------- |
| Language      | **Kotlin 2.x**                                               | Official Android language, coroutines, null-safety |
| UI toolkit    | **Jetpack Compose + Material 3**                             | Modern declarative UI, theming, adaptive layouts   |
| Architecture  | **MVVM + Repository + UDF**                                  | Testable, clear state ownership                    |
| Database      | **Room 2.7+** (SQLite)                                       | Compile-time SQL checks, migrations, Flow support  |
| Async         | **Kotlin Coroutines + Flow**                                 | Non-blocking DB and UI state streams               |
| DI            | **Hilt**                                                     | Standard Android DI, works with Compose/ViewModel  |
| Navigation    | **Navigation Compose**                                       | Type-safe routes, single-activity app              |
| Preferences   | **DataStore Preferences**                                    | Replaces `localStorage` settings                   |
| Serialization | **kotlinx.serialization**                                    | Import/export JSON, type-safe                      |
| File access   | **Storage Access Framework**                                 | No storage permissions, user-chosen paths          |
| Charts        | **Vico**                                                     | Compose-native charts; fallback Canvas if needed   |
| Build         | **Gradle Kotlin DSL + version catalog**                      | Reproducible dependency versions                   |
| Testing       | JUnit, Turbine, Robolectric, Compose UI Test, Room in-memory | Covers units, DB, UI                               |

### Why not Flutter / React Native / WebView?

- The requirement is a **true installable Android application** with **SQLite**;
  native Kotlin + Room is the shortest, most reliable path.
- A WebView wrapper would carry v1's structural problems and feel non-native.
- Flutter is valid but adds a second ecosystem for a single-platform app.
- Native Compose gives Material 3 theming, dynamic color, and Android-native
  file pickers for free.

> **Capacitor specifically:** it is a viable option that would reuse v1's HTML/
> CSS/JS, but it keeps a WebView UI and needs a community SQLite plugin. The
> full comparison, trade-offs, and the conditions under which Capacitor would
> win are in [15-TECH-STACK-DECISION.md](./15-TECH-STACK-DECISION.md).

## 2. High-level architecture

```
┌──────────────────────────────────────────────────────────────┐
│                        UI (Compose)                          │
│  Screens · Components · Theme · Navigation                   │
│  observes StateFlow<UiState>, sends UiAction                 │
└───────────────────────────┬──────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────┐
│                      ViewModels                              │
│  DashboardVM · RecordsVM · RecordDetailVM · StatisticsVM     │
│  SettingsVM · ImportExportVM                                 │
│  holds UiState, calls repositories/use-cases                 │
└───────────────────────────┬──────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────┐
│                   Domain / Use cases                         │
│  GetDashboardSummary · GetStatistics · ExportData            │
│  ImportData · ImportV1Backup · CalculateBalance              │
└───────────────────────────┬──────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────┐
│                     Repositories                             │
│  RecordRepository · EntryRepository · SettingsRepository     │
│  StatisticsRepository · BackupRepository                     │
└───────────────┬───────────────────────────┬──────────────────┘
                │                           │
┌───────────────▼─────────────┐  ┌──────────▼──────────────────┐
│   Room (SQLite)             │  │  DataStore (preferences)    │
│   Records · Entries ·       │  │  currency · theme · font   │
│   Categories · app_meta     │  │  firstRun · defaults       │
└─────────────────────────────┘  └─────────────────────────────┘
```

**Rule:** UI never touches Room or DataStore directly. It only reads
`UiState` and calls `ViewModel` functions.

## 3. Layer responsibilities

### UI layer

- Composable screens and reusable components.
- Collects `StateFlow` with `collectAsStateWithLifecycle()`.
- One-off effects via `LaunchedEffect` / `Channel` (snackbars, navigation,
  file picker launches).
- No business rules; no SQL.

### ViewModel layer

- Owns `UiState` (immutable data class) and transient UI events.
- Maps repository Flows into screen-ready state (`stateIn`).
- Validates user input before calling use cases.
- Survives configuration changes; scoped to navigation destinations.

### Domain layer

- Pure Kotlin use cases for cross-cutting rules:
  - balance calculation
  - statistics aggregation and time bucketing
  - import validation/normalization/merge
  - v1 backup adaptation
- No Android dependencies where possible (unit-testable).

### Data layer

- **Room** for structured data.
- **DataStore** for settings.
- **Repositories** expose `Flow` for reads and `suspend` functions for writes.
- All multi-row writes run in a Room `@Transaction`.

## 4. Package structure

```
com.trackmint.app
├── TrackMintApplication.kt
├── MainActivity.kt
├── core/
│   ├── model/            # domain models, Money, Currency
│   ├── result/           # AppResult / error types
│   ├── time/             # Clock abstraction, formatters
│   └── util/             # calculators, validators
├── data/
│   ├── local/
│   │   ├── db/           # TrackMintDatabase, migrations
│   │   ├── entity/       # RecordEntity, EntryEntity, CategoryEntity
│   │   └── dao/          # RecordDao, EntryDao, CategoryDao, StatsDao
│   ├── preferences/      # SettingsDataStore
│   ├── repository/       # implementations
│   └── backup/           # JSON/CSV import-export, v1 adapter
├── domain/
│   ├── model/            # Record, Entry, DashboardSummary, Statistics
│   ├── repository/       # repository interfaces
│   └── usecase/          # balance, stats, import, export
├── ui/
│   ├── theme/            # Color, Type, Shape, Theme
│   ├── navigation/       # NavGraph, Routes
│   ├── components/       # AppTopBar, MoneyText, EmptyState, ...
│   ├── dashboard/
│   ├── records/
│   ├── recorddetail/
│   ├── statistics/
│   ├── settings/
│   ├── about/
│   ├── onboarding/
│   └── importexport/
└── di/                   # Hilt modules
```

## 5. Data flow example — add an entry

```
User taps "+" with amount
        │
        ▼
RecordDetailScreen → RecordDetailViewModel.addEntry(draft)
        │  validate name/amount/type
        ▼
EntryRepository.addEntry(recordId, draft)
        │  suspend, IO dispatcher
        ▼
Room @Transaction: insert entry + update record.updatedAt
        │
        ▼
Room emits updated Flow<List<Entry>>
        │
        ▼
ViewModel combines with record + settings → UiState
        │
        ▼
Compose recomposes totals and list
```

## 6. State management conventions

- One `UiState` per screen, immutable `data class`.
- `StateFlow<UiState>` exposed from ViewModel; never expose mutable state.
- Long-lived reads: `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`.
- One-off events: `Channel<UiEvent>` + `receiveAsFlow()`, or `SharedFlow`.
- UI actions are typed sealed interfaces, not lambdas passed deep into trees.
- Formatting (money/date) happens in the ViewModel or a shared formatter, not
  scattered across composables.

## 7. Threading

- Room queries and file I/O run on `Dispatchers.IO` via Room/suspend support.
- Statistics aggregation for large data sets runs off the main thread.
- Compose remains main-thread; only small formatting is synchronous.
- Import runs inside a single transaction with progress state.

## 8. Error handling

- Repository methods return `AppResult<T>` (`Success` / `Failure(AppError)`).
- Domain validation returns typed errors (empty name, invalid amount, etc.).
- UI maps errors to inline field errors or snackbars.
- Fatal DB errors are logged locally; the user sees a recoverable message.
- Import failures never partially apply (transaction rollback).

## 9. Security and privacy

- No `INTERNET` permission in the manifest (offline app).
- No analytics SDKs.
- No storage permissions; SAF grants per-file access.
- Data is stored in the app's private internal storage.
- Optional future: encrypted export (out of scope for v2.0).
- Backups contain personal financial data → export UI must explain where the
  file goes and that it is unencrypted.

## 10. Dependencies (expected)

```toml
# gradle/libs.versions.toml (illustrative)
[versions]
kotlin = "2.0.x"
composeBom = "2024.09.x"
room = "2.6.x"
hilt = "2.52"
navigation = "2.8.x"
datastore = "1.1.x"
serialization = "1.7.x"
vico = "2.0.x"
lifecycle = "2.8.x"

[libraries]
androidx-compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
androidx-room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
androidx-room-ktx = { module = "androidx.room:room-ktx", version.ref = "room" }
androidx-room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }
androidx-navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigation" }
androidx-datastore-preferences = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "serialization" }
hilt-android = { module = "com.google.dagger:hilt-android", version.ref = "hilt" }
hilt-compiler = { module = "com.google.dagger:hilt-android-compiler", version.ref = "hilt" }
vico-compose = { module = "com.patrykandpatrick.vico:compose-m3", version.ref = "vico" }
```

> Exact versions are pinned at implementation time. Versions above are
> illustrative and must be checked against the current stable releases.

## 11. Single-activity app

- `MainActivity` sets Compose content and hosts the `NavHost`.
- Edge-to-edge enabled; insets handled with `Scaffold`.
- All screens are composable destinations.
- System back is handled by the navigation library; custom back logic only for
  unsaved-entry dialogs.

## 12. Testability

- Repository interfaces in `domain/` allow fake implementations.
- Use cases are pure Kotlin → plain unit tests.
- DAOs tested with in-memory Room.
- Import/export tested with fixture JSON including the v1 backup format.
- Compose UI tests cover critical flows (add record, add entry, export).
