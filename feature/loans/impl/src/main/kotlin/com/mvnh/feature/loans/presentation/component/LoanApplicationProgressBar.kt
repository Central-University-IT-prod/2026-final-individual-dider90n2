package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import com.mvnh.core.ui.theme.size.dimens

@Composable
internal fun LoanApplicationProgressBar(
    stepsCount: Int,
    currentStepIndex: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s)
    ) {
        repeat(stepsCount) { index ->
            val isCompleted = index <= currentStepIndex
            val color = if (isCompleted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(MaterialTheme.dimens.s)
                    .clip(CircleShape)
                    .drawBehind {
                        drawRect(color = color, size = this.size)
                    }
            )
        }
    }
}