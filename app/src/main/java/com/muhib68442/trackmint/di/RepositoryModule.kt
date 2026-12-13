package com.muhib68442.trackmint.di

import com.muhib68442.trackmint.data.repository.CategoryRepositoryImpl
import com.muhib68442.trackmint.data.repository.EntryRepositoryImpl
import com.muhib68442.trackmint.data.repository.RecordRepositoryImpl
import com.muhib68442.trackmint.data.repository.StatisticsRepositoryImpl
import com.muhib68442.trackmint.domain.repository.CategoryRepository
import com.muhib68442.trackmint.domain.repository.EntryRepository
import com.muhib68442.trackmint.domain.repository.RecordRepository
import com.muhib68442.trackmint.domain.repository.StatisticsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRecordRepository(impl: RecordRepositoryImpl): RecordRepository

    @Binds
    @Singleton
    abstract fun bindEntryRepository(impl: EntryRepositoryImpl): EntryRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindStatisticsRepository(impl: StatisticsRepositoryImpl): StatisticsRepository
}
