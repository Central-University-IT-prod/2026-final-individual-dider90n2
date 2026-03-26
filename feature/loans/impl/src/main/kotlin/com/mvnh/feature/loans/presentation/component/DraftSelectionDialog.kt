package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mvnh.core.common.util.formatDate
import com.mvnh.core.common.util.formatWithSpaces
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.api.model.Currency
import com.mvnh.feature.loans.presentation.model.LoanApplicationDraftUiModel
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun DraftSelectionDialog(
    drafts: ImmutableList<LoanApplicationDraftUiModel>,
    onDraftSelected: (LoanApplicationDraftUiModel) -> Unit,
    onStartFromScratch: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {
            Text(
                text = stringResource(R.string.draft_dialog_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column {
                drafts.forEachIndexed { index, draft ->
                    DraftCard(
                        draft = draft,
                        onClick = { onDraftSelected(draft) }
                    )
                    if (index < drafts.lastIndex) {
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onStartFromScratch) {
                Text(text = stringResource(R.string.start_from_scratch))
            }
        }
    )
}

@Composable
private fun DraftCard(
    draft: LoanApplicationDraftUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = MaterialTheme.dimens.slimL),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(
                    R.string.draft_application_from,
                    formatDate(draft.lastModifiedAt)
                ),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(MaterialTheme.dimens.s))
            Text(
                text = formatDraftSubtitle(draft),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            painter = painterResource(R.drawable.chevron_right_24px),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun formatDraftSubtitle(draft: LoanApplicationDraftUiModel): String {
    val amountFormatted = draft.amount
        .replace(" ", "")
        .toIntOrNull()?.formatWithSpaces()
        ?: draft.amount

    val termText = draft.termInMonths?.let { months ->
        if (months >= 12 && months % 12 == 0) {
            val years = months / 12
            UiText.Plural(
                resId = R.plurals.years,
                count = years,
                args = listOf(years)
            ).asString()
        } else {
            UiText.Plural(
                resId = R.plurals.months,
                count = months,
                args = listOf(months)
            ).asString()
        }
    }

    val currencySymbol = Currency.entries
        .firstOrNull { it.code == draft.selectedCurrency }?.symbol ?: draft.selectedCurrency

    return buildString {
        append("$amountFormatted $currencySymbol")
        if (termText != null) {
            append(", $termText")
        }
    }
}