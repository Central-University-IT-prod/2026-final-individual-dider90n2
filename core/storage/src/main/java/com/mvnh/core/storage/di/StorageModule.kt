package com.mvnh.core.storage.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.mvnh.core.storage.local.AppDatabase
import com.mvnh.core.storage.local.dao.LoanApplicationDraftDao
import com.mvnh.core.storage.repository.AppSettingsDataSource
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val DATASTORE_NAME = "loanhub_prefs"
private const val DATABASE_NAME = "loanhub.db"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = DATASTORE_NAME)

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): AppSettingsDataSource = AppSettingsDataSource(context.dataStore)

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        DATABASE_NAME
    ).addMigrations(AppDatabase.MIGRATION_1_2)
        .build()

    @Provides
    @Singleton
    fun provideLoanApplicationDraftDao(
        database: AppDatabase
    ): LoanApplicationDraftDao = database.loanApplicationDraftDao()

    @Provides
    @Singleton
    fun provideLoanApplicationDraftRepository(
        dao: LoanApplicationDraftDao
    ): LoanApplicationDraftRepository = LoanApplicationDraftRepository(dao)
}