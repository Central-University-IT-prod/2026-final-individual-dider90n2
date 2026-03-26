package com.mvnh.feature.loans.presentation.mvi.delegate

import com.mvnh.core.storage.local.entity.ApplicationStatus
import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import com.mvnh.core.ui.mvi.ViewModelDelegate
import com.mvnh.feature.loans.domain.model.LoanApplicationStep
import com.mvnh.feature.loans.domain.usecase.GetDraftsByLoanTypeUseCase
import com.mvnh.feature.loans.domain.usecase.SaveDraftUseCase
import com.mvnh.feature.loans.presentation.model.LoanApplicationDraftUiModel
import com.mvnh.feature.loans.presentation.model.toDraftUiModel
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Effect
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.State
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.launch
import javax.inject.Inject

internal class DraftDelegate @Inject constructor(
    private val saveDraftUseCase: SaveDraftUseCase,
    private val getDraftsByLoanTypeUseCase: GetDraftsByLoanTypeUseCase,
    private val draftRepository: LoanApplicationDraftRepository
) : ViewModelDelegate<State, Effect>() {

    var activeDraftId: String = java.util.UUID.randomUUID().toString()

    fun loadDraftsForLoanType(loanType: String) {
        scope.launch {
            getDraftsByLoanTypeUseCase(loanType)
                .onSuccess { drafts ->
                    val filteredDrafts = drafts
                        .filter { it.id != activeDraftId && it.amount.isNotBlank() }
                        .map { it.toDraftUiModel() }
                    if (filteredDrafts.isNotEmpty()) {
                        reduce {
                            copy(
                                drafts = filteredDrafts.toPersistentList(),
                                showDraftDialog = true
                            )
                        }
                    }
                }
        }
    }

    fun onDraftSelected(draft: LoanApplicationDraftUiModel) {
        activeDraftId = draft.id
        val steps = currentState.steps
        val skipToIndex = if (steps.size > 1) {
            steps.indexOfFirst {
                it != LoanApplicationStep.PRODUCT_INFO
            }.coerceAtLeast(0)
        } else 0
        reduce {
            copy(
                showDraftDialog = false,
                currentStepIndex = skipToIndex,
                calculatorState = calculatorState.copy(
                    amount = draft.amount,
                    termInMonths = draft.termInMonths,
                    propertyAddress = draft.propertyAddress,
                    selectedCarBrand = draft.selectedCarBrand
                ),
                personalDataState = LoanApplicationContract.PersonalDataState(
                    fullName = listOf(draft.lastName, draft.firstName, draft.middleName)
                        .filter { it.isNotBlank() }.joinToString(" "),
                    firstName = draft.firstName,
                    lastName = draft.lastName,
                    middleName = draft.middleName,
                    phoneNumber = draft.phoneNumber,
                    email = draft.email,
                    snils = draft.snils
                ),
                passportDataState = LoanApplicationContract.PassportDataState(
                    passportSeriesNumber = draft.passportSeriesNumber,
                    issuedBy = draft.passportIssuedBy,
                    issueDate = draft.passportIssueDate,
                    departmentCode = draft.passportDepartmentCode,
                    registrationAddress = draft.registrationAddress
                ),
                employmentDataState = LoanApplicationContract.EmploymentDataState(
                    employerName = draft.employerName,
                    employerInn = draft.employerInn,
                    personalInn = draft.personalInn,
                    monthlyIncome = draft.monthlyIncome,
                    selectedCurrency = draft.selectedCurrency
                )
            )
        }
        captureBaseline()
    }

    fun onStartFromScratch() {
        reduce { copy(showDraftDialog = false) }
    }

    fun onDismissDraftDialog() {
        reduce { copy(showDraftDialog = false) }
    }

    fun onCloseApplication() {
        if (currentState.hasUnsavedChanges) {
            reduce { copy(showSaveDraftDialog = true) }
        } else {
            scope.launch { sendEffect(Effect.NavigateBack) }
        }
    }

    fun onSaveDraft() {
        saveDraft()
        reduce { copy(showSaveDraftDialog = false) }
        scope.launch { sendEffect(Effect.NavigateBack) }
    }

    fun onDiscardDraft() {
        reduce { copy(showSaveDraftDialog = false) }
        scope.launch { sendEffect(Effect.NavigateBack) }
    }

    fun onDismissSaveDraftDialog() {
        reduce { copy(showSaveDraftDialog = false) }
    }

    fun captureBaseline() {
        reduce {
            copy(
                baselineSnapshot = State.DataSnapshot(
                    calculatorState = calculatorState,
                    personalDataState = personalDataState,
                    passportDataState = passportDataState,
                    employmentDataState = employmentDataState
                )
            )
        }
    }

    fun saveDraft() {
        scope.launch {
            runCatching { saveDraftUseCase(buildDraftEntity()) }
        }
    }

    suspend fun saveDraftSuspend(): Result<Unit> {
        return runCatching { saveDraftUseCase(buildDraftEntity()) }
    }

    suspend fun loadExistingApplication(applicationId: String): LoanApplicationDraftUiModel? {
        return draftRepository.getApplicationByIdOnce(applicationId)?.toDraftUiModel()
    }

    fun buildDraftEntity(id: String = activeDraftId): LoanApplicationEntity {
        val s = currentState
        val calc = s.calculatorState
        val personal = s.personalDataState
        val passport = s.passportDataState
        val employment = s.employmentDataState
        return LoanApplicationEntity(
            id = id,
            status = ApplicationStatus.DRAFT,
            loanOptionId = s.loanOption.id,
            loanType = s.loanOption.type.name,
            amount = calc.amount,
            termInMonths = calc.termInMonths,
            propertyAddress = calc.propertyAddress,
            selectedCarBrand = calc.selectedCarBrand,
            firstName = personal.firstName,
            lastName = personal.lastName,
            middleName = personal.middleName,
            phoneNumber = personal.phoneNumber,
            email = personal.email,
            snils = personal.snils,
            passportSeriesNumber = passport.passportSeriesNumber,
            passportIssuedBy = passport.issuedBy,
            passportIssueDate = passport.issueDate,
            passportDepartmentCode = passport.departmentCode,
            registrationAddress = passport.registrationAddress,
            employerName = employment.employerName,
            employerInn = employment.employerInn,
            personalInn = employment.personalInn,
            monthlyIncome = employment.monthlyIncome,
            selectedCurrency = employment.selectedCurrency
        )
    }
}
