package com.muhib68442.trackmint.data.mapper

import com.muhib68442.trackmint.data.local.entity.CategoryEntity
import com.muhib68442.trackmint.data.local.entity.EntryEntity
import com.muhib68442.trackmint.data.local.entity.RecordEntity
import com.muhib68442.trackmint.data.local.projection.EntryTotals
import com.muhib68442.trackmint.data.local.projection.RecordWithTotals
import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.CategoryType
import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.Record
import com.muhib68442.trackmint.domain.model.RecordSummary
import com.muhib68442.trackmint.domain.model.RecordTotals

fun RecordEntity.toDomain(): Record = Record(
    id = id,
    name = name,
    note = note,
    colorTag = colorTag,
    createdAt = createdAt,
    updatedAt = updatedAt,
    sortOrder = sortOrder,
    isArchived = isArchived,
)

fun Record.toEntity(): RecordEntity = RecordEntity(
    id = id,
    name = name,
    note = note,
    colorTag = colorTag,
    createdAt = createdAt,
    updatedAt = updatedAt,
    sortOrder = sortOrder,
    isArchived = isArchived,
)

fun EntryEntity.toDomain(): Entry = Entry(
    id = id,
    recordId = recordId,
    name = name,
    type = type,
    amountMinor = amountMinor,
    categoryId = categoryId,
    entryDate = entryDate,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
    sortOrder = sortOrder,
)

fun Entry.toEntity(): EntryEntity = EntryEntity(
    id = id,
    recordId = recordId,
    name = name,
    type = type,
    amountMinor = amountMinor,
    categoryId = categoryId,
    entryDate = entryDate,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
    sortOrder = sortOrder,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    type = CategoryType.fromValue(type),
    colorHex = colorHex,
    iconKey = iconKey,
    isDefault = isDefault,
    sortOrder = sortOrder,
)

fun RecordWithTotals.toDomain(): RecordSummary = RecordSummary(
    id = id,
    name = name,
    note = note,
    updatedAt = updatedAt,
    depositMinor = deposits,
    expenseMinor = expenses,
)

fun EntryTotals.toDomain(): RecordTotals = RecordTotals(
    depositMinor = deposits,
    expenseMinor = expenses,
)
