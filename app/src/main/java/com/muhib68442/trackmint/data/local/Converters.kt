package com.muhib68442.trackmint.data.local

import androidx.room.TypeConverter
import com.muhib68442.trackmint.domain.model.EntryType

class Converters {
    @TypeConverter
    fun fromEntryType(type: EntryType): Int = type.value

    @TypeConverter
    fun toEntryType(value: Int): EntryType = EntryType.fromValue(value)
}
