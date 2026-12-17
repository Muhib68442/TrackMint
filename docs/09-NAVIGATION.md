# 09 — Navigation

This document describes the navigation actually implemented in V2. Earlier
proposals for type-safe routes, onboarding, and an adaptive rail/drawer were not
implemented.

## 1. Current model

- **Single activity:** `MainActivity` hosts a Compose `NavHost` through
  `TrackMintRoot`.
- **Library:** Navigation Compose 2.8.5.
- **Routes:** plain strings defined by `TopLevelDestination` and `Routes`; there
  are no `@Serializable` route classes.
- **Start destination:** `dashboard`.
- **Shell:** one `Scaffold` with a shared snackbar host and a floating bottom
  bar shown only on top-level routes.
- **No onboarding, no deep links, no navigation rail, no drawer, and no
  tablet list-detail pane.**

## 2. Route table

| Destination | Route | Icon | Kind |
|-------------|-------|------|------|
| Dashboard | `dashboard` | `SpaceDashboard` | Top-level, start |
| Records | `records` | `ReceiptLong` | Top-level |
| Statistics | `statistics` | `Insights` | Top-level |
| Settings | `settings` | `Settings` | Top-level |
| Record detail | `record/{recordId}` | — | Child, `NavType.LongType` |
| Categories | `categories` | — | Child of Settings |
| Backup & data | `import-export` | — | Child of Settings |
| About | `about` | — | Child of Settings |

There is no `onboarding` route and no first-run flag.

## 3. Actual nav graph

```text
TrackMintRoot (Scaffold + NavHost, start = dashboard)
├── dashboard
│   ├── -> record/{recordId}      (recent record tap)
│   ├── -> records                (quick action / See all)
│   ├── -> statistics             (quick action)
│   └── -> settings               (quick action)
├── records
│   └── -> record/{recordId}
├── statistics
├── settings
│   ├── -> categories
│   ├── -> import-export
│   └── -> about
└── shared SnackbarHost            (Undo for records and entries)
```

Child screens call `navController.popBackStack()` through `ScreenHeader`.
The floating bottom bar is hidden on child routes.

## 4. Route definitions

```kotlin
sealed class TopLevelDestination(val route: String, val label: String, ...) {
    data object Dashboard  : TopLevelDestination("dashboard", ...)
    data object Records    : TopLevelDestination("records", ...)
    data object Statistics : TopLevelDestination("statistics", ...)
    data object Settings   : TopLevelDestination("settings", ...)
}

object Routes {
    const val RECORD_DETAIL = "record/{recordId}"
    const val ABOUT = "about"
    const val IMPORT_EXPORT = "import-export"
    const val CATEGORIES = "categories"

    fun recordDetail(recordId: Long): String = "record/$recordId"
}
```

## 5. Screen → actions

| Screen | Primary action | Secondary actions |
|--------|----------------|-------------------|
| Dashboard | Quick actions: Records, Statistics, Settings | Open recent record, See all records |
| Records | Extended FAB → New record sheet | Search, sort menu, open detail |
| Record detail | Extended FAB → Add entry sheet | Calculator, share/copy, edit, delete |
| Statistics | Preset range chips | No export action on this screen |
| Settings | Rows → Categories, Backup & data, About | Theme, dynamic color, font, currency |
| Backup & data | JSON/CSV export, restore | Delete all data |
| Categories | Add category sheet | Edit, move up/down, delete |
| About | Share TrackMint | Source-code link |

There is no dashboard FAB and no add-entry speed dial.

## 6. Top-level navigation behavior

`navigateToTopLevel` uses:

```kotlin
navController.navigate(destination.route) {
    popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
    }
    launchSingleTop = true
    restoreState = true
}
```

This avoids duplicate top-level entries and preserves saved state. System back
pops the stack; from a top-level destination it exits the app.

## 7. Back handling and sheets

- Child screens use the back arrow in `ScreenHeader`, which calls
  `popBackStack()`.
- Modal sheets and dialogs use Compose's standard dismissal/back behavior.
- No custom "unsaved draft" confirmation is implemented.
- Import progress has no blocking back confirmation; cancellation is not
  represented as a route.
- Undo is global: `TrackMintRoot` observes `UndoViewModel.pending` and shows a
  snackbar with an **Undo** action. When the snackbar expires, the pending undo
  is cleared.

## 8. State preservation

- Top-level switches use `saveState` / `restoreState`.
- Screen-local values such as search queries, sort selections, and filters use
  `rememberSaveable`.
- Records, entries, totals, and statistics are exposed as Room-backed Flows,
  so returning to a screen does not require a manual refresh.
- The detail route argument is a `Long` from `NavType.LongType`; the detail
  ViewModel reads it from `SavedStateHandle` (defaulting to `0L`). There is no
  deep-link/URI argument parsing.

## 9. Dialogs and sheets (not routes)

- Add/edit record: modal bottom sheet.
- Add/edit entry: modal bottom sheet.
- Calculator: modal dialog.
- Category add/edit: modal bottom sheet.
- Currency picker: dialog with confirmation when changed.
- Delete/clear confirmations: `AlertDialog`.
- Restore summary: dialog with **Merge** and **Replace** actions.

## 10. Title and back mapping

| Route | App bar title | Back? |
|-------|---------------|-------|
| `dashboard` | Logo + `TrackMint` + today's date | No |
| `records` | Records | No |
| `record/{recordId}` | Record name + subtitle | Yes |
| `statistics` | Statistics | No |
| `settings` | Settings | No |
| `categories` | Categories | Yes |
| `import-export` | Backup & data | Yes |
| `about` | About | Yes |

## 11. Transitions

`NavHost` uses:

- Enter: `fadeIn` + `scaleIn` over 220 ms, starting at 0.98 scale.
- Exit: `fadeOut` + `scaleOut` over 160 ms, ending at 1.02 scale.
- Pop enter/exit use the reverse scale direction.

There is no explicit reduced-motion branch in the current code.

## 12. Quick-add shortcut

- Registered dynamically in `TrackMintApp` on Android 7.1 (API 25)+ via
  `ShortcutManager`.
- Shortcut ID: `new_record`; labels from `R.string.shortcut_new_record_*`.
- Intent action: `com.muhib68442.trackmint.action.NEW_RECORD`.
- `MainActivity` observes the action (including `addOnNewIntentListener`) and
  sets `startNewRecord = true`.
- `TrackMintRoot` navigates to `records`; `RecordsScreen` opens the new-record
  sheet and then calls `onNewRecordHandled`.
- No static shortcut XML resource is used.

## 13. Testing navigation

There are no Compose UI or navigation tests in the repository. Navigation,
back behavior, state preservation, and the launcher shortcut are part of the
manual QA checklist in [12-TESTING.md](./12-TESTING.md#5-manual-qa-checklist).
