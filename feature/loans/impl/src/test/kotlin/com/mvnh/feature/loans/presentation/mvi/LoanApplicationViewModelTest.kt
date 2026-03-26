package com.mvnh.feature.loans.presentation.mvi

import androidx.lifecycle.SavedStateHandle
import com.mvnh.core.storage.repository.AppSettingsDataSource
import com.mvnh.core.storage.repository.AppState
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.domain.model.LoanApplicationStep
import com.mvnh.feature.loans.domain.model.LoanOption
import com.mvnh.feature.loans.domain.repository.LoanApplicationStepsFactory
import com.mvnh.feature.loans.domain.repository.LoanOptionsProvider
import com.mvnh.feature.loans.domain.usecase.EditSubmittedApplicationUseCase
import com.mvnh.feature.loans.domain.usecase.SubmitLoanApplicationUseCase
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent
import com.mvnh.feature.loans.presentation.mvi.delegate.DraftDelegate
import com.mvnh.feature.loans.presentation.mvi.delegate.EmploymentDelegate
import com.mvnh.feature.loans.presentation.mvi.delegate.SuggestionsDelegate
import com.mvnh.feature.loans.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoanApplicationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: LoanApplicationViewModel

    private val loanOptionsProvider: LoanOptionsProvider = mockk()
    private val stepsFactory: LoanApplicationStepsFactory = mockk()
    private val appSettings: AppSettingsDataSource = mockk(relaxed = true)
    private val submitUseCase: SubmitLoanApplicationUseCase = mockk()
    private val editUseCase: EditSubmittedApplicationUseCase = mockk()
    private val suggestionsDelegate: SuggestionsDelegate = mockk(relaxed = true)
    private val employmentDelegate: EmploymentDelegate = mockk(relaxed = true)
    private val draftDelegate: DraftDelegate = mockk(relaxed = true)

    private val testLoanOption = LoanOption.StandardLoan(
        id = "test-option",
        type = LoanType.CASH,
        minAmount = 10_000,
        maxAmount = 5_000_000,
        minInterestRate = 10.0,
        minLoanTermMonths = 3,
        maxLoanTermMonths = 60
    )

    private val testSteps = persistentListOf(
        LoanApplicationStep.PRODUCT_INFO,
        LoanApplicationStep.LOAN_PARAMS,
        LoanApplicationStep.PERSONAL_DATA,
        LoanApplicationStep.PASSPORT,
        LoanApplicationStep.EMPLOYMENT,
        LoanApplicationStep.SUMMARY
    )

    @Before
    fun setUp() {
        coEvery { loanOptionsProvider.getLoanOptionById("test-option") } returns testLoanOption
        coEvery { stepsFactory.getStepsByType(LoanType.CASH) } returns testSteps
        every { appSettings.appState } returns flowOf(AppState(hasSeenJumpingAnimation = true))
        coEvery { draftDelegate.loadDraftsForLoanType(any()) } returns Unit
        coEvery { draftDelegate.captureBaseline() } returns Unit
    }

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(mapOf("loanOptionId" to "test-option"))
    ): LoanApplicationViewModel {
        return LoanApplicationViewModel(
            loanOptionsProvider = loanOptionsProvider,
            loanApplicationStepsFactory = stepsFactory,
            appSettings = appSettings,
            submitLoanApplicationUseCase = submitUseCase,
            editSubmittedApplicationUseCase = editUseCase,
            suggestionsDelegate = suggestionsDelegate,
            employmentDelegate = employmentDelegate,
            draftDelegate = draftDelegate,
            savedStateHandle = savedStateHandle
        )
    }

    // ── Mode Tests ──────────────────────────────────────────────────────

    @Test
    fun `given loanOptionId in SavedStateHandle, when created, then mode is NEW`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(LoanApplicationContract.Mode.NEW, viewModel.state.value.mode)
    }

    @Test
    fun `given applicationId with viewOnly in SavedStateHandle, when created, then mode is VIEW`() = runTest {
        val handle = SavedStateHandle(mapOf("applicationId" to "app-1", "viewOnly" to true))
        // For VIEW mode, we need to mock getApplicationByIdOnce
        coEvery { editUseCase.invoke(any()) } returns Result.success(mockk(relaxed = true))

        viewModel = createViewModel(handle)
        advanceUntilIdle()

        assertEquals(LoanApplicationContract.Mode.VIEW, viewModel.state.value.mode)
    }

    // ── Field Validation Tests ──────────────────────────────────────────

    @Test
    fun `given valid phone number, when field changed, then no phoneError`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.PhoneNumber("9001234567")))
        advanceUntilIdle()

        assertNull(viewModel.state.value.personalDataState.phoneError)
    }

    @Test
    fun `given incomplete phone number, when field changed, then phoneError is set`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.PhoneNumber("90012345")))
        advanceUntilIdle()

        assertNotNull(viewModel.state.value.personalDataState.phoneError)
    }

    @Test
    fun `given empty phone, when field changed, then no phoneError`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.PhoneNumber("")))
        advanceUntilIdle()

        assertNull(viewModel.state.value.personalDataState.phoneError)
    }

    @Test
    fun `given valid SNILS, when field changed, then no snilsError`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.Snils("12345678901")))
        advanceUntilIdle()

        assertNull(viewModel.state.value.personalDataState.snilsError)
    }

    @Test
    fun `given short SNILS, when field changed, then snilsError is set`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.Snils("123456")))
        advanceUntilIdle()

        assertNotNull(viewModel.state.value.personalDataState.snilsError)
    }

    @Test
    fun `given valid passport series number, when field changed, then no error`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.PassportSeriesNumber("1234567890")))
        advanceUntilIdle()

        assertNull(viewModel.state.value.passportDataState.passportSeriesNumberError)
    }

    @Test
    fun `given short passport series number, when field changed, then error is set`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.PassportSeriesNumber("12345")))
        advanceUntilIdle()

        assertNotNull(viewModel.state.value.passportDataState.passportSeriesNumberError)
    }

    // ── Amount Clamping Tests ───────────────────────────────────────────

    @Test
    fun `given amount below min, when field changed, then amount is set as-is`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.Amount("5000")))
        advanceUntilIdle()

        assertEquals("5000", viewModel.state.value.calculatorState.amount)
    }

    @Test
    fun `given amount above max, when field changed, then amount is clamped to max`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.Amount("99999999")))
        advanceUntilIdle()

        assertEquals("5000000", viewModel.state.value.calculatorState.amount)
    }

    @Test
    fun `given amount with spaces, when field changed, then spaces are stripped`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.FieldChanged(Intent.Field.Amount("1 000 000")))
        advanceUntilIdle()

        assertEquals("1000000", viewModel.state.value.calculatorState.amount)
    }

    @Test
    fun `given non-digit amount, when field changed, then amount stays unchanged`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        val initialAmount = viewModel.state.value.calculatorState.amount
        viewModel.processIntent(Intent.FieldChanged(Intent.Field.Amount("abc")))
        advanceUntilIdle()

        assertEquals(initialAmount, viewModel.state.value.calculatorState.amount)
    }

    // ── Navigation Step Tests ───────────────────────────────────────────

    @Test
    fun `given on first step, when NextStep, then current step index increments`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        val initialIndex = viewModel.state.value.currentStepIndex
        viewModel.processIntent(Intent.NextStep)
        advanceUntilIdle()

        assertEquals(initialIndex + 1, viewModel.state.value.currentStepIndex)
    }

    @Test
    fun `given on second step, when PreviousStep, then current step index decrements`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.NextStep)
        advanceUntilIdle()
        viewModel.processIntent(Intent.PreviousStep)
        advanceUntilIdle()

        assertEquals(0, viewModel.state.value.currentStepIndex)
    }

    // ── Summary Confirmation Toggle ─────────────────────────────────────

    @Test
    fun `given summary not confirmed, when toggled, then becomes confirmed`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(Intent.ToggleSummaryConfirmation)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isSummaryConfirmed)
    }
}
