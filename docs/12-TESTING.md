# 12 — Testing

## 1. Actual test strategy

| Level | Status | Scope |
|-------|--------|-------|
| Unit (JUnit 4.13.2) | Implemented | Pure helpers in `core/`: money, rules, filters, backup, CSV, calculator, dates, invoice |
| Coroutine/Turbine | Not present | No Flow/state tests in the repository |
| Room database | Not present | No in-memory DAO or migration tests; schemas are committed |
| Compose UI / Robolectric | Not present | No `androidTest` sources exist |
| Manual device QA | Pending user | UI, SAF files, themes, accessibility, shortcuts, release behavior |

The existing suite has **91 `@Test` methods** and passes with 0 failures.
Coverage is intentionally focused on pure logic; device behavior is verified
manually.

## 2. Commands

```powershell
# Unit tests only
.\gradlew.bat :app:testDebugUnitTest

# Debug build + unit tests
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest

# Release build (signing values required for a signed APK)
.\gradlew.bat :app:assembleRelease
```

`.\gradlew.bat connectedDebugAndroidTest` is configured in the build file, but
there are no instrumented test sources, so it would not add coverage today.

## 3. Existing unit tests

| Test class | Count | Coverage |
|------------|------:|----------|
| `core/backup/BackupCodecTest` | 7 | Round-trip, unknown fields, BOM, blank/invalid/non-backup JSON, wrong format |
| `core/backup/BackupNamesTest` | 2 | JSON timestamp name, CSV month bucket name |
| `core/backup/BackupValidatorTest` | 13 | Schema versions, blank names, skipped entries, date clamping, warnings, categories, currency fallback, trimming, notes, type coercion |
| `core/backup/CsvExporterTest` | 5 | Header/rows, currency decimals, quoting, formula disarming, empty rows |
| `core/calc/ExpressionCalculatorTest` | 11 | Precedence, parentheses, division, unary signs, spaces/symbols, leading `=`, division by zero, malformed input, expression detection |
| `core/category/CategoryRulesTest` | 8 | Normalization, blank/limit checks, case-insensitive duplicates, editing rules |
| `core/entry/EntryRulesTest` | 5 | Entry name/note trimming, blank, length limits |
| `core/filter/EntryFilterTest` | 7 | Type/category/query filters, combined filters, date/amount/name sorts |
| `core/filter/RecordFilterTest` | 6 | Query by name/note, update/name/balance sorts, no matches |
| `core/money/MoneyTest` | 11 | BDT/JPY formatting, negative values, grouped/one-decimal/zero-decimal parsing, precision and invalid input, plain-string editing |
| `core/share/InvoiceFormatterTest` | 6 | Header/record/note, signed dated entries, totals, negative remaining, omissions, empty record |
| `core/time/DatePickerConversionTest` | 2 | Picker millis round-trip, local-noon calendar-date stability |
| `core/time/StatsRangesTest` | 8 | Inclusive bounds for all six preset ranges, including month/year boundaries |

Total: **91**.

## 4. Not covered automatically

- DAO behavior: insert/observe, FK cascade, `SET_NULL`, totals projections.
- Migration `1 → 2` execution (schemas are committed but not executed in tests).
- ViewModel `StateFlow`/`Channel` behavior.
- Compose rendering, navigation, dialogs, sheets, and back stack.
- SAF picker, real file permissions, export/import round-trip.
- Theme switching, font scaling, dynamic color, and accessibility semantics.
- Performance with large datasets.
- v1 import and JSON fixture files: neither exists.

These gaps are deliberate for v2.0; they are documented rather than hidden.

## 5. Manual QA checklist

The user performs this on a device with the signed release APK.

### Records

- [ ] Empty name is blocked.
- [ ] Long names are handled without crashing.
- [ ] Duplicate names are stored without a warning.
- [ ] Rename and note edits persist after restart.
- [ ] Delete confirmation names the record and warns about entries.
- [ ] Undo restores the record and its entries immediately after delete.

### Entries

- [ ] Add deposit and expense with decimals.
- [ ] JPY amount uses 0 decimals.
- [ ] Backdate an entry.
- [ ] Edit label, amount, type, date, category, and note.
- [ ] Delete updates totals and offers Undo.
- [ ] Empty label/amount and excess decimals are rejected.
- [ ] Calculator result inserts into the amount field.
- [ ] Share/copy produces a readable plain-text invoice.

### Totals

- [ ] Deposits, expenses, and remaining are correct.
- [ ] Negative remaining uses the danger color.
- [ ] Dashboard totals match the sum of records.

### Statistics

- [ ] Each of the six preset ranges works.
- [ ] Monthly chart matches deposits/expenses totals.
- [ ] Category donut sums to expense total.
- [ ] Uncategorized entries appear in the donut.
- [ ] Empty range shows the empty state.

### Backup and data

- [ ] Export creates a JSON file at the chosen SAF location.
- [ ] Export creates a CSV file with the expected columns.
- [ ] Export JSON → clear data → restore reproduces records/entries/categories.
- [ ] Merge adds data without deleting existing records.
- [ ] Replace warns and replaces data.
- [ ] Invalid/wrong-version file is rejected without data loss.
- [ ] Canceling restore leaves data unchanged.
- [ ] Clear data keeps settings and reseeds default categories.
- [ ] No v1 import option is shown or expected.

### Settings and themes

- [ ] Currency applies app-wide and change asks for confirmation.
- [ ] System/light/dark modes work.
- [ ] Dynamic color toggles on API 31+ and is off by default.
- [ ] Font-size slider persists after restart.
- [ ] Tap sounds are fixed-on.
- [ ] Categories add/edit/move/delete work in the chosen order.
- [ ] About shows version `2.0.0`.

### Navigation and shortcut

- [ ] Bottom bar shows only on top-level routes.
- [ ] Back from child screens returns to the parent.
- [ ] New record shortcut opens Records and the new-record sheet.
- [ ] Top-level switching preserves search/sort state.

### Non-functional

- [ ] Manifest has no `INTERNET` permission.
- [ ] App works in airplane mode.
- [ ] App works after process death.
- [ ] Works on API 24 and on a current Android version.
- [ ] Landscape and tablet layouts are usable (adaptive layouts are deferred).
- [ ] RTL layout is not broken.
- [ ] TalkBack traversal and 200% system font remain readable.

## 6. Suggested manual test data

- Small: 2 records, 5 entries.
- Medium: 10 records, 200 entries across 6 months.
- Large: 100 records, 10,000 entries (manual performance check only).
- Currency variants: BDT, USD, JPY.
- Edge cases: negative balance, zero entries, duplicate names, emoji names,
  backdated entries, uncategorized entries.

## 7. Tooling notes

- JUnit 4 is the only active test dependency.
- Compose UI test dependencies exist in the build file, but no tests use them.
- Room schema JSON files for versions 1 and 2 are committed under
  `app/schemas/`.
- See [10-BUILD-AND-RELEASE.md](./10-BUILD-AND-RELEASE.md#10-release-checklist)
  for build/release verification status.
