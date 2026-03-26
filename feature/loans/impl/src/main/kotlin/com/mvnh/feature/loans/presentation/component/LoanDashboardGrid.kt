package com.mvnh.feature.loans.presentation.component

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.feature.loans.presentation.model.LoanUiModel
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun LoanDashboardGrid(
    loans: ImmutableList<LoanUiModel>,
    onLoanClick: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = object : GridCells {
            override fun Density.calculateCrossAxisCellSizes(
                availableSize: Int,
                spacing: Int
            ): List<Int> {
                val cellSize = (availableSize - spacing) / 2
                return listOf(cellSize, cellSize)
            }
        },
        contentPadding = PaddingValues(MaterialTheme.dimens.slimL),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.slimL),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.slimL),
        modifier = modifier.testTag("LoanDashboardGrid")
    ) {
        items(
            items = loans,
            key = { it.id }
        ) { loan ->
            LoanGridCard(
                model = loan,
                onClick = onLoanClick,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                modifier = if (loans.indexOf(loan) == loans.lastIndex && loans.size % 2 != 0) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                }
            )
        }
    }
}