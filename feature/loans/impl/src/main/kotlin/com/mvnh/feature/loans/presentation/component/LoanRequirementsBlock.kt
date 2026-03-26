package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun LoanRequirementsBlock(
    requirements: ImmutableList<UiText>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = MaterialTheme.dimens.s
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.dimens.l),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m)
        ) {
            requirements.forEachIndexed { index, text ->
                val isLastItem = index == requirements.lastIndex

                RequirementItem(
                    text = text.asString(),
                    isFinalParams = isLastItem
                )
            }
        }
    }
}

@Composable
private fun RequirementItem(
    text: String,
    isFinalParams: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconColor = if (isFinalParams)
            MaterialTheme.colorScheme.tertiary
        else
            MaterialTheme.colorScheme.primary

        val icon = if (isFinalParams) R.drawable.family_star_24px else R.drawable.check_24px

        Box(
            modifier = Modifier
                .size(MaterialTheme.dimens.slimXl)
                .drawBehind {
                    drawCircle(
                        color = iconColor.copy(alpha = 0.2f),
                        radius = size.minDimension / 2
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(MaterialTheme.dimens.l)
            )
        }

        Spacer(modifier = Modifier.width(MaterialTheme.dimens.m))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isFinalParams) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}