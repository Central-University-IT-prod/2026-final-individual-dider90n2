package com.mvnh.feature.loans.presentation.mvi

import androidx.compose.runtime.Immutable
import com.mvnh.core.common.util.calculateAnnuityPayment
import com.mvnh.core.ui.mvi.UiState
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.domain.model.LoanApplicationStep
import com.mvnh.feature.loans.presentation.model.AddressUiModel
import com.mvnh.feature.loans.presentation.model.EmailSuggestionUiModel
import com.mvnh.feature.loans.presentation.model.FioSuggestionUiModel
import com.mvnh.feature.loans.presentation.model.FmsUnitUiModel
import com.mvnh.feature.loans.presentation.model.LoanApplicationDraftUiModel
import com.mvnh.feature.loans.presentation.model.LoanUiModel
import com.mvnh.feature.loans.presentation.model.PartyUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

internal object LoanApplicationContract {

    @Immutable
    data class CalculatorState(
        val currencySymbol: String = "",
        val amount: String = "",
        val termInMonths: Int? = null,
        val propertyAddress: String = "",
        val propertyAddressSuggestions: ImmutableList<AddressUiModel> = persistentListOf(),
        val isLoadingPropertyAddressSuggestions: Boolean = false,
        val selectedCarBrand: String = ""
    ) {
        val amountAsInt: Int
            get() = amount.replace(" ", "").toIntOrNull() ?: 0

        fun calculateMonthlyPayment(interestRate: Double?): Double {
            return if (interestRate != null && termInMonths != null) {
                calculateAnnuityPayment(
                    amount = amountAsInt.toDouble(),
                    interestRate = interestRate,
                    months = termInMonths
                )
            } else {
                0.0
            }
        }
    }

    @Immutable
    data class PersonalDataState(
        val fullName: String = "",
        val firstName: String = "",
        val lastName: String = "",
        val middleName: String = "",
        val phoneNumber: String = "",
        val email: String = "",
        val snils: String = "",
        val fioSuggestions: ImmutableList<FioSuggestionUiModel> = persistentListOf(),
        val emailSuggestions: ImmutableList<EmailSuggestionUiModel> = persistentListOf(),
        val isLoadingFioSuggestions: Boolean = false,
        val isLoadingLastNameSuggestions: Boolean = false,
        val isLoadingFirstNameSuggestions: Boolean = false,
        val isLoadingMiddleNameSuggestions: Boolean = false,
        val isLoadingEmailSuggestions: Boolean = false,
        val phoneError: UiText? = null,
        val emailError: UiText? = null,
        val snilsError: UiText? = null
    ) {
        val isValid: Boolean
            get() = firstName.isNotBlank() &&
                    lastName.isNotBlank() &&
                    phoneNumber.length == 10 &&
                    email.isNotBlank() && phoneError == null &&
                    emailError == null &&
                    snilsError == null &&
                    snils.length == 11
    }

    @Immutable
    data class PassportDataState(
        val passportSeriesNumber: String = "",
        val issuedBy: String = "",
        val issueDate: String = "",
        val departmentCode: String = "",
        val registrationAddress: String = "",
        val fmsUnitSuggestions: ImmutableList<FmsUnitUiModel> = persistentListOf(),
        val addressSuggestions: ImmutableList<AddressUiModel> = persistentListOf(),
        val isLoadingFmsUnitSuggestions: Boolean = false,
        val isLoadingAddressSuggestions: Boolean = false,
        val passportSeriesNumberError: UiText? = null,
        val departmentCodeError: UiText? = null,
        val issueDateError: UiText? = null
    ) {
        val isValid: Boolean
            get() = passportSeriesNumber.length == 10 &&
                    issuedBy.isNotBlank() &&
                    issueDate.length == 8 && issueDateError == null &&
                    departmentCode.length == 6 &&
                    registrationAddress.isNotBlank() &&
                    passportSeriesNumberError == null &&
                    departmentCodeError == null
    }

