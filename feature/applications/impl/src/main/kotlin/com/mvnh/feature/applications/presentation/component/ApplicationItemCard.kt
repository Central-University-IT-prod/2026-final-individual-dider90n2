package com.mvnh.feature.applications.presentation.component

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus
import com.mvnh.feature.applications.presentation.model.ApplicationItemUiModel

private const val STATUS_BADGE_ALPHA = 0.12f

@Composable
internal fun ApplicationItemCard(
    item: ApplicationItemUiModel,
    onCardClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    with(sharedTransitionScope) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "app_card_${item.id}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()
                ),
            onClick = onCardClick,
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = MaterialTheme.dimens.xs
        ) {
            Row(
                modifier = Modifier.padding(MaterialTheme.dimens.slimL),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val iconBgColor = MaterialTheme.colorScheme.primaryContainer
                Box(
                    modifier = Modifier
                        .size(MaterialTheme.dimens.slimXxl)
                        .drawBehind {
                            drawCircle(color = iconBgColor, radius = size.minDimension / 2)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(MaterialTheme.dimens.slimXl)
                    )
                }

                Spacer(modifier = Modifier.width(MaterialTheme.dimens.m))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.loanTypeName.asString(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.application_from, item.dateFormatted),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        Text(
                            text = item.amountFormatted,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        item.termFormatted?.let { term ->
                            Text(
                                text = ", ${term.asString()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s)
                ) {
                    StatusBadge(item)

                    CardMenu(
                        shouldShowEdit = item.status != LoanApplicationStatus.ARCHIVED && !item.isImported,
                        onEdit = onEdit,
                        onDelete = onDelete,
                        onExportJson = onExportJson,
                        onExportCsv = onExportCsv
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(item: ApplicationItemUiModel) {
    val (label, color) = when {
        item.isImported -> stringResource(R.string.imported) to MaterialTheme.colorScheme.tertiary
        item.status == LoanApplicationStatus.ARCHIVED -> stringResource(R.string.archived) to MaterialTheme.colorScheme.outline
        item.status == LoanApplicationStatus.SUBMITTED -> stringResource(R.string.submitted) to MaterialTheme.colorScheme.primary
        else -> stringResource(R.string.draft) to MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = STATUS_BADGE_ALPHA)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = MaterialTheme.dimens.m,
                vertical = MaterialTheme.dimens.xs
            ),
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
private fun CardMenu(
    shouldShowEdit: Boolean = true,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(MaterialTheme.dimens.slimXl)
        ) {
            Icon(
                painter = painterResource(R.drawable.menu_24px),
                contentDescription = stringResource(R.string.more_options),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (shouldShowEdit) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.edit)) },
                    onClick = { expanded = false; onEdit() },
                    leadingIcon = {
                        Icon(painterResource(R.drawable.edit_24px), contentDescription = null)
                    }
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.export_json)) },
                onClick = { expanded = false; onExportJson() }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.export_csv)) },
                onClick = { expanded = false; onExportCsv() }
            )
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error
                    )
                },
                onClick = { expanded = false; onDelete() },
                leadingIcon = {
                    Icon(
                        painterResource(R.drawable.delete_24px),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            )
        }
    }
}