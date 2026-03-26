package com.mvnh.feature.applications.presentation.mvi

import app.cash.turbine.test
import com.mvnh.feature.applications.domain.model.LoanApplication
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus
import com.mvnh.feature.applications.domain.repository.ApplicationsRepository
import com.mvnh.feature.applications.presentation.model.ApplicationFilterUiModel
import com.mvnh.feature.applications.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DraftsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: DraftsViewModel
    private val repository: ApplicationsRepository = mockk(relaxed = true)

    private val testDraft = LoanApplication(
        id = "draft-1",
        createdAt = 1000L,
        lastModifiedAt = 2000L,
        status = LoanApplicationStatus.DRAFT,
        previousVersionId = null,
        loanOptionId = "opt-1",
        loanType = "CASH",
        amount = "500000",
        termInMonths = 12,
        propertyAddress = "",
        selectedCarBrand = "",
        firstName = "Ivan",
        lastName = "Ivanov",
        middleName = "Ivanovich",
        phoneNumber = "9001234567",
        email = "ivan@mail.ru",
        snils = "12345678901",
        passportSeriesNumber = "1234567890",
        passportIssuedBy = "ОВД",
        passportIssueDate = "01012020",
        passportDepartmentCode = "123456",
        registrationAddress = "Moscow",
        employerName = "Company",
        employerInn = "1234567890",
        personalInn = "123456789012",
        monthlyIncome = "100000",
        selectedCurrency = "₽",
        isImported = false
    )

    @Before
    fun setUp() {
        every { repository.getFiltered(any()) } returns flowOf(listOf(testDraft))
    }

    private fun createViewModel(): DraftsViewModel {
        return DraftsViewModel(repository)
    }

    // ── Initial Loading ─────────────────────────────────────────────────

    @Test
    fun `given drafts exist, when created, then drafts are loaded into state`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.drafts.size)
        assertEquals("draft-1", viewModel.state.value.drafts[0].id)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `given no drafts, when created, then drafts list is empty`() = runTest {
        every { repository.getFiltered(any()) } returns flowOf(emptyList())
        viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.state.value.drafts.isEmpty())
    }

    // ── Navigation Effects ──────────────────────────────────────────────

    @Test
    fun `given draft id, when OpenDetail intent, then NavigateToDetail effect is emitted`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effect.receiveAsFlow().test {
            viewModel.processIntent(DraftsContract.Intent.OpenDetail("draft-1"))
            val effect = awaitItem()
            assertTrue(effect is DraftsContract.Effect.NavigateToDetail)
            assertEquals("draft-1", (effect as DraftsContract.Effect.NavigateToDetail).id)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `when NavigateBack intent, then NavigateBack effect is emitted`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.effect.receiveAsFlow().test {
            viewModel.processIntent(DraftsContract.Intent.NavigateBack)
            assertTrue(awaitItem() is DraftsContract.Effect.NavigateBack)
            cancelAndConsumeRemainingEvents()
        }
    }

    // ── Delete Flow ─────────────────────────────────────────────────────

    @Test
    fun `when RequestDelete, then showDeleteDialog becomes true`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(DraftsContract.Intent.RequestDelete("draft-1"))
        advanceUntilIdle()

        assertTrue(viewModel.state.value.showDeleteDialog)
        assertEquals("draft-1", viewModel.state.value.deleteDialogDraftId)
    }

    @Test
    fun `when DismissDeleteDialog, then showDeleteDialog becomes false`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(DraftsContract.Intent.RequestDelete("draft-1"))
        advanceUntilIdle()
        viewModel.processIntent(DraftsContract.Intent.DismissDeleteDialog)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.showDeleteDialog)
    }

    @Test
    fun `when ConfirmDelete, then repository delete is called`() = runTest {
        coEvery { repository.delete("draft-1") } returns Unit
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(DraftsContract.Intent.ConfirmDelete("draft-1"))
        advanceUntilIdle()

        coVerify { repository.delete("draft-1") }
    }

    // ── Filter Toggle ───────────────────────────────────────────────────

    @Test
    fun `when ToggleFilterSheet, then showFilterSheet flips`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        assertFalse(viewModel.state.value.showFilterSheet)

        viewModel.processIntent(DraftsContract.Intent.ToggleFilterSheet)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.showFilterSheet)

        viewModel.processIntent(DraftsContract.Intent.ToggleFilterSheet)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.showFilterSheet)
    }

    @Test
    fun `when ApplyFilter, then filter is updated and sheet is hidden`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        val newFilter = ApplicationFilterUiModel(amountMin = 100_000)
        viewModel.processIntent(DraftsContract.Intent.ApplyFilter(newFilter))
        advanceUntilIdle()

        assertEquals(100_000, viewModel.state.value.filter.amountMin)
        assertFalse(viewModel.state.value.showFilterSheet)
    }

    @Test
    fun `when ResetFilter, then filter is reset to defaults`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(DraftsContract.Intent.ApplyFilter(ApplicationFilterUiModel(amountMin = 50_000)))
        advanceUntilIdle()

        viewModel.processIntent(DraftsContract.Intent.ResetFilter)
        advanceUntilIdle()

        assertEquals(ApplicationFilterUiModel(), viewModel.state.value.filter)
    }
}
