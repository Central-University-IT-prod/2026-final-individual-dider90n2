package com.mvnh.feature.applications.presentation.di

import com.mvnh.feature.applications.presentation.navigation.ApplicationsNavigationDefinition
import com.mvnh.core.navigation.NavigationDefinition
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object ApplicationsNavigationModule {

    @Provides
    @IntoSet
    fun provideApplicationsNavDefinition(): NavigationDefinition = ApplicationsNavigationDefinition()
}