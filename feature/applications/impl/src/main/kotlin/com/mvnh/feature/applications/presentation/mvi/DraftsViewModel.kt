package com.mvnh.feature.applications.presentation.mvi

import androidx.compose.runtime.Stable
import androidx.lifecycle.viewModelScope
import com.mvnh.core.ui.mvi.PatternViewModel
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus
import com.mvnh.feature.applications.domain.repository.ApplicationsRepository
import com.mvnh.feature.applications.presentation.mapper.toDomainFilter
import com.mvnh.feature.applications.presentation.model.ApplicationFilterUiModel
import com.mvnh.feature.applications.presentation.model.toItemUiModel
import com.mvnh.feature.applications.presentation.mvi.DraftsContract.Effect
import com.mvnh.feature.applications.presentation.mvi.DraftsContract.Intent
import com.mvnh.feature.applications.presentation.mvi.DraftsContract.State
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MVI ViewModel for the Drafts list screen.
 *
 * Observes draft applications with database-level filtering and supports
 * deletion. Clicking a draft navigates to [com.mvnh.feature.loans.api.navigation.LoanApplicationEditRoute].
 */
@Stable
@HiltViewModel
internal class DraftsViewModel @Inject constructor(
    private val repository: ApplicationsRepository
) : PatternViewModel<State, Intent, Effect>(
    initialState = State()
) {
    private val filterFlow = MutableStateFlow(ApplicationFilterUiModel())

    init {
        observeDrafts()
    }

    override suspend fun onIntent(intent: Intent) {
        when (intent) {
            is Intent.OpenDetail -> sendEffect(Effect.NavigateToDetail(intent.id))
            is Intent.RequestDelete -> reduce {
                copy(showDeleteDialog = true, deleteDialogDraftId = intent.id)
            }

            is Intent.ConfirmDelete -> onDelete(intent.id)
            is Intent.DismissDeleteDialog -> reduce {
                copy(showDeleteDialog = false, deleteDialogDraftId = null)
            }

            is Intent.ApplyFilter -> {
                filterFlow.value = intent.filter
                reduce { copy(filter = intent.filter, showFilterSheet = false) }
            }
            is Intent.ResetFilter -> {
                val defaultFilter = ApplicationFilterUiModel()
                filterFlow.value = defaultFilter
                reduce { copy(filter = defaultFilter, showFilterSheet = false) }
            }
            is Intent.ToggleFilterSheet -> reduce { copy(showFilterSheet = !showFilterSheet) }
            is Intent.NavigateBack -> sendEffect(Effect.NavigateBack)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeDrafts() {
        filterFlow.flatMapLatest { uiFilter ->
            val domainFilter = uiFilter.toDomainFilter(
                baseStatuses = listOf(LoanApplicationStatus.DRAFT)
            )
            repository.getFiltered(domainFilter)
        }.onEach { drafts ->
            reduce {
                copy(
                    drafts = drafts.map { it.toItemUiModel() }.toPersistentList(),
                    isLoading = false
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun onDelete(id: String) {
        viewModelScope.launch {
            reduce { copy(showDeleteDialog = false, deleteDialogDraftId = null) }
            runCatching { repository.delete(id) }
                .onSuccess { sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.draft_deleted))) }
                .onFailure { sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.delete_error))) }
        }
    }
}