    @Immutable
    data class EmploymentDataState(
        val employerName: String = "",
        val employerInn: String = "",
        val personalInn: String = "",
        val monthlyIncome: String = "",
        val selectedCurrency: String = "RUB",
        val incomeInRub: Double? = null,
        val foundParty: PartyUiModel? = null,
        val isLoadingParty: Boolean = false,
        val isConvertingCurrency: Boolean = false,
        val employerInnError: UiText? = null,
        val personalInnError: UiText? = null
    ) {
        val isMonthlyIncomeValid: Boolean
            get() = monthlyIncome.isNotBlank() &&
                    monthlyIncome.replace(" ", "").toDoubleOrNull()?.let { it > 0 } == true

        val isValid: Boolean
            get() = employerName.isNotBlank() &&
                    (employerInn.length == 10 || employerInn.length == 12) &&
                    personalInn.length == 12 &&
                    isMonthlyIncomeValid &&
                    employerInnError == null &&
                    personalInnError == null
    }

    enum class Mode { NEW, EDIT, VIEW }

    @Immutable
    data class State(
        val mode: Mode = Mode.NEW,
        val loanOption: LoanUiModel = LoanUiModel.Empty,
        val steps: ImmutableList<LoanApplicationStep> = persistentListOf(),
        val currentStepIndex: Int = 0,
        val calculatorState: CalculatorState = CalculatorState(),
        val personalDataState: PersonalDataState = PersonalDataState(),
        val passportDataState: PassportDataState = PassportDataState(),
        val employmentDataState: EmploymentDataState = EmploymentDataState(),
        val shouldShowJumpingAnimation: Boolean = false,
        val isSummaryConfirmed: Boolean = false,
        val isSubmitting: Boolean = false,
        val submitErrorMessage: UiText? = null,
        val showDraftDialog: Boolean = false,
        val showSaveDraftDialog: Boolean = false,
        val drafts: ImmutableList<LoanApplicationDraftUiModel> = persistentListOf(),
        val baselineSnapshot: DataSnapshot = DataSnapshot()
    ) : UiState {

        @Immutable
        data class DataSnapshot(
            val calculatorState: CalculatorState = CalculatorState(),
            val personalDataState: PersonalDataState = PersonalDataState(),
            val passportDataState: PassportDataState = PassportDataState(),
            val employmentDataState: EmploymentDataState = EmploymentDataState()
        )

        val isStepsLoaded: Boolean
            get() = steps.isNotEmpty()

        val currentStep: LoanApplicationStep?
            get() = steps.getOrNull(currentStepIndex)

        val isFirstStep: Boolean
            get() = currentStepIndex == 0

        val hasUnsavedChanges: Boolean
            get() {
                val baseline = baselineSnapshot
                return calculatorState != baseline.calculatorState.copy(
                    propertyAddressSuggestions = calculatorState.propertyAddressSuggestions,
                    isLoadingPropertyAddressSuggestions = calculatorState.isLoadingPropertyAddressSuggestions
                ) ||
                        personalDataState != baseline.personalDataState.copy(
                    fioSuggestions = personalDataState.fioSuggestions,
                    emailSuggestions = personalDataState.emailSuggestions,
                    isLoadingFioSuggestions = personalDataState.isLoadingFioSuggestions,
                    isLoadingLastNameSuggestions = personalDataState.isLoadingLastNameSuggestions,
                    isLoadingFirstNameSuggestions = personalDataState.isLoadingFirstNameSuggestions,
                    isLoadingMiddleNameSuggestions = personalDataState.isLoadingMiddleNameSuggestions,
                    isLoadingEmailSuggestions = personalDataState.isLoadingEmailSuggestions
                ) ||
                        passportDataState != baseline.passportDataState.copy(
                    fmsUnitSuggestions = passportDataState.fmsUnitSuggestions,
                    addressSuggestions = passportDataState.addressSuggestions,
                    isLoadingFmsUnitSuggestions = passportDataState.isLoadingFmsUnitSuggestions,
                    isLoadingAddressSuggestions = passportDataState.isLoadingAddressSuggestions
                ) ||
                        employmentDataState != baseline.employmentDataState.copy(
                    foundParty = employmentDataState.foundParty,
                    isLoadingParty = employmentDataState.isLoadingParty,
                    isConvertingCurrency = employmentDataState.isConvertingCurrency,
                    incomeInRub = employmentDataState.incomeInRub
                )
            }

        val shouldShowApplyButton: Boolean
            get() = isStepsLoaded && currentStepIndex == steps.lastIndex

        val isContinueButtonDisabled: Boolean
            get() {
                val step = currentStep ?: return true
                return when (step) {
                    LoanApplicationStep.LOAN_PARAMS -> {
                        val parsedAmount = calculatorState.amountAsInt
                        parsedAmount <= 0 ||
                                parsedAmount < loanOption.minAmount ||
                                parsedAmount > loanOption.maxAmount

                        when (loanOption.type) {
                            LoanType.CAR -> calculatorState.selectedCarBrand.isBlank()
                            LoanType.MORTGAGE -> calculatorState.propertyAddress.isBlank()
                            else -> false
                        }
                    }

                    LoanApplicationStep.PERSONAL_DATA -> {
                        !personalDataState.isValid
                    }

                    LoanApplicationStep.PASSPORT -> {
                        !passportDataState.isValid
                    }

                    LoanApplicationStep.EMPLOYMENT -> {
                        !employmentDataState.isValid
                    }

                    LoanApplicationStep.SUMMARY -> {
                        !isSummaryConfirmed
                    }

                    else -> {
                        false
                    }
                }
            }
    }

