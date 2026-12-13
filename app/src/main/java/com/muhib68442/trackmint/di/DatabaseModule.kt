package com.muhib68442.trackmint.di

import android.content.Context
import androidx.room.Room
import com.muhib68442.trackmint.data.local.MIGRATION_1_2
import com.muhib68442.trackmint.data.local.SeedCallback
import com.muhib68442.trackmint.data.local.TrackMintDatabase
import com.muhib68442.trackmint.data.local.dao.AppMetaDao
import com.muhib68442.trackmint.data.local.dao.CategoryDao
import com.muhib68442.trackmint.data.local.dao.EntryDao
import com.muhib68442.trackmint.data.local.dao.RecordDao
import com.muhib68442.trackmint.data.local.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TrackMintDatabase =
        Room.databaseBuilder(context, TrackMintDatabase::class.java, TrackMintDatabase.NAME)
            .addMigrations(MIGRATION_1_2)
            .addCallback(SeedCallback)
            .build()

    @Provides
    fun provideRecordDao(db: TrackMintDatabase): RecordDao = db.recordDao()

    @Provides
    fun provideEntryDao(db: TrackMintDatabase): EntryDao = db.entryDao()

    @Provides
    fun provideCategoryDao(db: TrackMintDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideStatsDao(db: TrackMintDatabase): StatsDao = db.statsDao()

    @Provides
    fun provideAppMetaDao(db: TrackMintDatabase): AppMetaDao = db.appMetaDao()
}
