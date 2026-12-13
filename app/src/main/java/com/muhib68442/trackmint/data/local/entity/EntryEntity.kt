package com.muhib68442.trackmint.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.muhib68442.trackmint.domain.model.EntryType

@Entity(
    tableName = "categories",
    indices = [Index(value = ["type"])],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** 0 = expense, 1 = deposit, 2 = both. */
    val type: Int = 0,
    @ColumnInfo(name = "color_hex") val colorHex: String? = null,
    @ColumnInfo(name = "icon_key") val iconKey: String? = null,
    @ColumnInfo(name = "is_default") val isDefault: Boolean = false,
    /** Position in user-facing category lists; ties fall back to name. */
    @ColumnInfo(name = "sort_order", defaultValue = "0") val sortOrder: Int = 0,
)

@Entity(
    tableName = "entries",
    foreignKeys = [
        ForeignKey(
            entity = RecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["record_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["record_id"]),
        Index(value = ["entry_date"]),
        Index(value = ["category_id"]),
        Index(value = ["record_id", "entry_date"]),
    ],
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "record_id") val recordId: Long,
    val name: String,
    val type: EntryType,
    @ColumnInfo(name = "amount_minor") val amountMinor: Long,
    @ColumnInfo(name = "category_id") val categoryId: Long? = null,
    @ColumnInfo(name = "entry_date") val entryDate: Long,
    val note: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
)