    sealed interface Intent {
        data object NextStep : Intent
        data object PreviousStep : Intent
        data object JumpingAnimationShown : Intent
        data object ToggleSummaryConfirmation : Intent
        data object SubmitApplication : Intent

        data class FieldChanged(val field: Field) : Intent

        sealed interface Field {
            // Calculator fields
            data class Amount(val value: String) : Field
            data class Term(val value: Int) : Field
            data class PropertyAddress(val value: String) : Field
            data class CarBrand(val value: String) : Field

            // Personal data fields
            data class FullName(val value: String) : Field
            data class FullNameSyncOnly(val value: String) : Field
            data class FirstName(val value: String) : Field
            data class LastName(val value: String) : Field
            data class MiddleName(val value: String) : Field
            data class PhoneNumber(val value: String) : Field
            data class Email(val value: String) : Field
            data class Snils(val value: String) : Field

            // Passport data fields
            data class PassportSeriesNumber(val value: String) : Field
            data class PassportIssuedBy(val value: String) : Field
            data class PassportIssueDate(val value: String) : Field
            data class PassportDepartmentCode(val value: String) : Field
            data class RegistrationAddress(val value: String) : Field

            // Employment data fields
            data class EmployerName(val value: String) : Field
            data class EmployerInn(val value: String) : Field
            data class PersonalInn(val value: String) : Field
            data class MonthlyIncome(val value: String) : Field
            data class Currency(val value: String) : Field
        }

        // Suggestion selections
        data class FmsUnitSuggestionSelected(val suggestion: FmsUnitUiModel) : Intent
        data class AddressSuggestionSelected(val suggestion: AddressUiModel) : Intent
        data class PropertyAddressSuggestionSelected(val suggestion: AddressUiModel) : Intent

        // Draft dialog (restore previous drafts)
        data class DraftSelected(val draft: LoanApplicationDraftUiModel) : Intent
        data object StartFromScratch : Intent
        data object DismissDraftDialog : Intent

        // Close / save draft dialog
        data object CloseApplication : Intent
        data object SaveDraft : Intent
        data object DiscardDraft : Intent
        data object DismissSaveDraftDialog : Intent
    }

    sealed interface Effect {
        data object ApplicationSubmitted : Effect
        data object NavigateBack : Effect
        data class SubmitError(val message: UiText) : Effect
    }
}
