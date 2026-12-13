package com.muhib68442.trackmint.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.muhib68442.trackmint.data.local.dao.AppMetaDao
import com.muhib68442.trackmint.data.local.dao.CategoryDao
import com.muhib68442.trackmint.data.local.dao.EntryDao
import com.muhib68442.trackmint.data.local.dao.RecordDao
import com.muhib68442.trackmint.data.local.dao.StatsDao
import com.muhib68442.trackmint.data.local.entity.AppMetaEntity
import com.muhib68442.trackmint.data.local.entity.CategoryEntity
import com.muhib68442.trackmint.data.local.entity.EntryEntity
import com.muhib68442.trackmint.data.local.entity.RecordEntity

@Database(
    entities = [
        RecordEntity::class,
        CategoryEntity::class,
        EntryEntity::class,
        AppMetaEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class TrackMintDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
    abstract fun entryDao(): EntryDao
    abstract fun categoryDao(): CategoryDao
    abstract fun statsDao(): StatsDao
    abstract fun appMetaDao(): AppMetaDao

    companion object {
        const val NAME = "trackmint.db"
        const val SCHEMA_VERSION = 2
    }
}

/** Adds the category sort order introduced in schema 2. */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE categories ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0")

        // Seed the canonical order for the built-in categories.
        DefaultCategories.all.forEachIndexed { index, category ->
            db.execSQL(
                "UPDATE categories SET sort_order = ? " +
                    "WHERE name = ? AND type = ? AND is_default = 1",
                arrayOf(index, category.name, category.type),
            )
        }

        // Append any custom categories alphabetically after the defaults.
        db.query(
            "SELECT id FROM categories WHERE is_default = 0 ORDER BY name COLLATE NOCASE",
        ).use { cursor ->
            var index = DefaultCategories.all.size
            while (cursor.moveToNext()) {
                db.execSQL(
                    "UPDATE categories SET sort_order = ? WHERE id = ?",
                    arrayOf(index, cursor.getLong(0)),
                )
                index++
            }
        }

        db.execSQL("UPDATE app_meta SET value = '2' WHERE key = 'schema_version'")
    }
}

/** Seeds the default categories the first time the database is created. */
internal object SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        DefaultCategories.all.forEach { category ->
            db.execSQL(
                "INSERT INTO categories (name, type, color_hex, icon_key, is_default, sort_order) " +
                    "VALUES (?, ?, ?, ?, 1, ?)",
                arrayOf(category.name, category.type, category.colorHex, category.iconKey, category.sortOrder),
            )
        }
        db.execSQL(
            "INSERT INTO app_meta (key, value) VALUES ('schema_version', '2')",
        )
    }
}
