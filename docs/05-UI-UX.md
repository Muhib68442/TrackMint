# 05 — UI / UX

> Visual decisions below are **proposals**. Final palette, typography, and
> navigation choices are listed in [14-OPEN-DECISIONS.md](./14-OPEN-DECISIONS.md)
> and should be confirmed before implementation.

## 1. Design principles

1. **Money first.** Balance and totals are the most prominent information.
2. **Two-tap entry.** Adding an entry should be reachable in ≤ 2 taps.
3. **Calm, trustworthy.** Generous spacing, clear hierarchy, no clutter.
4. **Offline confidence.** Saving is instant and local; show confirmation.
5. **Accessible by default.** Contrast, touch targets, TalkBack, font scaling.
6. **Consistent shell.** One top bar + one navigation model across screens.

## 2. Information architecture

```
Dashboard
├── Balance summary
├── Recent records
└── Quick actions (Add record · Add entry · Statistics)

Records (list)
└── Record detail
    ├── Entries list
    ├── Totals (deposit · expense · remaining)
    ├── Add entry (bottom sheet)
    ├── Edit record (dialog/sheet)
    ├── Calculator (bottom sheet)
    └── Share / Delete

Statistics
├── Range selector
├── Summary cards
├── Monthly flow chart
├── Category breakdown
└── Top records / expenses

Settings
├── Currency
├── Appearance (theme, accent, dynamic color, font size)
├── Data (export, import, clear)
├── About
└── Get started / tutorial

About
```

## 3. Navigation shell

Adaptive navigation using Material 3 window size classes:

| Width | Navigation |
|-------|------------|
| Compact (< 600dp) | Bottom navigation bar (Dashboard, Records, Statistics, Settings) |
| Medium (600–839dp) | Navigation rail (same destinations) |
| Expanded (≥ 840dp) | Permanent navigation drawer |

- Single activity, Compose `NavHost`.
- Top app bar (`TopAppBar` / `LargeTopAppBar`) per destination.
- FAB for the primary action on Dashboard/Records/Record detail.
- See [09-NAVIGATION.md](./09-NAVIGATION.md).

## 4. Menu and title design

### Top app bar
- **Left:** navigation icon — back arrow on child screens, menu icon on
  top-level screens in expanded layout.
- **Center/start:** title.
  - Dashboard → app name + tagline (small).
  - Records → "Records".
  - Record detail → record name (ellipsized, tap-to-rename via overflow).
  - Statistics → "Statistics".
  - Settings → "Settings".
  - About → "About".
- **Right:** contextual actions (search, filter, overflow ⋮).
- **Overflow menu** items:
  - Dashboard: Add record, Import, Export, About, Settings.
  - Record detail: Rename, Duplicate, Share, Export record, Delete.
  - Statistics: Change range, Export CSV.
  - Settings: Help, About, Version.
- Use Material 3 `TopAppBar` with scroll behavior (pinned for forms, enter-always
  for lists).

### Title rules
- Never use raw storage keys (v1 used names as keys).
- Truncate with ellipsis, keep full name in the edit dialog.
- Show a subtle subtitle for record detail: entry count + last updated.

## 5. Screen layouts (wireframe descriptions)

### 5.1 Onboarding
```
┌──────────────────────────────┐
│           [logo]             │
│        TrackMint             │
│   Your Expense, Your Control │
│                              │
│   • Track deposits & expenses│
│   • See where money goes     │
│   • Works fully offline      │
│                              │
│   [ Get started ]            │
│   Skip                       │
└──────────────────────────────┘
```
Then: currency picker → theme picker → done. Progress dots, swipeable pager.

### 5.2 Dashboard
```
┌──────────────────────────────┐
│ TrackMint            ⋮       │
├──────────────────────────────┤
│ ┌──────────────────────────┐ │
│ │  Remaining balance       │ │
│ │  ৳ 12,450.00             │ │
│ │  + Deposits   − Expenses │ │
│ │  ৳20,000      ৳7,550     │ │
│ └──────────────────────────┘ │
│ [3 Records]   [42 Entries]   │
│                              │
│ Recent records        See all│
│ ┌──────────────────────────┐ │
│ │ Tour            ৳ 1,200  │ │
│ │ 12 entries · 2d ago      │ │
│ └──────────────────────────┘ │
│ ┌──────────────────────────┐ │
│ │ Car Refuel      −৳ 46.35 │ │
│ └──────────────────────────┘ │
│                              │
│                       (+)    │
├──────────────────────────────┤
│ Dash  Records  Stats  Settings│
└──────────────────────────────┘
```
- Hero card uses accent container.
- Quick action FAB opens "Add record / Add entry" speed dial or sheet.
- Pull-to-refresh not needed (local Flow); use a subtle sync-free state.

### 5.3 Records list
```
┌──────────────────────────────┐
│ Records            🔍  ⋮     │
├──────────────────────────────┤
│ [Search records…]            │
│ Sort: Updated ▾              │
│ ┌──────────────────────────┐ │
│ │ Tour                     │ │
│ │ +৳2,000  −৳1,500  =৳500  │ │
│ └──────────────────────────┘ │
│ ┌──────────────────────────┐ │
│ │ Weekend Party            │ │
│ │ +৳500    −৳500    =৳0    │ │
│ └──────────────────────────┘ │
│                       (+)    │
└──────────────────────────────┘
```
- Swipe actions: share, delete (optional).
- Empty state: illustration + "Create your first record".

