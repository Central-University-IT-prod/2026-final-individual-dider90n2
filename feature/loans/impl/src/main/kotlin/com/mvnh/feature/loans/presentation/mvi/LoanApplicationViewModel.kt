package com.mvnh.feature.loans.presentation.mvi

import androidx.compose.runtime.Stable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.mvnh.core.storage.repository.AppSettingsDataSource
import com.mvnh.core.ui.mvi.PatternViewModel
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.toUiTextOrNull
import com.mvnh.feature.loans.api.model.Currency
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.domain.model.LoanApplicationStep
import com.mvnh.feature.loans.domain.repository.LoanApplicationStepsFactory
import com.mvnh.feature.loans.domain.repository.LoanOptionsProvider
import com.mvnh.feature.loans.domain.usecase.EditSubmittedApplicationUseCase
import com.mvnh.feature.loans.domain.usecase.SubmitLoanApplicationUseCase
import com.mvnh.feature.loans.domain.validation.PassportDataValidator
import com.mvnh.feature.loans.domain.validation.PersonalDataValidator
import com.mvnh.feature.loans.presentation.model.LoanApplicationDraftUiModel
import com.mvnh.feature.loans.presentation.model.toDraftUiModel
import com.mvnh.feature.loans.presentation.model.toUiModel
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Effect
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Mode
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.State
import com.mvnh.feature.loans.presentation.mvi.delegate.DraftDelegate
import com.mvnh.feature.loans.presentation.mvi.delegate.EmploymentDelegate
import com.mvnh.feature.loans.presentation.mvi.delegate.SuggestionsDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

private sealed interface LaunchMode {
    data class New(val loanOptionId: String) : LaunchMode
    data class Edit(val applicationId: String) : LaunchMode
    data class View(val applicationId: String) : LaunchMode
}

/**
 * MVI ViewModel that drives the multi-step loan-application form.
 *
 * Supports three launch modes (resolved from navigation arguments):
 * - **New** – creating a fresh application for a specific loan option.
 * - **Edit** – resuming or editing an existing draft/submitted application.
 * - **View** – displaying a read-only summary of a submitted application.
 *
 * Field-level validation is executed on every keystroke via dedicated
 * [PersonalDataValidator] / [PassportDataValidator] instances, with errors
 * propagated to the UI state as [UiText] resources.
 *
 * Heavy concerns (suggestions, employment/currency, draft persistence) are
 * delegated to [SuggestionsDelegate], [EmploymentDelegate], and [DraftDelegate].
 */
