# 08 — Import / Export

## 1. Goals

- Let the user back up **all** data to a portable file.
- Let the user restore it later, on the same or a new device.
- Import old **v1 backups** so existing data is not lost.
- Never lose data on a failed import.
- Require no storage permission (use SAF).

## 2. Formats

| Format | Direction | Priority | Purpose |
|--------|-----------|----------|---------|
| TrackMint JSON v2 | export + import | P0 | Full-fidelity backup |
| TrackMint v1 backup JSON | import only | P0 | Migration |
| Entries CSV | export | P2 | Spreadsheet/reporting |

Primary backup is **JSON**. CSV is one-way (export) because CSV loses structure
(relations, settings, types).

## 3. v2 JSON schema

```json
{
  "format": "trackmint-backup",
  "schemaVersion": 2,
  "appVersion": "2.0.0",
  "exportedAt": "2026-12-11T10:30:00Z",
  "currencyCode": "BDT",
  "settings": {
    "themeMode": "system",
    "accentTheme": "mint",
    "useDynamicColor": true,
    "fontScale": 1.0,
    "dateFormat": "device"
  },
  "categories": [
    { "id": 1, "name": "Food", "type": 0, "colorHex": "#E67E22", "iconKey": "food" }
  ],
  "records": [
    {
      "id": 10,
      "name": "Tour",
      "note": null,
      "colorTag": "#3CA855",
      "createdAt": 1760000000000,
      "updatedAt": 1760000000000,
      "sortOrder": 0,
      "isArchived": false,
      "entries": [
        {
          "id": 100,
          "name": "Muhib",
          "type": 1,
          "amountMinor": 20000,
          "categoryId": null,
          "entryDate": 1760000000000,
          "note": null,
          "createdAt": 1760000000000,
          "updatedAt": 1760000000000,
          "sortOrder": 0
        }
      ]
    }
  ]
}
```

### Rules
- `format` must equal `trackmint-backup`.
- `schemaVersion` is an integer; v2 = `2`.
- `amountMinor` is a positive integer in the currency's smallest unit.
- `type`: `1` = deposit, `0` = expense.
- Timestamps are epoch millis (UTC).
- IDs are export-local; importer may remap them.
- `entries` are nested under records for readability.

## 4. Export flow

1. User taps **Settings → Export data** (or Statistics → Export range for CSV).
2. App queries all records/entries/categories + settings in one read.
3. Serialize to JSON with `schemaVersion = 2`.
4. Launch `ActivityResultContracts.CreateDocument("application/json")` with a
   default name: `trackmint_backup_YYYY-MM-DD_HH-mm-ss.json`.
5. Write via `contentResolver.openOutputStream(uri)` on `Dispatchers.IO`.
6. Show success snackbar with file name.

Notes:
- No storage permission needed.
- The user chooses the destination (Downloads, Drive, etc.).
- Export is unencrypted; show a one-time notice that the file contains
  financial data.
- Share intent (`ACTION_SEND`) is an optional shortcut after export.

## 5. Import flow (v2)

1. User taps **Settings → Import data**.
2. `ActivityResultContracts.OpenDocument(arrayOf("application/json"))`.
3. Read stream, enforce a size cap (e.g., 25 MB) and UTF-8.
4. Parse JSON; detect `format`/`schemaVersion`.
5. Validate structure and values (see §7).
6. Ask: **Replace all** or **Merge**.
   - Replace: clear tables, then insert everything (single transaction).
   - Merge: add records/entries; remap IDs; skip/duplicate policy per §8.
7. Show a summary: records, entries, skipped, warnings.
8. On any fatal error → rollback and show details.

All writes happen inside `roomDatabase.withTransaction { ... }`.

## 6. v1 backup import (migration)

v1 backups look like:

```json
{
  "Tour": "{\"title\":\"Tour\",\"entries\":[{\"name\":\"Muhib\",\"sign\":\"+\",\"amount\":\"200\"}]}",
  "settings": "[{\"currency\":\"USD\",\"theme\":\"light\",\"fontSize\":\"medium\",\"isFirstTime\":\"false\",\"appLock\":\"0000\"}]"
}
```

