# 03 — Database (SQLite / Room)

## 1. Principles

1. **SQLite is the source of truth.** No `localStorage`, no JSON file as primary
   storage.
2. **Stable integer primary keys**, never names. Renaming a record cannot break
   relations.
3. **Amounts are integers in minor units** (e.g., cents/paisa) to avoid floating
   point errors. Formatting is a presentation concern.
4. **Foreign keys with cascade delete** so deleting a record removes its entries.
5. **Timestamps** (`createdAt`, `updatedAt`) on every row.
6. **`entryDate`** is separate from `createdAt` so users can backdate entries.
7. **`schemaVersion`** stored in `app_meta` for backup/restore clarity.
8. **WAL mode** enabled for reliability and performance.
9. All multi-table writes use `@Transaction`.

## 2. Entity relationship

```
┌────────────────────┐         ┌────────────────────┐
│      records       │ 1     N │      entries       │
├────────────────────┤◄────────┤────────────────────┤
│ id (PK)            │         │ id (PK)            │
│ name               │         │ recordId (FK)      │
│ note               │         │ name               │
│ colorTag           │         │ type (0/1)         │
│ createdAt          │         │ amountMinor        │
│ updatedAt          │         │ categoryId (FK?)   │
│ sortOrder          │         │ entryDate          │
│ isArchived         │         │ note               │
└────────────────────┘         │ createdAt          │
                               │ updatedAt          │
                               │ sortOrder          │
                               └─────────┬──────────┘
                                         │ N
                                         │ 1
                               ┌─────────▼──────────┐
                               │     categories     │
                               ├────────────────────┤
                               │ id (PK)            │
                               │ name               │
                               │ type (expense/...) │
                               │ colorHex           │
                               │ iconKey            │
                               │ isDefault          │
                               └────────────────────┘

┌────────────────────┐
│      app_meta      │
├────────────────────┤
│ key (PK)           │
│ value              │
└────────────────────┘
```

Settings live in **DataStore**, not SQLite (see §9). `app_meta` stores
database/backup metadata only.

## 3. DDL

```sql
PRAGMA foreign_keys = ON;

CREATE TABLE records (
    id          INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    name        TEXT    NOT NULL,
    note        TEXT,
    color_tag   TEXT,
    created_at  INTEGER NOT NULL,
    updated_at  INTEGER NOT NULL,
    sort_order  INTEGER NOT NULL DEFAULT 0,
    is_archived INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX index_records_name ON records(name);
CREATE INDEX index_records_archived ON records(is_archived);

CREATE TABLE categories (
    id          INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    name        TEXT    NOT NULL,
    type        INTEGER NOT NULL DEFAULT 0,  -- 0 = expense, 1 = deposit, 2 = both
    color_hex   TEXT,
    icon_key    TEXT,
    is_default  INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX index_categories_type ON categories(type);

CREATE TABLE entries (
    id           INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    record_id    INTEGER NOT NULL,
    name         TEXT    NOT NULL,
    type         INTEGER NOT NULL,            -- 0 = expense, 1 = deposit
    amount_minor INTEGER NOT NULL,            -- > 0, currency minor units
    category_id  INTEGER,
    entry_date   INTEGER NOT NULL,            -- epoch millis (local date at noon)
    note         TEXT,
    created_at   INTEGER NOT NULL,
    updated_at   INTEGER NOT NULL,
    sort_order   INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY(record_id)   REFERENCES records(id)    ON DELETE CASCADE,
    FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE INDEX index_entries_record_id ON entries(record_id);
CREATE INDEX index_entries_entry_date ON entries(entry_date);
CREATE INDEX index_entries_category_id ON entries(category_id);
CREATE INDEX index_entries_record_date ON entries(record_id, entry_date);

CREATE TABLE app_meta (
    key   TEXT PRIMARY KEY NOT NULL,
    value TEXT
);
```

> Room generates equivalent DDL from entities. The SQL above is the reference
> for reviews and manual inspection.

## 4. Kotlin entities (reference)

```kotlin
@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val note: String? = null,
    @ColumnInfo(name = "color_tag") val colorTag: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false
)

@Entity(
    tableName = "entries",
    foreignKeys = [
        ForeignKey(
            entity = RecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["record_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("record_id"), Index("entry_date"),
        Index("category_id"), Index("record_id", "entry_date")
    ]
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "record_id") val recordId: Long,
    val name: String,
    val type: EntryType,                 // stored as Int via TypeConverter
    @ColumnInfo(name = "amount_minor") val amountMinor: Long,
    @ColumnInfo(name = "category_id") val categoryId: Long? = null,
    @ColumnInfo(name = "entry_date") val entryDate: Long,
    val note: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0
)

enum class EntryType(val value: Int) {
    EXPENSE(0), DEPOSIT(1);
}
```

### Money representation

- Store `amount_minor: Long`.
- The active currency determines fraction digits:
  - BDT, USD, EUR, INR, GBP, CAD → 2 digits (×100)
  - JPY → 0 digits (×1)
- `Money` domain type holds `minor: Long` + `currency: Currency`.
- Never store `Double` for money.

## 5. DAOs

### RecordDao
```kotlin
@Dao
interface RecordDao {
    @Query("SELECT * FROM records WHERE is_archived = 0 ORDER BY updated_at DESC")
    fun observeActive(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE id = :id")
    fun observeById(id: Long): Flow<RecordEntity?>

    @Query("""
        SELECT r.*, 
               COALESCE(SUM(CASE WHEN e.type = 1 THEN e.amount_minor ELSE 0 END), 0) AS deposits,
               COALESCE(SUM(CASE WHEN e.type = 0 THEN e.amount_minor ELSE 0 END), 0) AS expenses
        FROM records r
        LEFT JOIN entries e ON e.record_id = r.id
        WHERE r.is_archived = 0
        GROUP BY r.id
        ORDER BY r.updated_at DESC
    """)
    fun observeWithTotals(): Flow<List<RecordWithTotals>>

    @Insert suspend fun insert(record: RecordEntity): Long
    @Update suspend fun update(record: RecordEntity)
    @Query("DELETE FROM records WHERE id = :id") suspend fun deleteById(id: Long)
}
```