@Stable
@HiltViewModel
internal class LoanApplicationViewModel @Inject constructor(
    private val loanOptionsProvider: LoanOptionsProvider,
    private val loanApplicationStepsFactory: LoanApplicationStepsFactory,
    private val appSettings: AppSettingsDataSource,
    private val submitLoanApplicationUseCase: SubmitLoanApplicationUseCase,
    private val editSubmittedApplicationUseCase: EditSubmittedApplicationUseCase,
    private val suggestionsDelegate: SuggestionsDelegate,
    private val employmentDelegate: EmploymentDelegate,
    private val draftDelegate: DraftDelegate,
    savedStateHandle: SavedStateHandle
) : PatternViewModel<State, Intent, Effect>(
    initialState = State()
) {
    private val launchMode: LaunchMode = resolveLaunchMode(savedStateHandle)

    companion object {
        private fun resolveLaunchMode(savedStateHandle: SavedStateHandle): LaunchMode {
            // New application — comes from LoanApplicationRoute with loanOptionId
            savedStateHandle.get<String>("loanOptionId")?.let {
                return LaunchMode.New(it)
            }
            // Edit or View — both come with applicationId
            val applicationId = savedStateHandle.get<String>("applicationId")
                ?: error("No valid route parameters found in SavedStateHandle")
            val viewOnly = savedStateHandle.get<Boolean>("viewOnly") ?: false
            return if (viewOnly) {
                LaunchMode.View(applicationId)
            } else {
                LaunchMode.Edit(applicationId)
            }
        }
    }

    init {
        attachDelegates(suggestionsDelegate, employmentDelegate, draftDelegate)
        when (launchMode) {
            is LaunchMode.New -> {
                reduce { copy(mode = Mode.NEW) }
                loadLoanDataForNewApplication(launchMode.loanOptionId)
            }

            is LaunchMode.Edit -> {
                reduce { copy(mode = Mode.EDIT) }
                loadApplicationForEdit(launchMode.applicationId)
            }

            is LaunchMode.View -> {
                reduce { copy(mode = Mode.VIEW) }
                loadApplicationForView(launchMode.applicationId)
            }
        }
        checkIfShouldShowJumpingAnimation()
    }

    override suspend fun onIntent(intent: Intent) {
        when (intent) {
            is Intent.NextStep -> onNext()
            is Intent.PreviousStep -> onBack()
            is Intent.JumpingAnimationShown -> jumpingAnimationShown()
            is Intent.ToggleSummaryConfirmation -> toggleSummaryConfirmation()
            is Intent.SubmitApplication -> submitApplication()
            is Intent.FieldChanged -> handleFieldChange(intent.field)

            // Suggestions delegate
            is Intent.FmsUnitSuggestionSelected ->
                suggestionsDelegate.onFmsUnitSuggestionSelected(intent.suggestion)

            is Intent.AddressSuggestionSelected ->
                suggestionsDelegate.onAddressSuggestionSelected(intent.suggestion)

            is Intent.PropertyAddressSuggestionSelected ->
                suggestionsDelegate.onPropertyAddressSuggestionSelected(intent.suggestion)

            // Draft delegate
            is Intent.DraftSelected -> draftDelegate.onDraftSelected(intent.draft)
            is Intent.StartFromScratch -> draftDelegate.onStartFromScratch()
            is Intent.DismissDraftDialog -> draftDelegate.onDismissDraftDialog()
            is Intent.CloseApplication -> draftDelegate.onCloseApplication()
            is Intent.SaveDraft -> draftDelegate.onSaveDraft()
            is Intent.DiscardDraft -> draftDelegate.onDiscardDraft()
            is Intent.DismissSaveDraftDialog -> draftDelegate.onDismissSaveDraftDialog()
        }
    }

    private fun handleFieldChange(field: Intent.Field) {
        when (field) {
            // Calculator fields (lightweight, stay in VM)
            is Intent.Field.Amount -> onAmountChanged(field.value)
            is Intent.Field.Term -> onTermChanged(field.value)
            is Intent.Field.CarBrand -> onCarBrandChanged(field.value)

            // Fields with suggestions → SuggestionsDelegate
            is Intent.Field.FullName -> suggestionsDelegate.onFullNameChanged(field.value)
            is Intent.Field.FullNameSyncOnly -> suggestionsDelegate.onFullNameSyncOnly(field.value)
            is Intent.Field.FirstName -> suggestionsDelegate.onFirstNameChanged(field.value)
            is Intent.Field.LastName -> suggestionsDelegate.onLastNameChanged(field.value)
            is Intent.Field.MiddleName -> suggestionsDelegate.onMiddleNameChanged(field.value)
            is Intent.Field.Email -> suggestionsDelegate.onEmailChanged(field.value)
            is Intent.Field.PropertyAddress -> suggestionsDelegate.onPropertyAddressChanged(field.value)
            is Intent.Field.PassportIssuedBy -> suggestionsDelegate.onPassportIssuedByChanged(field.value)
            is Intent.Field.PassportDepartmentCode -> suggestionsDelegate.onPassportDepartmentCodeChanged(
                field.value
            )

            is Intent.Field.RegistrationAddress -> suggestionsDelegate.onRegistrationAddressChanged(
                field.value
            )

            // Simple personal/passport fields (lightweight, stay in VM)
            is Intent.Field.PhoneNumber -> onPhoneNumberChanged(field.value)
            is Intent.Field.Snils -> onSnilsChanged(field.value)
            is Intent.Field.PassportSeriesNumber -> onPassportSeriesNumberChanged(field.value)
            is Intent.Field.PassportIssueDate -> onPassportIssueDateChanged(field.value)

            // Employment fields → EmploymentDelegate
            is Intent.Field.EmployerName -> employmentDelegate.onEmployerNameChanged(field.value)
            is Intent.Field.EmployerInn -> employmentDelegate.onEmployerInnChanged(field.value)
            is Intent.Field.PersonalInn -> employmentDelegate.onPersonalInnChanged(field.value)
            is Intent.Field.MonthlyIncome -> employmentDelegate.onMonthlyIncomeChanged(field.value)
            is Intent.Field.Currency -> employmentDelegate.onCurrencyChanged(field.value)
        }
    }

    private fun loadLoanDataForNewApplication(loanOptionId: String) {
        viewModelScope.launch {
            val result = runCatching { loanOptionsProvider.getLoanOptionById(loanOptionId) }

            result.onSuccess { option ->
                if (option == null) return@launch

                val uiModel = option.toUiModel()
                val defaultCurrency = Currency.RUB
                reduce {
                    copy(
                        loanOption = uiModel,
                        calculatorState = calculatorState.copy(
                            amount = uiModel.minAmount.toString(),
                            termInMonths = if (uiModel.type == LoanType.CARD) null else uiModel.minLoanTermMonths,
                            currencySymbol = defaultCurrency.symbol
                        )
                    )
                }

                loadSteps(option.type)
                draftDelegate.loadDraftsForLoanType(option.type.name)
                draftDelegate.captureBaseline()
            }
        }
    }

    private fun loadApplicationForEdit(applicationId: String) {
        viewModelScope.launch {
            editSubmittedApplicationUseCase(applicationId)
                .onSuccess { draftEntity ->
                    draftDelegate.activeDraftId = draftEntity.id
                    val draftUi = draftEntity.toDraftUiModel()
                    loadLoanOptionAndPopulateForm(
                        draftEntity.loanOptionId,
                        draftEntity.loanType,
                        draftUi
                    )
                }
                .onFailure { error ->
                    reduce {
                        copy(
                            submitErrorMessage = UiText.Raw(
                                error.localizedMessage ?: "Failed to load application"
                            )
                        )
                    }
                }
        }
    }

    private fun loadApplicationForView(applicationId: String) {
        viewModelScope.launch {
            val draftUi = draftDelegate.loadExistingApplication(applicationId)
            if (draftUi != null) {
                loadLoanOptionAndPopulateForm(draftUi.loanOptionId, draftUi.loanType, draftUi)
            } else {
                reduce {
                    copy(submitErrorMessage = UiText.Raw("Application not found"))
                }
            }
        }
    }

    private suspend fun loadLoanOptionAndPopulateForm(
        loanOptionId: String,
        loanType: String,
        draft: LoanApplicationDraftUiModel
    ) {

        val option = runCatching {
            loanOptionsProvider.getLoanOptionById(loanOptionId)
                ?: loanOptionsProvider.getLoanOptionByType(loanType)
        }.getOrNull()

        if (option != null) {
            val uiModel = option.toUiModel()
            val defaultCurrency = Currency.RUB
            reduce {
                copy(
                    loanOption = uiModel,
                    calculatorState = calculatorState.copy(
                        currencySymbol = defaultCurrency.symbol
                    )
                )
            }
            loadSteps(option.type)
        }

        // Populate form from draft
        draftDelegate.onDraftSelected(draft)
        draftDelegate.captureBaseline()

        val steps = state.value.steps
        val mode = state.value.mode

        when (mode) {
            // For view mode, jump to summary
            Mode.VIEW -> {
                if (steps.isNotEmpty()) {
                    reduce { copy(currentStepIndex = steps.lastIndex) }
                }
            }
            // For edit mode, skip the static Product Info step
            Mode.EDIT -> {
                if (steps.size > 1) {
                    val firstEditableIndex = steps.indexOfFirst {
                        it != LoanApplicationStep.PRODUCT_INFO
                    }.coerceAtLeast(0)
                    reduce { copy(currentStepIndex = firstEditableIndex) }
                }
            }
            Mode.NEW -> { /* stay on step 0 */ }
        }
    }

    private suspend fun loadSteps(type: LoanType) {
        runCatching {
            loanApplicationStepsFactory.getStepsByType(type)
        }.onSuccess { stepsList ->
            reduce { copy(steps = stepsList) }
        }
    }

    private fun checkIfShouldShowJumpingAnimation() {
        viewModelScope.launch {
            val hasSeenAnimation = appSettings.appState
                .map { it.hasSeenJumpingAnimation }
                .first()

            if (!hasSeenAnimation) {
                reduce { copy(shouldShowJumpingAnimation = true) }
            }
        }
    }

    private fun onNext() {
        viewModelScope.launch {
            val currentIndex = state.value.currentStepIndex
            val steps = state.value.steps

            if (currentIndex < steps.lastIndex) {
                reduce { copy(currentStepIndex = currentIndex + 1) }
            } else {
                submitApplication()
            }
        }
    }

    private fun onBack() {
        val currentIndex = state.value.currentStepIndex
        if (state.value.mode == Mode.VIEW) {
            viewModelScope.launch { sendEffect(Effect.NavigateBack) }
            return
        }
        if (currentIndex > 0) {
            reduce { copy(currentStepIndex = currentIndex - 1) }
        } else {
            draftDelegate.onCloseApplication()
        }
    }

    private suspend fun submitApplication() {
        if (state.value.isSubmitting) return

        reduce { copy(isSubmitting = true, submitErrorMessage = null) }

        val currentDraftId = draftDelegate.activeDraftId

        val saveResult = draftDelegate.saveDraftSuspend()
        if (saveResult.isFailure) {
            val error = saveResult.exceptionOrNull()
            reduce {
                copy(
                    isSubmitting = false,
                    submitErrorMessage = UiText.Raw(error?.localizedMessage ?: "Unknown error")
                )
            }
            return
        }

        submitLoanApplicationUseCase(currentDraftId)
            .onSuccess {
                reduce { copy(isSubmitting = false) }
                sendEffect(Effect.ApplicationSubmitted)
            }
            .onFailure { error ->
                reduce {
                    copy(
                        isSubmitting = false,
                        submitErrorMessage = UiText.Raw(error.localizedMessage ?: "Unknown error")
                    )
                }
            }
    }

    private fun jumpingAnimationShown() {
        viewModelScope.launch {
            appSettings.setHasSeenJumpingAnimation(true)
            reduce { copy(shouldShowJumpingAnimation = false) }
        }
    }

    private fun toggleSummaryConfirmation() {
        reduce { copy(isSummaryConfirmed = !isSummaryConfirmed) }
    }

    private fun onAmountChanged(newAmount: String) {
        val loanOption = state.value.loanOption
        val sanitized = newAmount.replace(" ", "")

        if (sanitized.isNotEmpty() && !sanitized.all { it.isDigit() }) return

        val parsed = sanitized.toIntOrNull() ?: run {
            if (sanitized.isEmpty()) 0 else return
        }

        when {
            parsed < loanOption.minAmount ->
                reduce { copy(calculatorState = calculatorState.copy(amount = sanitized)) }

            parsed > loanOption.maxAmount ->
                reduce { copy(calculatorState = calculatorState.copy(amount = loanOption.maxAmount.toString())) }

            else ->
                reduce { copy(calculatorState = calculatorState.copy(amount = sanitized)) }
        }
    }

    private fun onTermChanged(termInMonths: Int) {
        reduce { copy(calculatorState = calculatorState.copy(termInMonths = termInMonths)) }
    }

    private fun onCarBrandChanged(value: String) {
        reduce { copy(calculatorState = calculatorState.copy(selectedCarBrand = value)) }
    }

    private fun onSnilsChanged(snils: String) {
        val error = PersonalDataValidator.validateSnils(snils).toUiTextOrNull()
        reduce {
            copy(
                personalDataState = personalDataState.copy(
                    snils = snils,
                    snilsError = error
                )
            )
        }
    }

    private fun onPhoneNumberChanged(newPhoneNumber: String) {
        val sanitized = newPhoneNumber.filter { it.isDigit() }.take(10)
        val error = PersonalDataValidator.validatePhone(sanitized).toUiTextOrNull()
        reduce {
            copy(
                personalDataState = personalDataState.copy(
                    phoneNumber = sanitized,
                    phoneError = error
                )
            )
        }
    }

    private fun onPassportSeriesNumberChanged(value: String) {
        val error = PassportDataValidator.validateSeriesNumber(value).toUiTextOrNull()
        reduce {
            copy(
                passportDataState = passportDataState.copy(
                    passportSeriesNumber = value,
                    passportSeriesNumberError = error
                )
            )
        }
    }

    private fun onPassportIssueDateChanged(value: String) {
        val error = PassportDataValidator.validateIssueDate(value).toUiTextOrNull()
        reduce {
            copy(
                passportDataState = passportDataState.copy(
                    issueDate = value,
                    issueDateError = error
                )
            )
        }
    }
}
