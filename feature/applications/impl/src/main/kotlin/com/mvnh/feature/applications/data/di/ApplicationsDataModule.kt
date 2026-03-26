package com.mvnh.feature.applications.data.di

import com.mvnh.feature.applications.data.repository.ApplicationsRepositoryImpl
import com.mvnh.feature.applications.domain.repository.ApplicationsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ApplicationsDataModule {

    @Binds
    @Singleton
    abstract fun bindApplicationsRepository(
        impl: ApplicationsRepositoryImpl
    ): ApplicationsRepository
}