package com.mvnh.feature.applications.presentation.mvi

import androidx.compose.runtime.Immutable
import com.mvnh.core.ui.mvi.UiState
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.applications.presentation.model.ApplicationFilterUiModel
import com.mvnh.feature.applications.presentation.model.ApplicationItemUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

internal object ApplicationsContract {

    @Immutable
    data class State(
        val submittedApplications: ImmutableList<ApplicationItemUiModel> = persistentListOf(),
        val draftCount: Int = 0,
        val filter: ApplicationFilterUiModel = ApplicationFilterUiModel(),
        val isLoading: Boolean = true,
        val isProcessing: Boolean = false,
        val showFilterSheet: Boolean = false,
        val showEditDialog: Boolean = false,
        val editDialogApplicationId: String? = null,
        val showDeleteDialog: Boolean = false,
        val deleteDialogApplicationId: String? = null,
        val exportJson: String? = null,
        val exportCsv: String? = null,
        val pendingExportContent: String? = null
    ) : UiState

    sealed interface Intent {
        data object LoadApplications : Intent
        data class OpenDetail(val id: String) : Intent
        data class EditApplication(val id: String) : Intent
        data class ConfirmEdit(val id: String) : Intent
        data object DismissEditDialog : Intent
        data class RequestDelete(val id: String) : Intent
        data class ConfirmDelete(val id: String) : Intent
        data object DismissDeleteDialog : Intent
        data object OpenDrafts : Intent
        data object ToggleFilterSheet : Intent
        data class ApplyFilter(val filter: ApplicationFilterUiModel) : Intent
        data object ResetFilter : Intent
        data class ExportJson(val id: String) : Intent
        data class ExportCsv(val id: String) : Intent
        data class SaveToFile(val uri: android.net.Uri) : Intent
        data class ImportJson(val json: String) : Intent
        data class ImportCsv(val csv: String) : Intent
        data object ClearExport : Intent
    }

    sealed interface Effect {
        data class NavigateToDetail(val id: String) : Effect
        data class NavigateToEdit(val applicationId: String) : Effect
        data object NavigateToDrafts : Effect
        data class ShowSnackbar(val message: UiText) : Effect
        data class ExportReady(val fileName: String, val mimeType: String) : Effect
        data class ShareContent(val content: String, val mimeType: String, val fileName: String) : Effect
    }
}