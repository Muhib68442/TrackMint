package com.muhib68442.trackmint.data.repository

import androidx.room.withTransaction
import com.muhib68442.trackmint.core.category.CategoryRules
import com.muhib68442.trackmint.data.local.TrackMintDatabase
import com.muhib68442.trackmint.data.local.dao.CategoryDao
import com.muhib68442.trackmint.data.local.entity.CategoryEntity
import com.muhib68442.trackmint.data.mapper.toDomain
import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.CategoryType
import com.muhib68442.trackmint.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val db: TrackMintDatabase,
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    override fun observeAll(): Flow<List<Category>> =
        categoryDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun add(name: String, type: CategoryType, position: Int?): Long =
        db.withTransaction {
            val normalized = CategoryRules.normalizeName(name)
            val existing = categoryDao.getAll()
            CategoryRules.validateName(normalized, existing.map { it.name })?.let {
                throw IllegalArgumentException(it)
            }

            val target = (position ?: existing.size).coerceIn(0, existing.size)
            existing.forEach { row ->
                if (row.sortOrder >= target) {
                    categoryDao.update(row.copy(sortOrder = row.sortOrder + 1))
                }
            }
            val id = categoryDao.insert(
                CategoryEntity(
                    name = normalized,
                    type = type.value,
                    isDefault = false,
                    sortOrder = target,
                ),
            )
            persistOrder(categoryDao.getAll())
            id
        }

    override suspend fun update(
        id: Long,
        name: String,
        type: CategoryType,
        position: Int?,
    ) = db.withTransaction {
        val current = categoryDao.getById(id)
            ?: throw IllegalArgumentException("Category $id does not exist")
        val normalized = CategoryRules.normalizeName(name)
        val existing = categoryDao.getAll()
        CategoryRules.validateName(normalized, existing.map { it.name }, ignoredName = current.name)?.let {
            throw IllegalArgumentException(it)
        }
        categoryDao.update(current.copy(name = normalized, type = type.value))

        if (position != null) {
            val ordered = categoryDao.getAll()
                .filterNot { it.id == id }
                .toMutableList()
            val target = position.coerceIn(0, ordered.size)
            ordered.add(target, current.copy(name = normalized, type = type.value))
            persistOrder(ordered)
        }
    }

    override suspend fun move(id: Long, offset: Int) = db.withTransaction {
        if (offset == 0) return@withTransaction
        val ordered = categoryDao.getAll().toMutableList()
        val from = ordered.indexOfFirst { it.id == id }
        if (from < 0) return@withTransaction
        val to = (from + offset).coerceIn(0, ordered.lastIndex)
        if (to == from) return@withTransaction
        ordered.add(to, ordered.removeAt(from))
        persistOrder(ordered)
    }

    override suspend fun delete(id: Long) = db.withTransaction {
        // The entry foreign key uses SET_NULL, so entries become uncategorised.
        categoryDao.deleteById(id)
        persistOrder(categoryDao.getAll())
    }

    /** Rewrites [ordered] into a contiguous 0..n-1 sequence, skipping unchanged rows. */
    private suspend fun persistOrder(ordered: List<CategoryEntity>) {
        ordered.forEachIndexed { index, row ->
            if (row.sortOrder != index) {
                categoryDao.update(row.copy(sortOrder = index))
            }
        }
    }
}
