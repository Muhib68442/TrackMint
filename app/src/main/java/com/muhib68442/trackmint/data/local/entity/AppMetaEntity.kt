package com.muhib68442.trackmint.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Non-relational metadata: schema version, last export time, diagnostics. */
@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val key: String,
    val value: String?,
)
