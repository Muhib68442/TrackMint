# 08 — Import / Export

## 1. Current formats

| Format | Direction | Purpose |
|--------|-----------|---------|
| TrackMint JSON v2 | Export + import | Full-fidelity backup of categories, records, and entries |
| Entries CSV | Export only | Spreadsheet/reporting view of all entries |

There is no v1 backup import, no CSV import, and no settings in the JSON backup.
All file operations use the Storage Access Framework; no storage permission is
requested.

## 2. JSON schema

`BackupFile` is defined in `core/backup/BackupModels.kt`.

```json
{
  "format": "trackmint-backup",
  "schemaVersion": 2,
  "appVersion": "2.0.0",
  "exportedAt": "2026-12-17T10:30:00Z",
  "currencyCode": "BDT",
  "categories": [
    {
      "id": 1,
      "name": "Food",
      "type": 0,
      "colorHex": "#E67E22",
      "iconKey": "restaurant",
      "isDefault": true
    }
  ],
  "records": [
    {
      "id": 10,
      "name": "Tour",
      "note": null,
      "colorTag": null,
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

Rules:

- `format` must equal `trackmint-backup`.
- `schemaVersion` must equal `2`; older and newer versions are rejected.
- `type`: `1` = deposit, `0` = expense.
- `amountMinor` is a positive integer in the backup currency's minor units.
- Timestamps are epoch millis.
- IDs are export-local and are remapped on import.
- DataStore settings such as theme and font scale are not exported.

## 3. Export flow

1. Open Settings → Backup & data.
2. Tap **Backup file** for JSON or **Spreadsheet (CSV)** for CSV.
3. `ActivityResultContracts.CreateDocument` asks for a destination:
   - JSON MIME: `application/json`
   - CSV MIME: `text/csv`
4. `BackupManager.exportDocument()` takes a transactional snapshot.
5. `BackupFileIO.write()` writes UTF-8 using SAF `openOutputStream(uri, "wt")`.
6. A snackbar reports the saved file name.

Default file names come from `BackupNames`:

```text
trackmint_backup_YYYY-MM-DD_HH-mm-ss.json
trackmint_entries_YYYY-MM.csv
```

Exports are unencrypted; the Backup & data screen warns about this.

## 4. Import flow

1. Open Settings → Backup & data → **Restore from backup**.
2. `OpenDocument` accepts `application/json`, `application/octet-stream`, and
   `text/plain`.
3. `BackupFileIO.read()` enforces a 25 MB size cap and decodes UTF-8.
4. `BackupCodec.decode()` parses JSON.
5. `BackupValidator.validate()` sanitizes values and collects warnings.
6. A dialog shows file name, counts, warnings, and two actions: **Merge** or
   **Replace**.
7. `BackupManager.importDocument()` writes in a Room transaction.
8. A summary reports added records, entries, categories, skipped entries, and
   currency changes.

Canceling at the dialog leaves data unchanged. A validation failure shows a
dialog and does not write.

## 5. Validation rules

Structural failures reject the file:

- Invalid JSON
- Wrong `format`
- `schemaVersion` not equal to 2
- More than 100,000 records or 1,000,000 entries
- File larger than 25 MB

Recoverable issues become warnings or skipped rows:

- Unknown currency code falls back to BDT.
- Blank names are skipped.
- Names are trimmed and truncated to documented limits.
- `amountMinor <= 0` or invalid `type` skips that entry.
- Unusual dates are set to today (the import time).
- Dangling category references become null.
- Warnings are capped at 20 distinct messages.

## 6. Merge and replace

**Merge** (non-destructive):

- Keeps existing records and entries.
- Matches categories by case-insensitive name and type; adds missing ones.
- Inserts imported records as new records.
- Appends ` (imported)` or ` (imported N)` when record names collide.
- Does not deduplicate individual entries.

**Replace** (destructive):

- Deletes entries, records, and categories.
- Reseeds the eight default categories.
- Inserts the imported data.
- Requires explicit confirmation in the restore dialog.

Settings are not replaced by either mode. If the backup currency differs from
the current currency, `BackupManager` changes the active currency and reports it.

## 7. CSV export

Columns:

```text
record,entry,type,amount,currency,date,category,note
```

- One row per entry, sorted by record name, sort order, entry date, and ID.
- `type` is `deposit` or `expense`.
- Amount uses the active currency decimals; JPY has 0 decimals.
- Date uses the device timezone as `YYYY-MM-DD`.
- UTF-8 BOM is added for spreadsheet compatibility.
- Cells beginning with `= + - @`, tab, or carriage return are prefixed with `'`.
- Cells containing commas, quotes, or newlines are quoted per RFC 4180 style.

CSV export covers all entries; there is no range-scoped export from Statistics.

## 8. Clear all data

- Found in Backup & data → Danger zone.
- Confirmation explains that records and entries are permanently deleted and
  currency/appearance settings are kept.
- Reseeds default categories.
- No onboarding screen appears afterward.

## 9. Privacy and limitations

- Backup files contain private financial data and are unencrypted.
- No upload, analytics, or `INTERNET` permission.
- Android automatic backup and device transfer are disabled.
- No v1 adapter, CSV import, encrypted export, or cloud restore exists.

## 10. Tests

Unit tests exist for:

- `BackupCodecTest`
- `BackupNamesTest`
- `BackupValidatorTest`
- `CsvExporterTest`

There are no JSON fixture files or instrumented SAF tests in the repository.
Export → clear → restore is part of the manual QA checklist.
