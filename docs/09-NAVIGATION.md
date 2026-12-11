# 09 — Navigation

## 1. Model

- **Single-activity** app: `MainActivity` hosts a Compose `NavHost`.
- Navigation Compose with **type-safe routes** (Kotlin serialization).
- Adaptive navigation shell (bottom bar / rail / drawer) around top-level
  destinations.

## 2. Top-level destinations

| Destination | Route | Icon (Material Symbols) |
|-------------|-------|--------------------------|
| Dashboard | `Dashboard` | `dashboard` |
| Records | `Records` | `receipt_long` |
| Statistics | `Statistics` | `bar_chart` |
| Settings | `Settings` | `settings` |

About, Import/Export, Onboarding, and Record Detail are child destinations
(reached from top-level screens).

## 3. Nav graph

```
Root
├── onboarding (shown when first_run_completed == false)
├── main (navigation shell)
│   ├── dashboard
│   ├── records
│   │   └── recordDetail/{recordId}
│   ├── statistics
│   └── settings
│       ├── about
│       └── importExport
└── (global) dialogs handled in-place, not as routes
```

### Routes (type-safe)
```kotlin
@Serializable data object OnboardingRoute
@Serializable data object DashboardRoute
@Serializable data object RecordsRoute
@Serializable data class RecordDetailRoute(val recordId: Long)
@Serializable data object StatisticsRoute
@Serializable data object SettingsRoute
@Serializable data object AboutRoute
@Serializable data object ImportExportRoute
```

## 4. Screen → actions

| Screen | Primary action | Secondary |
|--------|----------------|-----------|
| Dashboard | FAB → Add record / Add entry | Open recent record, See all |
| Records | FAB → Add record | Search, sort, filter |
| Record detail | FAB / button → Add entry | Calculator, share, edit, delete |
| Statistics | Range selector | Export range (P2) |
| Settings | — | Export, import, clear, about |
| About | Share app | Links |

## 5. Back handling

- System back navigates up the nav stack.
- From a top-level destination, back exits the app.
- If an entry sheet has unsaved input, back closes the sheet first (no data
  loss warning needed for short drafts; show confirm only if text entered).
- Import progress: back is blocked with a confirmation ("Cancel import?").
- Onboarding: back moves to the previous page; at the first page it exits.

## 6. First-run flow

```
App launch
   │
   ├─ first_run_completed == false → Onboarding (welcome → how it works → setup)
   │        └─ finish → main/dashboard
   └─ true → main/dashboard
```

- Onboarding can be skipped; skipping marks it completed.
- Runnable again from Settings → Get started.
- After a v1 import, onboarding is considered completed.

## 7. Adaptive navigation

Use Material 3 window size classes:

```kotlin
when (windowSizeClass.widthSizeClass) {
    Compact -> BottomNavigation(items)
    Medium -> NavigationRail(items)
    Expanded -> PermanentNavigationDrawer(items)
}
```

- Top-level destinations keep the same IDs in all modes.
- Bottom bar labels always visible (4 items).
- Selected destination highlighted with Material 3 indicators.
- Motion: shared-axis transitions between top-level tabs.

## 8. State preservation

- Each top-level destination keeps its scroll position and filter state.
- Use `rememberSaveable` for transient UI, ViewModel for durable state.
- Navigating back from detail reloads via Flow; no manual refresh.
- Process death: ViewModels restore from SavedStateHandle where needed.

## 9. Deep links (optional, P2)

- Not required for v2.0 (offline single-user).
- Future: `trackmint://record/{id}` for shortcuts/widgets.
- If added, validate the ID exists; otherwise show a "Record not found" state.

## 10. Dialogs and sheets (not routes)

- Add/edit record: `AlertDialog` or modal bottom sheet.
- Add/edit entry: modal bottom sheet.
- Calculator: modal bottom sheet.
- Confirm delete/clear: `AlertDialog`.
- Import summary: dialog.
- Use `ModalBottomSheet` with `rememberModalBottomSheetState`.

## 11. Title mapping

| Route | App bar title | Back? |
|-------|---------------|-------|
| Dashboard | TrackMint (+ tagline) | No |
| Records | Records | No |
| Record detail | Record name + subtitle | Yes |
| Statistics | Statistics | No |
| Settings | Settings | No |
| About | About | Yes |
| Import/Export | Import / Export | Yes |
| Onboarding | (no app bar) | contextual |

## 12. Transitions

- Forward (list → detail): shared-axis X or fade-through.
- Back: reverse.
- Tabs: fade-through.
- Keep durations 200–300ms and respect reduced-motion settings.

## 13. Testing navigation

- Compose UI tests assert destination after each action.
- Back-stack tests for record detail → back → records.
- First-run test with `first_run_completed = false`.
- Process-death test for detail route with a valid/invalid ID.
