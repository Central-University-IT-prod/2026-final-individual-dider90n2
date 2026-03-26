package com.mvnh.feature.loans.presentation.di

import com.mvnh.feature.loans.presentation.navigation.LoansNavigationDefinition
import com.mvnh.core.navigation.NavigationDefinition
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object LoansNavigationModule {

    @Provides
    @IntoSet
    fun provideLoansNavDefinition(): NavigationDefinition = LoansNavigationDefinition()
}