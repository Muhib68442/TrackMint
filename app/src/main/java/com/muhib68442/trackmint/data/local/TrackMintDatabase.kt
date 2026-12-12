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
        DefaultCategories.all.forEach { category ->
            db.execSQL(
                "INSERT INTO categories (name, type, color_hex, icon_key, is_default) " +
                    "VALUES (?, ?, ?, ?, 1)",
                arrayOf(category.name, category.type, category.colorHex, category.iconKey),
            )
        }
        db.execSQL(
            "INSERT INTO app_meta (key, value) VALUES ('schema_version', '1')",
        )
    }
}
