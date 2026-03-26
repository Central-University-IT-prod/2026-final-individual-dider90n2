package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.presentation.model.LoanAdvantageUi
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun LoanAdvantagesList(
    advantages: ImmutableList<LoanAdvantageUi>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = MaterialTheme.dimens.s
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.dimens.slimL),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.l)
        ) {
            advantages.forEach { advantage ->
                AdvantageItem(advantage)
            }
        }
    }
}

@Composable
private fun AdvantageItem(item: LoanAdvantageUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        val color = MaterialTheme.colorScheme.primaryContainer

        Box(
            modifier = Modifier
                .size(MaterialTheme.dimens.oversizeXl)
                .drawBehind {
                    drawCircle(
                        color = color,
                        radius = size.minDimension / 2
                    )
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

        Spacer(modifier = Modifier.width(MaterialTheme.dimens.slimL))

        Column {
            Text(
                text = item.title.asString(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            item.subtitle?.let { subtitle ->
                Spacer(modifier = Modifier.height(MaterialTheme.dimens.s))
                Text(
                    text = subtitle.asString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )
            }
        }
    }
}