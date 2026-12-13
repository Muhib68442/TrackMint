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

    override suspend fun add(name: String, type: CategoryType): Long = db.withTransaction {
        val normalized = CategoryRules.normalizeName(name)
        val existing = categoryDao.getAll().map { it.name }
        CategoryRules.validateName(normalized, existing)?.let {
            throw IllegalArgumentException(it)
        }
        categoryDao.insert(
            CategoryEntity(
                name = normalized,
                type = type.value,
                isDefault = false,
            ),
        )
    }

    override suspend fun update(id: Long, name: String, type: CategoryType) =
        db.withTransaction {
            val current = categoryDao.getById(id)
                ?: throw IllegalArgumentException("Category $id does not exist")
            val normalized = CategoryRules.normalizeName(name)
            val existing = categoryDao.getAll().map { it.name }
            CategoryRules.validateName(normalized, existing, ignoredName = current.name)?.let {
                throw IllegalArgumentException(it)
            }
            categoryDao.update(current.copy(name = normalized, type = type.value))
        }

    override suspend fun delete(id: Long) {
        // The entry foreign key uses SET_NULL, so entries become uncategorised.
        categoryDao.deleteById(id)
    }
}
