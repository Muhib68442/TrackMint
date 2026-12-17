# 04 — Features and Requirements

Statuses describe V2 as implemented on branch `V2`, not the original proposal.

## 1. Feature matrix

Legend: **Implemented** · **Partial** · **Not implemented** · **Dropped**

| # | Feature | Status | Notes |
|---|---------|--------|-------|
| F1 | Multiple records | Implemented | Stable IDs; duplicate names allowed |
| F2 | Add / rename / delete record | Implemented | Name + note in sheets; delete has confirm + Undo; no color-tag UI |
| F3 | Add deposit entry | Implemented | Label, amount, date, note, optional category |
| F4 | Add expense entry | Implemented | Same form as deposit with explicit type toggle |
| F5 | Edit entry fields | Implemented | All entry fields editable |
| F6 | Delete entry | Implemented | Confirm/delete with immediate Undo |
| F7 | Record deposit/expense totals | Implemented | Live Room totals in minor units |
| F8 | Remaining balance | Implemented | Shown on record detail and dashboard |
| F9 | Quick calculator | Implemented | Safe recursive-descent parser in entry amount sheet |
| F10 | Copy/share record text | Implemented | Plain-text invoice via share sheet or clipboard |
| F11 | Currency setting | Implemented | BDT, INR, USD, EUR, CAD, GBP, JPY, Others; change warns |
| F12 | Theme setting | Partial | System/Light/Dark + dynamic color opt-in; no accent picker |
| F13 | Font size setting | Implemented | Slider range 85%–130% |
| F14 | Backup / restore | Implemented | Versioned JSON v2, merge/replace, 25 MB cap |
| F15 | Import v1 backup | Not implemented | Explicitly out of scope for V2 |
| F16 | CSV export | Implemented | All entries from Backup & data; not range-scoped |
| F17 | Clear all data | Implemented | Deletes records/entries/custom categories; settings kept |
| F18 | About page | Implemented | Logo, version, summary, What's new, source/share links |
| F19 | Onboarding / tutorial | Not implemented | No first-run flag or onboarding route |
| F20 | Dashboard | Implemented | Totals, record count, recent records, quick actions |
| F21 | Statistics | Partial | Preset ranges, totals, monthly bars, category donut |
| F22 | Search / sort / filter | Implemented | Records and entries; case-insensitive search |
| F23 | Categories | Implemented | CRUD, type, color, icon key, persisted reorder |
| F24 | App lock | Dropped | Not in V2 |
| F25 | Menu + title design | Partial | Screen headers + floating icon-only bottom bar; no adaptive nav |

## 2. Records

Implemented behavior:

- Create a record with a required name (1–80 chars) and optional note.
- Rename and edit the note; changes persist through Room.
- Delete after a confirmation naming the record and warning about entries.
- Undo restores the record snapshot including entries until the snackbar expires.
- Duplicate names are stored (IDs are authoritative); there is no duplicate warning.
- Records list supports search by name/note and these sort orders:
  Recently updated, Name A–Z, Most left, Least left, Oldest first.
- `is_archived` exists in the schema but has no UI in v2.0.

Not implemented: color-tag picker, archive UI, per-record currency.

## 3. Entries

Implemented behavior:

- Add a deposit or expense with label, amount, date, note, and optional category.
- New entries default to today; the date picker allows backdating.
- Edit any field later.
- Delete with immediate Undo.
- Search by label, note, or category name.
- Filter by type (All/Expenses/Deposits) and category.
- Sort by Newest, Oldest, Highest amount, Lowest amount, or Name A–Z.
- Amounts are parsed to integer minor units; zero, negative, and excess decimals
  are rejected.
- A calculator dialog supports `+ - * / ( )`, decimals, unary signs, and
  division-by-zero errors.

## 4. Totals and sharing

- Record detail shows deposits, expenses, and remaining balance.
- Dashboard shows global remaining, income, expense, and record count.
- Remaining is deposits − expenses; negative values are styled with danger color.
- Share/copy builds a plain-text invoice with deposits, expenses, remaining,
  record name, note, and generated date.
- Sharing is user-initiated via Android share sheet; clipboard is the fallback.

## 5. Currency

Supported currencies: BDT, INR, USD, EUR, CAD, GBP, JPY, and Others.

- JPY displays 0 decimals; all others display 2.
- Changing currency shows a confirmation explaining that existing amounts are
  not converted.
- Backup import can change the active currency and reports the change.

## 6. Themes and font size

- Theme mode: System, Light, or Dark.
- Dynamic color is opt-in and only visible on Android 12+ (API 31+).
- Font size uses a slider from 85% to 130%.
- Mint is the fixed brand palette; no accent-color selector exists.
- Tap sounds are fixed on; the settings toggle is intentionally commented out.

## 7. Backup and data

- JSON backup format is `trackmint-backup`, schema version 2.
- Export includes categories, records, nested entries, currency, app version,
  and export time. It does not include DataStore settings.
- Import validates before writing and offers Merge or Replace.
- CSV export writes one row per entry with a header row and UTF-8 BOM.
- Clear all data keeps currency and appearance settings.
- No v1 backup import, CSV import, or cloud backup.

## 8. Categories

- Default set of eight categories is seeded on first launch and after clear.
- User can add, rename, change type, and delete categories.
- Deleting a category sets its entries to uncategorized.
- Manual order persists through `sort_order`, with up/down controls in the
  Categories screen.
- Categories are used for entry labeling, entry filters, and statistics.

## 9. Statistics

- Ranges: This month, Last month, Last 3 months, Last 6 months, This year,
  All time.
- Shows deposits, expenses, net, savings rate, monthly flow bars, and expense
  category split.
- No custom range, balance-over-time line chart, top-expense list, or
  statistics-only CSV export.

## 10. Navigation and UI shell

- Single activity hosts a Compose `NavHost`.
- Top-level routes: dashboard, records, statistics, settings.
- Child routes: `record/{recordId}`, categories, about, import-export.
- A floating bottom bar with icons (no text labels) appears only on top-level
  destinations.
- Screens use `ScreenHeader` for titles/subtitles and back navigation.
- Dynamic launcher shortcut "New record" (API 25+) opens Records and starts the
  new-record sheet.
- No onboarding, navigation rail, drawer, or tablet list-detail layout.

## 11. Deferred / out of scope

- v1 backup import
- Onboarding
- Adaptive/tablet navigation
- Accent theme picker, high-contrast theme
- Custom statistics range and additional charts
- CSV import, encrypted backups, per-range CSV export
- Archive UI, recurring entries, budgets, notifications
- Widgets, app lock, biometrics, cloud sync, multi-user support
