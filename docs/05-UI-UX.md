# 05 — UI / UX

This document describes the current V2 UI. Earlier proposals for onboarding,
adaptive navigation rail/drawer, and selectable accents were not implemented.

## 1. Design principles

1. Money first: balances and totals are visually prominent.
2. Fast entry: the Add entry sheet is reachable from record detail; the New
   record shortcut and Records FAB cover record creation.
3. Calm and modern: mint palette, modest corner radii, no shadows.
4. Accessible: content descriptions, explicit signs, scalable typography.
5. Consistent: shared cards, fields, headers, dialogs, buttons, and empty states.

## 2. Current information architecture

```text
Dashboard
├── Total remaining hero card
├── Income / expense / record count tiles
├── Quick actions: Records, Statistics, Settings
└── Recent records (See all -> Records)

Records
├── Search + sort menu
├── New record FAB
└── Record detail
    ├── Totals
    ├── Search / type / category / sort controls
    ├── Entries list
    ├── Add entry FAB -> bottom sheet
    ├── Calculator dialog
    └── Share / copy, edit, delete + Undo

Statistics
├── Preset range chips
├── Net hero + savings rate
├── Monthly flow bars
└── Expense category donut + legend

Settings
├── Appearance: theme mode, dynamic color (API 31+), font-size slider
├── Currency picker
└── Data: Categories, Backup & data, About TrackMint

Child screens
├── About
├── Categories
└── Backup & data (JSON/CSV export, restore, clear)
```

## 3. Navigation shell

- `TrackMintRoot` hosts a single `NavHost`.
- Top-level routes: `dashboard`, `records`, `statistics`, `settings`.
- A floating `FloatingNavBar` appears only while a top-level route is active.
- The bar is icon-only: selected destinations use filled icons and a mint pill;
  unselected destinations use outlined icons.
- No navigation rail, permanent drawer, or text labels are implemented.
- Child screens hide the bottom bar and provide a back arrow via `ScreenHeader`.

## 4. Top bars and titles

- `ScreenHeader` provides title, optional subtitle, back action, and optional
  trailing action.
- Dashboard shows the TrackMint logo, app name, and today's date.
- Records shows "Records" plus search/sort controls.
- Record detail shows the record name and entry count/updated subtitle.
- Statistics, Settings, About, Categories, and Backup & data use explicit titles.
- No overflow menu system is implemented; actions are inline on each screen.

## 5. Key screens

### Dashboard

- Hero card with total remaining and a styled background.
- Income, expense, and record-count tiles.
- Quick actions navigate to Records, Statistics, and Settings.
- Recent records list with name, note, remaining, and in/out amounts.
- Empty state prompts creating a record.
- There is no dashboard FAB or "Add entry" speed dial.

### Records

- Search field filters by name or note, case-insensitively.
- Sort menu: Recently updated, Name A–Z, Most left, Least left, Oldest first.
- Extended FAB labeled "New record".
- Record rows show name, note, deposits in, expenses out, and remaining.
- Delete uses a confirmation dialog and an Undo snackbar.

### Record detail

- Summary card with deposits, expenses, and remaining.
- Search field plus controls for type, category, and sort.
- Entries are rows showing sign, formatted amount, label, category, date, note.
- Extended FAB labeled "Add entry" opens a modal bottom sheet.
- Calculator icon opens a safe calculator dialog and can insert the result.
- Share/copy builds a plain-text invoice.

### Add/edit entry sheet

- Type toggle: Deposit / Expense.
- Fields: label, amount, date picker, category chips, note.
- Amount field shows an expression result preview when an operator is present.
- Save validates before closing the sheet.
- New entries default to today; dates are stored at local noon.

### Statistics

- Horizontal preset range chips.
- Net card with savings rate.
- Monthly flow bars drawn with animated Compose components.
- Category donut drawn with Compose `Canvas` plus a legend.
- Empty state suggests adding data or choosing another range.

### Settings

- Appearance: System/Light/Dark segmented control, dynamic-color switch on
  API 31+, font-size slider (85%–130%).
- Currency: dialog with radio choices; changing currency asks for confirmation.
- Data rows: Categories, Backup & data, About TrackMint.
- Tap sounds are fixed on; the old toggle is commented out in code.
- There is no "Get started" or accent-color row.

### Categories

- List grouped by persisted order.
- Add/edit sheet: name, type, and 1-based position.
- Up/down controls persist the new order.
- Delete confirmation explains that entries become uncategorized.

### Backup & data

- Overview card with record/entry counts, currency, and an unencrypted warning.
- Export rows: Backup file (JSON), Spreadsheet (CSV).
- Restore row opens a file picker and then a Merge/Replace dialog.
- Danger zone: Delete all data confirmation; settings are kept.

### About

- App logo, name, version, and offline-first description.
- "What's new in v2" list.
- Source-code link and Share TrackMint row.
- Poppins/Open Font License note.

## 6. Shared components

Available under `ui/components/`:

- `ScreenHeader`, `SectionHeader`, `TrackMintCard`, `TrackMintTextField`
- `PrimaryButton`, `SecondaryButton`, `SearchField`, `StatTile`
- `EmptyState`, `ConfirmDialog`, `CalculatorDialog`

Additional screen-local components include record/entry rows, category rows,
settings rows, statistic cards, and chart drawing helpers.

## 7. Design tokens

- **Shape scale:** 6 / 8 / 10 / 12 / 16 dp; deliberately modest radii.
- **Elevation:** shadows and tonal elevation are set to zero; separation uses
  surface containers and borders.
- **Spacing:** 4 / 8 / 12 / 14 / 16 / 20 / 24 / 28 / 32 dp are common.
- **Typography:** Poppins across all Material 3 typography roles.
- **Motion:** screen fades/scales around 160–220 ms; bars animate when data changes.
- **Colors:** Material 3 roles plus semantic success/danger/warning/info colors.

## 8. Interaction patterns

- Record creation: FAB -> sheet -> save -> record appears in list.
- Entry creation: Add entry FAB -> sheet -> save -> totals/list update.
- Delete: confirmation -> delete -> Undo snackbar (records and entries only).
- Category reorder: up/down buttons -> persisted contiguous order.
- Export/import: SAF picker -> result message or restore dialog.
- Tap sounds: a soft click is played on tappable rows/buttons/navigation.

## 9. States

- Empty states exist for dashboard, records, record detail entries, search
  results, and statistics.
- Busy state for import/export is shown in Backup & data.
- Errors are shown in dialogs or snackbars.
- There are no skeleton-loading states; local Room Flows update directly.

## 10. Accessibility

- Icon buttons use content descriptions.
- Deposit/expense are encoded with sign and text as well as color.
- Typography uses the in-app slider as the app font scale; the slider sets the
  Compose `Density` font scale rather than multiplying the system scale.
- Layouts use Material 3 semantics and support RTL via the manifest flag.
- Manual TalkBack, 200% system font, and contrast checks remain part of QC.

## 11. Responsive behavior

- The current layout is phone-first and uses one column.
- No adaptive rail, drawer, or list-detail pane is implemented.
- Landscape and tablet usability should be checked manually, but dedicated
  adaptive layouts are deferred.
