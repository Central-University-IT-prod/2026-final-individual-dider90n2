package com.mvnh.feature.loans.data.di

import com.mvnh.feature.loans.data.repository.StaticLoanApplicationStepsFactory
import com.mvnh.feature.loans.data.repository.StaticLoanOptionsProvider
import com.mvnh.feature.loans.domain.repository.LoanApplicationStepsFactory
import com.mvnh.feature.loans.domain.repository.LoanOptionsProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class LoansDataModule {

    @Binds
    @Singleton
    abstract fun bindLoanOptionsProvider(
        impl: StaticLoanOptionsProvider
    ): LoanOptionsProvider

    @Binds
    @Singleton
    abstract fun bindLoanApplicationStepsFactory(
        impl: StaticLoanApplicationStepsFactory
    ): LoanApplicationStepsFactory
}