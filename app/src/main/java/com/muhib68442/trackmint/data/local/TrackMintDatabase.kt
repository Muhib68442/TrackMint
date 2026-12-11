package com.muhib68442.trackmint.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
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
    version = 1,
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
        const val SCHEMA_VERSION = 1
    }
}

/** Seeds the default categories the first time the database is created. */
internal object SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val defaults = listOf(
            arrayOf("Food", 0, "#E67E22", "restaurant"),
            arrayOf("Transport", 0, "#3498DB", "directions_car"),
            arrayOf("Shopping", 0, "#9B59B6", "shopping_bag"),
            arrayOf("Bills", 0, "#E74C3C", "receipt"),
            arrayOf("Health", 0, "#1ABC9C", "health_and_safety"),
            arrayOf("Entertainment", 0, "#F1C40F", "movie"),
            arrayOf("Other", 0, "#7F8C8D", "category"),
            arrayOf("Income", 1, "#2ECC71", "payments"),
        )
        defaults.forEach { row ->
            db.execSQL(
                "INSERT INTO categories (name, type, color_hex, icon_key, is_default) " +
                    "VALUES (?, ?, ?, ?, 1)",
                row,
            )
        }
        db.execSQL(
            "INSERT INTO app_meta (key, value) VALUES ('schema_version', '1')",
        )
    }
}
