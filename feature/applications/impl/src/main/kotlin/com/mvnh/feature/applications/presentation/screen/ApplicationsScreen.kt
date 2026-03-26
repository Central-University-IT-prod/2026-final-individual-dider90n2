package com.mvnh.feature.applications.presentation.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mvnh.core.navigation.OnNavigateTo
import com.mvnh.core.ui.component.LoanHubTopBar
import com.mvnh.core.ui.screen.BaseScreen
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.presentation.component.ApplicationItemCard
import com.mvnh.feature.applications.presentation.component.FilterBottomSheet
import com.mvnh.feature.applications.presentation.mvi.ApplicationsContract.Effect
import com.mvnh.feature.applications.presentation.mvi.ApplicationsContract.Intent
import com.mvnh.feature.applications.presentation.mvi.ApplicationsViewModel
import com.mvnh.feature.applications.presentation.navigation.DraftsRoute
import com.mvnh.feature.loans.api.navigation.LoanApplicationEditRoute
import com.mvnh.feature.loans.api.navigation.LoanApplicationViewRoute
import kotlinx.coroutines.launch
import android.content.Intent as AndroidIntent

enum class ApplicationsContentState {
    LOADING, EMPTY, CONTENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ApplicationsScreen(
    onNavigateTo: OnNavigateTo,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: ApplicationsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val json = context.contentResolver.openInputStream(it)?.bufferedReader()?.readText()
            json?.let { content -> viewModel.processIntent(Intent.ImportJson(content)) }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val csv = context.contentResolver.openInputStream(it)?.bufferedReader()?.readText()
            csv?.let { content -> viewModel.processIntent(Intent.ImportCsv(content)) }
        }
    }

    val exportFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        uri?.let { viewModel.processIntent(Intent.SaveToFile(it)) }
    }

    BaseScreen(
        viewModel = viewModel,
        topBar = { state, onIntent ->
            LoanHubTopBar(
                title = stringResource(R.string.applications),
                actions = {
                    if (state.isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(MaterialTheme.dimens.slimXl)
                                .padding(MaterialTheme.dimens.xs),
                            strokeWidth = MaterialTheme.dimens.xs
                        )
                    }
                    IconButton(onClick = { onIntent(Intent.ToggleFilterSheet) }) {
                        Icon(
                            painter = painterResource(R.drawable.filter_list_24px),
                            contentDescription = stringResource(R.string.filter),
                            tint = if (state.filter.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        onEffect = { effect, snackbarHostState ->
            when (effect) {
                is Effect.NavigateToDetail -> onNavigateTo(LoanApplicationViewRoute(effect.id)) {}
                is Effect.NavigateToEdit -> onNavigateTo(LoanApplicationEditRoute(effect.applicationId)) {}
                is Effect.NavigateToDrafts -> onNavigateTo(DraftsRoute) {}
                is Effect.ShowSnackbar -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message.asString(context))
                    }
                }

                is Effect.ExportReady -> {
                    exportFileLauncher.launch(effect.fileName)
                }

                is Effect.ShareContent -> {
                    val shareIntent = AndroidIntent(AndroidIntent.ACTION_SEND).apply {
                        type = effect.mimeType
                        putExtra(AndroidIntent.EXTRA_TEXT, effect.content)
                    }
                    context.startActivity(AndroidIntent.createChooser(shareIntent, effect.fileName))
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { state, onIntent ->
        if (state.showFilterSheet) {
            FilterBottomSheet(
                currentFilter = state.filter,
                showImportedToggle = true,
                onApply = { onIntent(Intent.ApplyFilter(it)) },
                onReset = { onIntent(Intent.ResetFilter) },
                onDismiss = { onIntent(Intent.ToggleFilterSheet) }
            )
        }

        if (state.showEditDialog && state.editDialogApplicationId != null) {
            AlertDialog(
                onDismissRequest = { onIntent(Intent.DismissEditDialog) },
                title = { Text(stringResource(R.string.edit_application_title)) },
                text = { Text(stringResource(R.string.edit_application_message)) },
                confirmButton = {
                    TextButton(onClick = { onIntent(Intent.ConfirmEdit(state.editDialogApplicationId)) }) {
                        Text(stringResource(R.string.continue_editing))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onIntent(Intent.DismissEditDialog) }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        if (state.showDeleteDialog && state.deleteDialogApplicationId != null) {
            AlertDialog(
                onDismissRequest = { onIntent(Intent.DismissDeleteDialog) },
                title = { Text(stringResource(R.string.delete_application_title)) },
                text = { Text(stringResource(R.string.delete_application_message)) },
                confirmButton = {
                    TextButton(onClick = { onIntent(Intent.ConfirmDelete(state.deleteDialogApplicationId)) }) {
                        Text(
                            stringResource(R.string.delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onIntent(Intent.DismissDeleteDialog) }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        val contentState = when {
            state.isLoading -> ApplicationsContentState.LOADING
            state.submittedApplications.isEmpty() && state.draftCount == 0 -> ApplicationsContentState.EMPTY
            else -> ApplicationsContentState.CONTENT
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s)
            ) {
                TextButton(onClick = { importJsonLauncher.launch("application/json") }) {
                    Icon(
                        painterResource(R.drawable.file_import_24px),
                        contentDescription = null,
                        modifier = Modifier.padding(end = MaterialTheme.dimens.s)
                    )
                    Text(stringResource(R.string.import_json))
                }
                TextButton(onClick = { importCsvLauncher.launch("text/comma-separated-values") }) {
                    Icon(
                        painterResource(R.drawable.file_import_24px),
                        contentDescription = null,
                        modifier = Modifier.padding(end = MaterialTheme.dimens.s)
                    )
                    Text(stringResource(R.string.import_csv))
                }
            }

            Crossfade(
                targetState = contentState,
                label = "ApplicationsContentCrossfade"
            ) { currentState ->
                when (currentState) {
                    ApplicationsContentState.LOADING -> {
                        Box(modifier = Modifier.fillMaxSize())
                    }

                    ApplicationsContentState.EMPTY -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = MaterialTheme.dimens.slimL),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.no_applications),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = MaterialTheme.dimens.xl)
                            )
                        }
                    }

                    ApplicationsContentState.CONTENT -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
                            modifier = Modifier.padding(horizontal = MaterialTheme.dimens.slimL)
                        ) {
                            if (state.submittedApplications.isNotEmpty()) {
                                item(key = "submitted_header") {
                                    Text(
                                        text = stringResource(R.string.submitted_applications),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                items(
                                    items = state.submittedApplications,
                                    key = { it.id }
                                ) { app ->
                                    ApplicationItemCard(
                                        item = app,
                                        onCardClick = { onIntent(Intent.OpenDetail(app.id)) },
                                        onEdit = { onIntent(Intent.EditApplication(app.id)) },
                                        onDelete = { onIntent(Intent.RequestDelete(app.id)) },
                                        onExportJson = { onIntent(Intent.ExportJson(app.id)) },
                                        onExportCsv = { onIntent(Intent.ExportCsv(app.id)) },
                                        sharedTransitionScope = sharedTransitionScope,
                                        animatedVisibilityScope = animatedVisibilityScope,
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }

                            if (state.draftCount > 0) {
                                item(key = "drafts_row") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onIntent(Intent.OpenDrafts) }
                                            .padding(vertical = MaterialTheme.dimens.m),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.drafts),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = state.draftCount.toString(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(MaterialTheme.dimens.s))
                                        Icon(
                                            painter = painterResource(R.drawable.chevron_right_24px),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}