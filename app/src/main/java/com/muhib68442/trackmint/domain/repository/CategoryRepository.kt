package com.muhib68442.trackmint.domain.repository

import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<Category>>

    /**
     * Adds a category at [position] in the global order (0-based). When null,
     * the category is appended to the end.
     */
    suspend fun add(name: String, type: CategoryType, position: Int? = null): Long

    /**
     * Updates a category, optionally moving it to [position] (0-based). When
     * null, the category keeps its current place in the order.
     */
    suspend fun update(id: Long, name: String, type: CategoryType, position: Int? = null)

    /** Moves a category by [offset] places (-1 = up, +1 = down) in the global order. */
    suspend fun move(id: Long, offset: Int)

    /** Deletes the category; entries keep existing and become uncategorised. */
    suspend fun delete(id: Long)
}