### Adapter rules
- Top-level keys other than `settings` are records.
- Each value is a **JSON string** that must be parsed again.
- `entries[].sign`: `"+"` → deposit (1), `"-"` → expense (0).
- `entries[].amount` is a string → parse to decimal, convert to minor units
  using the imported currency.
- No dates exist in v1 → assign `entryDate = importedAt` (or the backup file's
  timestamp) and keep original order via `sortOrder`.
- `settings` is an array with one object:
  - currency → `currency_code` (default BDT if unknown)
  - theme → theme mode
  - fontSize → font scale
  - isFirstTime → ignore (onboarding state stays)
  - appLock → drop
- Record names become `records.name`; duplicate names are allowed.
- If the same top-level key appears twice (impossible in JSON), last wins.

### Detection
- If `format == "trackmint-backup"` → v2 importer.
- Else if all non-`settings` values are strings that parse to objects with
  `title` + `entries` → v1 importer.
- Else → "Unrecognized backup file".

## 7. Validation rules

| Check | On failure |
|-------|-----------|
| File is valid JSON | Reject with message |
| `format`/legacy shape recognized | Reject |
| `schemaVersion` ≤ supported | Reject (newer app version) |
| Record `name` non-blank ≤ 80 chars | Trim; reject empty |
| Entry `name` non-blank ≤ 120 chars | Trim; reject empty |
| `amountMinor` > 0 | Reject entry / report |
| `type` ∈ {0,1} | Reject entry |
| `entryDate` is sane (1970..now+1y) | Clamp to now, warn |
| Category refs exist | Set null, warn |
| Record/entry counts within limits | Reject if absurd (> 1M) |
| Currency code supported | Default BDT, warn |

Collect warnings instead of failing the whole import when safe; fail only on
structural or type errors.

## 8. Merge vs replace

### Replace
- Deletes all rows in `entries`, `records`, `categories` (order respects FKs).
- Inserts imported data.
- Resets settings only if the file contains settings and user confirms.

### Merge
- Keeps existing data.
- Inserts imported records as new records.
- ID remapping: map imported record IDs → new IDs; entry `recordId` and
  `categoryId` remapped accordingly.
- Duplicate detection:
  - Exact record name match → append ` (imported)` or ask user.
  - No entry-level dedupe by default (labels/amounts may legitimately repeat).
- Summary reports added/skipped counts.

Default action: **Merge** (non-destructive). Replace requires explicit
confirmation.

## 9. CSV export (P2)

Columns:
```
record,entry,type,amount,currency,date,category,note
Tour,Muhib,deposit,200.00,BDT,2026-08-27,,
Tour,Bus Fare,expense,80.00,BDT,2026-08-27,Transport,
```
- Header always included.
- Amount formatted with 2 decimals (JPY: 0).
- UTF-8 with BOM for spreadsheet compatibility.
- CSV injection guard: prefix cells starting with `= + - @` with `'`.

## 10. File naming

```
trackmint_backup_2026-12-11_10-30-00.json
trackmint_entries_2026-12.csv
```

## 11. Size and performance

- JSON export for 100k entries ≈ a few MB; fine for SAF.
- Stream parse/write if files exceed ~10 MB.
- Import runs in a background coroutine with progress (records processed).
- Cancellation rolls back the transaction.

## 12. Privacy

- Export contains private financial data.
- No encryption in v2.0 (documented limitation; candidate for v2.1).
- No upload, no network permission.
- Show destination and file name after export.
- Clear-data flow recommends exporting first.

## 13. Error messages (examples)

- "This file isn't a TrackMint backup."
- "This backup was made by a newer version of TrackMint."
- "Some entries were skipped (invalid amounts). 3 warnings."
- "Import failed. Your existing data was not changed."

## 14. Testing fixtures

- `valid_v2.json` (2 records, mixed types, categories)
- `valid_v1.json` (from the shipped v1 sample backup)
- `invalid_json.txt`
- `missing_fields.json`
- `future_schema.json`
- `empty.json`
- `large_10k_entries.json`

See [12-TESTING.md](./12-TESTING.md).