### EntryDao
```kotlin
@Dao
interface EntryDao {
    @Query("SELECT * FROM entries WHERE record_id = :recordId ORDER BY sort_order, entry_date, id")
    fun observeForRecord(recordId: Long): Flow<List<EntryEntity>>

    @Insert suspend fun insert(entry: EntryEntity): Long
    @Update suspend fun update(entry: EntryEntity)
    @Query("DELETE FROM entries WHERE id = :id") suspend fun deleteById(id: Long)
    @Query("DELETE FROM entries WHERE record_id = :recordId") suspend fun deleteForRecord(recordId: Long)
}
```

### StatsDao
```kotlin
@Dao
interface StatsDao {
    @Query("SELECT COALESCE(SUM(amount_minor),0) FROM entries WHERE type = 1 AND entry_date BETWEEN :from AND :to")
    fun observeDeposits(from: Long, to: Long): Flow<Long>

    @Query("SELECT COALESCE(SUM(amount_minor),0) FROM entries WHERE type = 0 AND entry_date BETWEEN :from AND :to")
    fun observeExpenses(from: Long, to: Long): Flow<Long>

    @Query("""
        SELECT strftime('%Y-%m', entry_date/1000, 'unixepoch', 'localtime') AS month,
               SUM(CASE WHEN type = 1 THEN amount_minor ELSE 0 END) AS deposits,
               SUM(CASE WHEN type = 0 THEN amount_minor ELSE 0 END) AS expenses
        FROM entries
        WHERE entry_date BETWEEN :from AND :to
        GROUP BY month ORDER BY month
    """)
    fun observeMonthly(from: Long, to: Long): Flow<List<MonthlyBucket>>

    @Query("""
        SELECT COALESCE(c.name, 'Uncategorized') AS category,
               SUM(e.amount_minor) AS total
        FROM entries e LEFT JOIN categories c ON c.id = e.category_id
        WHERE e.type = 0 AND e.entry_date BETWEEN :from AND :to
        GROUP BY e.category_id ORDER BY total DESC
    """)
    fun observeExpenseByCategory(from: Long, to: Long): Flow<List<CategoryTotal>>
}
```

## 6. Relations / projections

Room `@Relation` or query projections produce UI models:

```kotlin
data class RecordWithTotals(
    val id: Long,
    val name: String,
    val note: String?,
    val updatedAt: Long,
    val deposits: Long,
    val expenses: Long
) {
    val remaining: Long get() = deposits - expenses
}
```

## 7. Statistics SQL notes

- Time bucketing uses `strftime` on `entry_date / 1000` with `'unixepoch'` and
  `'localtime'`.
- Date ranges are computed in Kotlin (start-of-day / end-of-day, local timezone)
  and passed as epoch millis; SQL does not guess the timezone.
- For "all time", pass `0` and `Long.MAX_VALUE`.
- Aggregate in SQL, not in Kotlin, for performance.

## 8. Migrations

- Room `Migration` objects for every schema change; **never** use
  `fallbackToDestructiveMigration()` in release.
- Version starts at **1**.
- Migration policy:
  1. Add migration `n → n+1` with SQL.
  2. Add a Room migration test with schema JSON.
  3. Increment `@Database(version = …)`.
- Export/import schema is versioned separately (`schemaVersion` in JSON) and
  kept backward compatible.

### Initial migration example
```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE records ADD COLUMN note TEXT")
    }
}
```

## 9. Settings storage (DataStore)

Settings are not relational and do not need joins, so `Preferences DataStore`
is used:

| Key | Type | Default |
|-----|------|---------|
| `currency_code` | String | `BDT` |
| `theme_mode` | String | `system` |
| `accent_theme` | String | `mint` |
| `use_dynamic_color` | Boolean | `true` (Android 12+) |
| `font_scale` | Float | `1.0` |
| `first_run_completed` | Boolean | `false` |
| `default_entry_type` | String | `expense` |
| `date_format` | String | `device` |

The previous v1 keys (`currency`, `theme`, `fontSize`, `isFirstTime`,
`appLock`) are mapped during v1 import. `appLock` is not part of v2.0.

## 10. Seeding

On first database creation, insert default categories:

| Name | Type | Color |
|------|------|-------|
| Food | expense | #E67E22 |
| Transport | expense | #3498DB |
| Shopping | expense | #9B59B6 |
| Bills | expense | #E74C3C |
| Health | expense | #1ABC9C |
| Entertainment | expense | #F1C40F |
| Other | expense | #7F8C8D |
| Income | deposit | #2ECC71 |

Categories are optional on entries (`category_id` nullable), so existing/v1
entries import as "Uncategorized".

## 11. Data integrity rules

- `records.name`: trimmed, 1..80 chars. Duplicate names **allowed** (IDs are
  authoritative) but UI warns on exact duplicates.
- `entries.name`: trimmed, 1..120 chars.
- `amount_minor > 0`.
- Delete record → cascade delete entries (confirm dialog).
- Hard delete in v2.0; optional soft-delete/undo is a P2 decision.
- Undo snackbar after deletion reinserts the row with the same ID.

## 12. Backup implications

- Export reads normalized tables + settings.
- Import validates and writes in a single transaction.
- `app_meta` records `schema_version` and `last_export_at` for diagnostics.
- See [08-IMPORT-EXPORT.md](./08-IMPORT-EXPORT.md).
