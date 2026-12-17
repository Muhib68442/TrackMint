# 02 — Architecture

This document describes the implemented V2 architecture, not the original
proposal. Exact dependency versions are in `gradle/libs.versions.toml`.

## 1. Current technology

| Layer | Current choice | Notes |
|-------|----------------|-------|
| Language | Kotlin 2.0.21 | JVM target 17 |
| UI toolkit | Jetpack Compose + Material 3 | Compose BOM 2024.12.01 |
| Architecture | MVVM + Repository | Shared pure rules live in `core/` |
| Database | Room 2.6.1 (SQLite) | Schema version 2; KSP schema export |
| Async | Coroutines 1.9.0 + Flow | ViewModels expose `StateFlow` |
| DI | Hilt 2.52 | KSP, single `:app` module |
| Navigation | Navigation Compose 2.8.5 | String routes, single activity |
| Preferences | DataStore Preferences 1.1.1 | Settings only |
| Serialization | kotlinx.serialization 1.7.3 | JSON backup documents |
| File access | Storage Access Framework | No storage permission |
| Charts | Custom Compose `Canvas` | No Vico/MPAndroidChart dependency |
| Testing | JUnit 4.13.2 | 91 unit tests; no instrumented sources |
| Build | AGP 8.7.3 / Gradle 8.9 | Gradle Kotlin DSL + version catalog |

## 2. High-level structure

```text
UI (Compose screens)
  observes StateFlow, sends events, uses rememberClickSound()
        |
ViewModels (ui/* package + ui/screens)
  DashboardViewModel, RecordsViewModel, RecordDetailViewModel,
  StatisticsViewModel, SettingsViewModel, ImportExportViewModel,
  CategoriesViewModel, UndoViewModel
        |
Repositories (data/repository, interfaces in domain/repository)
  RecordRepository, EntryRepository, CategoryRepository,
  StatisticsRepository, SettingsRepository, BackupManager
        |
Data and pure helpers
  Room DAOs + entities, DataStore, SAF file IO,
  core/backup, core/filter, core/money, core/calc, core/share, core/time
```

There is no separate `domain/usecase` package. Cross-cutting business rules are
plain Kotlin helpers under `core/` or repository transaction code.

## 3. Actual package tree

```text
com.muhib68442.trackmint
├── TrackMintApp.kt                 # Hilt app + dynamic shortcut
├── MainActivity.kt                 # edge-to-edge host, theme, shortcut intent
├── core/
│   ├── backup/                     # BackupFile models, codec, validator, CSV
│   ├── calc/                       # ExpressionCalculator
│   ├── category/                   # CategoryRules
│   ├── entry/                      # EntryRules
│   ├── filter/                     # RecordFilter, EntryFilter
│   ├── money/                      # Currency, Money
│   ├── share/                      # InvoiceFormatter
│   ├── sound/                      # click-sound composition local
│   └── time/                       # Dates, StatsRanges
├── data/
│   ├── backup/                     # SAF IO, BackupManager
│   ├── local/                      # database, entities, DAOs, projections
│   ├── mapper/                     # entity ↔ domain mapping
│   ├── repository/                 # repository implementations
│   └── undo/                       # in-memory UndoManager
├── di/                             # Hilt modules
├── domain/
│   ├── model/                      # AppSettings, Category, Entry, Stats, Undoable
│   └── repository/                 # repository interfaces
└── ui/
    ├── categories/                 # CategoriesViewModel
    ├── components/                 # shared composables
    ├── dashboard/                  # DashboardViewModel
    ├── importexport/               # ImportExportViewModel
    ├── navigation/                 # Destinations, TrackMintRoot
    ├── recorddetail/               # RecordDetailViewModel
    ├── records/                    # RecordsViewModel
    ├── screens/                    # all full screens
    ├── settings/                   # SettingsViewModel
    ├── statistics/                 # StatisticsViewModel
    ├── theme/                      # Color, Type, Shapes, Theme
    └── undo/                       # UndoViewModel
```

## 4. Data flow example — add an entry

```text
User taps "Add entry" in RecordDetailScreen
        |
RecordDetailViewModel validates label, amount, date, category
        |
EntryRepositoryImpl.add(...) in a Room transaction
        |
Room inserts entry, assigns next sortOrder, touches record.updatedAt
        |
Room Flow emits updated entries and totals
        |
ViewModel maps to UiState; Compose recomposes list and totals
```

## 5. State and threading

- ViewModels expose immutable `StateFlow<UiState>` with `stateIn`.
- One-off messages use `Channel`/`SharedFlow` where needed.
- Room and SAF writes use `suspend`/`Dispatchers.IO` through repository code.
- Formatting is centralized in `Money`, `Dates`, and `InvoiceFormatter`.
- Undo is stored in memory by `UndoManager`; it does not survive process death.

## 6. Error handling

- Validation helpers return user-facing error strings or null.
- Repository failures are converted to messages by ViewModels.
- Import validation returns a sanitized backup plus warnings or throws
  `BackupException`; database writes use `withTransaction`.
- The UI shows errors in dialogs or snackbars rather than crashing.

## 7. Security and privacy

- No `INTERNET` permission in the manifest.
- No analytics SDKs.
- No storage permission; SAF grants per-file access.
- Room data is in app-private internal storage.
- `android:allowBackup="false"` and `dataExtractionRules` disable automatic
  cloud backup and device transfer.
- Backups are unencrypted; the UI warns users that files contain financial data.

## 8. Testing reality

- Existing tests are JUnit unit tests under `app/src/test/java/.../core/**`:
  backup codec/names/validator/CSV, calculator, category rules, entry rules,
  filters, money, invoice formatting, dates, and stats ranges.
- There are 91 `@Test` methods and they pass.
- There are no Turbine, Robolectric, Compose UI, Room in-memory, or fixture-file
  tests in the repository.
- Room schema JSON for versions 1 and 2 is committed under `app/schemas/`.
- Manual device verification is required for UI, SAF, themes, and release behavior.
