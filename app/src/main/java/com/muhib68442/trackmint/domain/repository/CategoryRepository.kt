package com.muhib68442.trackmint.domain.repository

import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<Category>>

    suspend fun add(name: String, type: CategoryType): Long

    suspend fun update(id: Long, name: String, type: CategoryType)

    /** Deletes the category; entries keep existing and become uncategorised. */
    suspend fun delete(id: Long)
}