### 5.4 Record detail
```
┌──────────────────────────────┐
│ ←  Tour                  ⋮   │
│    12 entries · updated 2d ago│
├──────────────────────────────┤
│ [calc] [share] [filter]      │
│ ┌──────────────────────────┐ │
│ │ Deposit   ৳2,000         │ │
│ │ Expense   ৳1,500         │ │
│ │ Remaining ৳500           │ │
│ └──────────────────────────┘ │
│ Entries                      │
│ ┌──────────────────────────┐ │
│ │ Muhib            + ৳200  │ │
│ │ Bus Fare         − ৳80   │ │
│ │ Snacks           − ৳20   │ │
│ └──────────────────────────┘ │
│ [ + Add entry ]              │
└──────────────────────────────┘
```
- Entries are rows, not form fields; tap opens edit sheet.
- Long-press or overflow for delete/duplicate.
- Add entry via modal bottom sheet with type toggle, name, amount, date,
  category, calculator shortcut.

### 5.5 Add/Edit entry (bottom sheet)
```
┌──────────────────────────────┐
│ Add entry                ✕   │
│ [ Deposit ] [ Expense ]      │
│ Label  [______________]      │
│ Amount [ 0.00 ]  [calc]      │
│ Date   [ Today ▾ ]           │
│ Category [ Optional ▾ ]      │
│ Note   [______________]      │
│         [ Save ]             │
└──────────────────────────────┘
```
- Type toggle is a segmented button; color + icon + text.
- Amount uses `KeyboardType.Decimal`; validates per currency decimals.
- Sheet expands for keyboard; Save disabled until valid.

### 5.6 Statistics
```
┌──────────────────────────────┐
│ Statistics           ⋮       │
├──────────────────────────────┤
│ [This month ▾] [Custom]      │
│ ┌────────┐┌────────┐         │
│ │Income  ││Expense │         │
│ └────────┘└────────┘         │
│ Monthly flow                 │
│  ▁▃▅▂▆▄ (bar chart)          │
│ By category                  │
│  ◔ donut + legend            │
│ Top records                  │
│  1. Tour        ৳1,500       │
└──────────────────────────────┘
```
Details in [06-STATISTICS.md](./06-STATISTICS.md).

### 5.7 Settings
Grouped list:
- **Money:** Currency.
- **Appearance:** Theme (System/Light/Dark), Accent color, Dynamic color,
  Font size.
- **Data:** Export data, Import data, Clear all data.
- **Other:** Get started, About, Version.
- Danger items in error color.

### 5.8 About
Logo + name + tagline, version/build, What's new list, links (site, portfolio,
feedback), share, copyright.

## 6. Component library

| Component | Use |
|-----------|-----|
| `AppTopBar` | Consistent title/menu/actions |
| `MoneyText` | Signed, formatted currency, color by type |
| `SummaryCard` | Balance / deposit / expense |
| `RecordCard` | Record row with totals |
| `EntryRow` | Entry label, sign, amount, date |
| `EmptyState` | Icon + message + action |
| `ErrorState` | Message + retry |
| `LoadingState` | Skeleton or spinner |
| `ConfirmDialog` | Destructive actions |
| `AmountKeypad` / `CalculatorSheet` | Amount entry |
| `RangeSelector` | Statistics date filter |
| `SnackbarHost` | Save/undo/error feedback |
| `SectionHeader` | Group labels |

## 7. Design tokens (proposal)

- **Shape:** cards 16dp, sheets 24dp top, buttons 12dp, pills 50%.
- **Spacing:** 4 / 8 / 12 / 16 / 24 / 32 dp.
- **Elevation:** low (cards), medium (FAB), high (sheets/dialogs).
- **Type scale:** Material 3 default (Display/Headline/Title/Body/Label).
- **Iconography:** Material Symbols; consistent 24dp.
- **Color:** Material 3 roles; see [07-THEMES.md](./07-THEMES.md).

## 8. Interaction patterns

- Add record: FAB → dialog with name (+ optional note) → create → open detail.
- Save entry: instant, sheet closes, snackbar "Entry added" + Undo.
- Delete: confirm dialog with destructive button; snackbar Undo.
- Rename: inline via dialog; validate and save.
- Copy/share: share sheet; success snackbar.
- Calculator: opens sheet, result inserts into amount field.
- Errors: inline for fields, snackbar for operations.

## 9. Empty / loading / error states

| Screen | Empty | Loading | Error |
|--------|-------|---------|-------|
| Dashboard | "No records yet" + Create | Card skeletons | Retry |
| Records | Illustration + Create | Row skeletons | Retry |
| Record detail | "No entries" + Add | Row skeletons | Retry |
| Statistics | "No data in range" | Chart skeleton | Retry |
| Import | — | Progress + cancel | Detailed error |

## 10. Accessibility

- Minimum touch target 48×48dp.
- Content descriptions for icons; decorative images marked null.
- Never rely on color alone for +/−; include sign and label.
- Support font scaling up to 200%; test layouts.
- Contrast ≥ 4.5:1 for body text.
- TalkBack order follows visual order.
- RTL-safe layouts (start/end instead of left/right).
- Haptic feedback on destructive confirm (optional).

## 11. Responsive and adaptive

- Compact: single column, bottom nav, full-width cards.
- Medium: two-column dashboard (summary + recent), navigation rail.
- Expanded: list-detail layout (records list + detail pane), drawer.
- Landscape: scrollable forms, side-by-side summary cards.
- Use `WindowSizeClass` and `BoxWithConstraints`.

## 12. Motion

- Screen transitions: shared-axis X for forward/back.
- List item add: fade + slide up.
- Totals: animate numeric changes.
- Sheets: standard Material motion.
- Keep durations 150–300ms; respect "remove animations" accessibility setting.

## 13. Microcopy guidelines

- Short, action-oriented, no jargon.
- Empty states suggest the next action.
- Errors say what happened and how to fix it.
- Destructive confirmations name the item and consequence.
- Amounts always show currency symbol and 2 decimals (except JPY).
