package com.mvnh.feature.loans.domain.di

import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import com.mvnh.feature.loans.domain.usecase.EditSubmittedApplicationUseCase
import com.mvnh.feature.loans.domain.usecase.GetDraftsByLoanTypeUseCase
import com.mvnh.feature.loans.domain.usecase.GetEmailSuggestionsUseCase
import com.mvnh.feature.loans.domain.usecase.GetFioSuggestionsUseCase
import com.mvnh.feature.loans.domain.usecase.SaveDraftUseCase
import com.mvnh.feature.loans.domain.usecase.SubmitLoanApplicationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LoansDomainModule {

    @Provides
    @Singleton
    fun provideGetFioSuggestionsUseCase(
        repository: SuggestionsRepository
    ): GetFioSuggestionsUseCase = GetFioSuggestionsUseCase(repository)

    @Provides
    @Singleton
    fun provideGetEmailSuggestionsUseCase(
        repository: SuggestionsRepository
    ): GetEmailSuggestionsUseCase = GetEmailSuggestionsUseCase(repository)

    @Provides
    @Singleton
    fun provideSaveDraftUseCase(
        repository: LoanApplicationDraftRepository
    ): SaveDraftUseCase = SaveDraftUseCase(repository)

    @Provides
    @Singleton
    fun provideSubmitLoanApplicationUseCase(
        repository: LoanApplicationDraftRepository
    ): SubmitLoanApplicationUseCase = SubmitLoanApplicationUseCase(repository)

    @Provides
    @Singleton
    fun provideEditSubmittedApplicationUseCase(
        repository: LoanApplicationDraftRepository
    ): EditSubmittedApplicationUseCase = EditSubmittedApplicationUseCase(repository)

    @Provides
    @Singleton
    fun provideGetDraftsByLoanTypeUseCase(
        repository: LoanApplicationDraftRepository
    ): GetDraftsByLoanTypeUseCase = GetDraftsByLoanTypeUseCase(repository)
}