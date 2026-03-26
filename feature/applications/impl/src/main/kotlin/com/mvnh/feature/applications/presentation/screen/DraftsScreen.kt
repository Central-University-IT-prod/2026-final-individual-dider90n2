package com.mvnh.feature.applications.presentation.screen

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mvnh.core.navigation.OnNavigateTo
import com.mvnh.core.ui.component.LoanHubTopBar
import com.mvnh.core.ui.screen.BaseScreen
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.presentation.component.ApplicationItemCard
import com.mvnh.feature.applications.presentation.component.FilterBottomSheet
import com.mvnh.feature.applications.presentation.mvi.DraftsContract.Effect
import com.mvnh.feature.applications.presentation.mvi.DraftsContract.Intent
import com.mvnh.feature.applications.presentation.mvi.DraftsViewModel
import com.mvnh.feature.loans.api.navigation.LoanApplicationEditRoute
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DraftsScreen(
    onNavigateTo: OnNavigateTo,
    onNavigateBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: DraftsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        topBar = { state, onIntent ->
            LoanHubTopBar(
                title = stringResource(R.string.drafts),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back_24px),
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onIntent(Intent.ToggleFilterSheet) }) {
                        Icon(
                            painter = painterResource(R.drawable.filter_list_24px),
                            contentDescription = stringResource(R.string.filter),
                            tint = if (state.filter.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        onEffect = { effect, snackbarHostState ->
            when (effect) {
                is Effect.NavigateToDetail -> onNavigateTo(LoanApplicationEditRoute(effect.id)) {}
                is Effect.NavigateBack -> onNavigateBack()
                is Effect.ShowSnackbar -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message.asString(context))
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { state, onIntent ->
        if (state.showFilterSheet) {
            FilterBottomSheet(
                currentFilter = state.filter,
                showImportedToggle = false,
                onApply = { onIntent(Intent.ApplyFilter(it)) },
                onReset = { onIntent(Intent.ResetFilter) },
                onDismiss = { onIntent(Intent.ToggleFilterSheet) }
            )
        }

        if (state.showDeleteDialog && state.deleteDialogDraftId != null) {
            AlertDialog(
                onDismissRequest = { onIntent(Intent.DismissDeleteDialog) },
                title = { Text(stringResource(R.string.delete_draft_title)) },
                text = { Text(stringResource(R.string.delete_draft_message)) },
                confirmButton = {
                    TextButton(onClick = { onIntent(Intent.ConfirmDelete(state.deleteDialogDraftId)) }) {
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
            state.isLoading -> "loading"
            state.drafts.isEmpty() -> "empty"
            else -> "content"
        }

        Crossfade(
            targetState = contentState,
            label = "DraftsContentCrossfade"
        ) { currentState ->
            when (currentState) {
                "loading" -> {
                    Box(modifier = Modifier.fillMaxSize())
                }
                "empty" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = MaterialTheme.dimens.slimL),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_drafts),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = MaterialTheme.dimens.xl)
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
                        modifier = Modifier.padding(horizontal = MaterialTheme.dimens.slimL)
                    ) {
                        items(items = state.drafts, key = { it.id }) { draft ->
                            ApplicationItemCard(
                                item = draft,
                                onCardClick = { onIntent(Intent.OpenDetail(draft.id)) },
                                onEdit = { onIntent(Intent.OpenDetail(draft.id)) },
                                onDelete = { onIntent(Intent.RequestDelete(draft.id)) },
                                onExportJson = {},
                                onExportCsv = {},
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }
}
