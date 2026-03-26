package com.mvnh.feature.applications.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.mvnh.core.ui.component.LoanHubTextField
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.ThousandSeparatorTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.domain.model.SortOrder
import com.mvnh.feature.applications.presentation.model.ApplicationFilterUiModel
import com.mvnh.feature.loans.api.model.LoanType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterBottomSheet(
    currentFilter: ApplicationFilterUiModel,
    showImportedToggle: Boolean = true,
    onApply: (ApplicationFilterUiModel) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun dismissAndThen(action: () -> Unit) {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                action()
            }
        }
    }

    var amountMin by remember { mutableStateOf(currentFilter.amountMin?.toString() ?: "") }
    var amountMax by remember { mutableStateOf(currentFilter.amountMax?.toString() ?: "") }
    var termMin by remember { mutableStateOf(currentFilter.termMin?.toString() ?: "") }
    var termMax by remember { mutableStateOf(currentFilter.termMax?.toString() ?: "") }
    var selectedLoanType by remember { mutableStateOf(currentFilter.selectedLoanType) }
    var showImported by remember { mutableStateOf(currentFilter.showImported) }
    var selectedSort by remember { mutableStateOf(currentFilter.sortBy) }

    ModalBottomSheet(
        onDismissRequest = { dismissAndThen(onDismiss) },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.dimens.slimL)
                .padding(bottom = MaterialTheme.dimens.xl),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m)
        ) {
            Text(
                text = stringResource(R.string.filter),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = stringResource(R.string.filter_loan_type),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides MaterialTheme.dimens.none
                ) {
                    LoanType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedLoanType == type,
                            onClick = {
                                selectedLoanType = if (selectedLoanType == type) null else type
                            },
                            label = {
                                Text(
                                    text = when (type) {
                                        LoanType.CASH -> stringResource(R.string.loan_type_cash)
                                        LoanType.MORTGAGE -> stringResource(R.string.loan_type_mortgage)
                                        LoanType.CAR -> stringResource(R.string.loan_type_car)
                                        LoanType.CARD -> stringResource(R.string.loan_type_card)
                                    }
                                )
                            }
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.filter_amount_range),
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
                modifier = Modifier.fillMaxWidth()
            ) {
                LoanHubTextField(
                    value = amountMin,
                    onValueChange = { amountMin = it.filter { c -> c.isDigit() } },
                    label = UiText.Resource(R.string.filter_from),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = ThousandSeparatorTransformation(),
                    modifier = Modifier.weight(1f)
                )
                LoanHubTextField(
                    value = amountMax,
                    onValueChange = { amountMax = it.filter { c -> c.isDigit() } },
                    label = UiText.Resource(R.string.filter_to),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = ThousandSeparatorTransformation(),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = stringResource(R.string.filter_term_range),
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
                modifier = Modifier.fillMaxWidth()
            ) {
                LoanHubTextField(
                    value = termMin,
                    onValueChange = { termMin = it.filter { c -> c.isDigit() } },
                    label = UiText.Resource(R.string.filter_from),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                LoanHubTextField(
                    value = termMax,
                    onValueChange = { termMax = it.filter { c -> c.isDigit() } },
                    label = UiText.Resource(R.string.filter_to),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            if (showImportedToggle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.filter_show_imported),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = showImported,
                        onCheckedChange = { showImported = it }
                    )
                }
            }

            Text(
                text = stringResource(R.string.filter_sort_by),
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides MaterialTheme.dimens.none
                ) {
                    val sortOptions = listOf(
                        SortOrder.LAST_MODIFIED_DESC to R.string.sort_date_newest,
                        SortOrder.LAST_MODIFIED_ASC to R.string.sort_date_oldest,
                        SortOrder.AMOUNT_DESC to R.string.sort_amount_high,
                        SortOrder.AMOUNT_ASC to R.string.sort_amount_low,
                    )
                    sortOptions.forEach { (order, labelRes) ->
                        FilterChip(
                            selected = selectedSort == order,
                            onClick = { selectedSort = order },
                            label = { Text(stringResource(labelRes)) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.dimens.s))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m)
            ) {
                TextButton(
                    onClick = { dismissAndThen(onReset) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.filter_reset))
                }
                TextButton(
                    onClick = {
                        val filter = ApplicationFilterUiModel(
                            amountMin = amountMin.toIntOrNull(),
                            amountMax = amountMax.toIntOrNull(),
                            termMin = termMin.toIntOrNull(),
                            termMax = termMax.toIntOrNull(),
                            selectedLoanType = selectedLoanType,
                            showImported = showImported,
                            sortBy = selectedSort
                        )
                        dismissAndThen { onApply(filter) }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.filter_apply))
                }
            }
        }
    }
}
