# 03 — Database (SQLite / Room)

## 1. Principles

1. SQLite through Room is the source of truth.
2. Records, entries, and categories use stable integer primary keys.
3. Amounts are integers in currency minor units; never floating point.
4. Foreign keys cascade entries on record delete and set `category_id` to null
   on category delete.
5. `createdAt` and `updatedAt` are stored on records and entries.
6. `entryDate` is separate from `createdAt` so users can backdate entries.
7. `app_meta` stores `schema_version`; backup JSON carries its own
   `schemaVersion`.
8. Multi-row writes use Room `withTransaction`.

## 2. Schema version

- Current database version: **2** (`TrackMintDatabase.SCHEMA_VERSION = 2`).
- Version 1 was the initial schema.
- `MIGRATION_1_2` adds `categories.sort_order`, seeds a canonical order for
  default categories, appends custom categories alphabetically, and updates
  `app_meta.schema_version` to `2`.
- Migration is registered in `DatabaseModule`.
- Room schemas are committed at `app/schemas/.../1.json` and `2.json`.
- There is no automated Room migration test yet.

## 3. Tables and indexes

```sql
CREATE TABLE records (
    id          INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    name        TEXT    NOT NULL,
    note        TEXT,
    color_tag   TEXT,
    created_at  INTEGER NOT NULL,
    updated_at  INTEGER NOT NULL,
    sort_order  INTEGER NOT NULL,
    is_archived INTEGER NOT NULL
);
CREATE INDEX index_records_name ON records(name);
CREATE INDEX index_records_is_archived ON records(is_archived);

CREATE TABLE categories (
    id          INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    name        TEXT    NOT NULL,
    type        INTEGER NOT NULL,
    color_hex   TEXT,
    icon_key    TEXT,
    is_default  INTEGER NOT NULL,
    sort_order  INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX index_categories_type ON categories(type);

CREATE TABLE entries (
    id           INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    record_id    INTEGER NOT NULL,
    name         TEXT    NOT NULL,
    type         INTEGER NOT NULL,
    amount_minor INTEGER NOT NULL,
    category_id  INTEGER,
    entry_date   INTEGER NOT NULL,
    note         TEXT,
    created_at   INTEGER NOT NULL,
    updated_at   INTEGER NOT NULL,
    sort_order   INTEGER NOT NULL,
    FOREIGN KEY(record_id)   REFERENCES records(id)    ON DELETE CASCADE,
    FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE SET NULL
);
CREATE INDEX index_entries_record_id ON entries(record_id);
CREATE INDEX index_entries_entry_date ON entries(entry_date);
CREATE INDEX index_entries_category_id ON entries(category_id);
CREATE INDEX index_entries_record_id_entry_date ON entries(record_id, entry_date);

CREATE TABLE app_meta (
    key   TEXT PRIMARY KEY NOT NULL,
    value TEXT
);
```

`is_archived` exists on `records` but there is no archive UI in v2.0.

## 4. Entity definitions

Entities live in `app/src/main/java/com/muhib68442/trackmint/data/local/entity/`:

- `RecordEntity.kt` — `records` table.
- `EntryEntity.kt` — contains both `CategoryEntity` and `EntryEntity`.
- `AppMetaEntity.kt` — `app_meta` key/value rows.
- `Converters.kt` — `EntryType` integer conversion.

Key fields:

| Entity | Important fields |
|--------|------------------|
| `RecordEntity` | `id`, `name`, `note`, `colorTag`, `createdAt`, `updatedAt`, `sortOrder`, `isArchived` |
| `CategoryEntity` | `id`, `name`, `type`, `colorHex`, `iconKey`, `isDefault`, `sortOrder` |
| `EntryEntity` | `id`, `recordId`, `name`, `type`, `amountMinor`, `categoryId`, `entryDate`, `note`, `createdAt`, `updatedAt`, `sortOrder` |
| `AppMetaEntity` | `key`, `value` |

`EntryType` is stored as an integer: `EXPENSE = 0`, `DEPOSIT = 1`.

## 5. Money representation

- `amount_minor` is a `Long`.
- `Currency.decimals` determines display scale: 2 for BDT/INR/USD/EUR/CAD/GBP
  and Others, 0 for JPY.
- `Money.format`, `Money.formatSigned`, `Money.toPlainString`, and `Money.parse`
  are the formatting/parsing entry points.
- Changing currency does not convert stored amounts; it only changes display.

## 6. DAOs

| DAO | Responsibility |
|-----|----------------|
| `RecordDao` | observe records with totals, by id, counts, all rows, insert/update/delete, touch timestamp |
| `EntryDao` | observe entries for record, totals, global totals, all rows, max sort order, insert/update/delete |
| `CategoryDao` | observe categories, by id, all rows, insert/update/delete, reorder persistence helpers |
| `StatsDao` | deposit sum, expense sum, monthly buckets, expense-by-category |
| `AppMetaDao` | read/write metadata rows |

## 7. Migrations

```kotlin
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE categories ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0")
        // default and custom category order is seeded here
        db.execSQL("UPDATE app_meta SET value = '2' WHERE key = 'schema_version'")
    }
}
```

`SeedCallback` inserts `app_meta.schema_version = 2` and the eight default
categories on first creation.

## 8. Settings storage (DataStore)

Settings are not relational and live in Preferences DataStore.

| Key | Type | Default | Current UI behavior |
|-----|------|---------|---------------------|
| `currency_code` | String | `BDT` | Currency picker in Settings |
| `theme_mode` | String | `SYSTEM` | System/Light/Dark segmented control |
| `accent_theme` | String | `mint` | Persisted, but no selector UI; theme uses mint |
| `use_dynamic_color` | Boolean | `false` | Toggle visible on API 31+ |
| `font_scale` | Float | `1.0` | Slider 0.85–1.30 |
| `sound_enabled` | Boolean | `true` | Persisted; UI toggle is intentionally commented out |
| `default_entry_type` | String | `EXPENSE` | Default behavior, no dedicated UI |

There are no `first_run_completed`, `date_format`, or v1 mapping keys.

## 9. Default categories

Seeded on first launch and after "Delete all data":

| Name | Type | Color | Initial sort order |
|------|------|-------|--------------------|
| Food | expense | `#E67E22` | 0 |
| Transport | expense | `#3498DB` | 1 |
| Shopping | expense | `#9B59B6` | 2 |
| Bills | expense | `#E74C3C` | 3 |
| Health | expense | `#1ABC9C` | 4 |
| Entertainment | expense | `#F1C40F` | 5 |
| Other | expense | `#7F8C8D` | 6 |
| Income | deposit | `#2ECC71` | 7 |

## 10. Data integrity rules

- Record name: trimmed, 1–80 characters; duplicates are allowed.
- Entry name: trimmed, 1–120 characters.
- `amount_minor > 0`.
- Record delete removes entries by FK cascade; the UI offers immediate Undo.
- Entry delete offers immediate Undo.
- Category delete sets `category_id` to null on its entries.
- Category names are unique case-insensitively and trimmed by `CategoryRules`.
- `sort_order` is rewritten into a contiguous sequence after category moves.

## 11. Backup implications

- JSON export reads categories, records, and entries in one Room transaction.
- Export metadata includes `currencyCode`, `appVersion`, `schemaVersion`, and
  `exportedAt`; it does not include DataStore settings.
- Import writes inside `withTransaction` and supports merge or replace.
- `app_meta` stores `schema_version` only; there is no `last_export_at` key.
- See [08-IMPORT-EXPORT.md](./08-IMPORT-EXPORT.md).
