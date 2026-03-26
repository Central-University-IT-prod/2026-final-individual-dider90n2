package com.mvnh.feature.applications.presentation.mvi

import androidx.compose.runtime.Immutable
import com.mvnh.core.ui.mvi.UiState
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.applications.presentation.model.ApplicationFilterUiModel
import com.mvnh.feature.applications.presentation.model.ApplicationItemUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

internal object DraftsContract {

    @Immutable
    data class State(
        val drafts: ImmutableList<ApplicationItemUiModel> = persistentListOf(),
        val filter: ApplicationFilterUiModel = ApplicationFilterUiModel(),
        val isLoading: Boolean = true,
        val showFilterSheet: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val deleteDialogDraftId: String? = null
    ) : UiState

    sealed interface Intent {
        data class OpenDetail(val id: String) : Intent
        data class RequestDelete(val id: String) : Intent
        data class ConfirmDelete(val id: String) : Intent
        data object DismissDeleteDialog : Intent
        data object ToggleFilterSheet : Intent
        data class ApplyFilter(val filter: ApplicationFilterUiModel) : Intent
        data object ResetFilter : Intent
        data object NavigateBack : Intent
    }

    sealed interface Effect {
        data class NavigateToDetail(val id: String) : Effect
        data object NavigateBack : Effect
        data class ShowSnackbar(val message: UiText) : Effect
    }
}
