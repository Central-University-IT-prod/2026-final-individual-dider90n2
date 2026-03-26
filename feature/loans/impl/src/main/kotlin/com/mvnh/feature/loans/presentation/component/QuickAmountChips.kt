package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.mvnh.core.common.util.formatWithSpaces
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickAmountChips(
    currentAmount: String,
    maxAmount: Int,
    modifier: Modifier = Modifier,
    quickAmounts: ImmutableList<Int>? = null,
    onAmountChange: (String) -> Unit,
) {
    val amounts = quickAmounts ?: listOf(
        10_000,
        50_000,
        100_000,
        500_000,
        1_000_000
    ).filter { it < maxAmount }.toPersistentList()

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
        modifier = modifier
    ) {
        CompositionLocalProvider(
            LocalMinimumInteractiveComponentSize provides MaterialTheme.dimens.none
        ) {
            amounts.forEach { amount ->
                val currentInt = remember(currentAmount) {
                    currentAmount.replace(" ", "").toIntOrNull() ?: 0
                }
                val newAmount = currentInt + amount
                val isEnabled = newAmount <= maxAmount

                FilterChip(
                    label = {
                        Text(
                            text = if (amount / 1000 >= 1000) {
                                UiText.Resource(
                                    resId = R.string.add_amount_million,
                                    args = listOf(amount / 1_000_000)
                                ).asString()
                            } else {
                                UiText.Resource(
                                    resId = R.string.add_amount_thousand,
                                    args = listOf(amount / 1000)
                                ).asString()
                            }
                        )
                    },
                    onClick = {
                        if (isEnabled) {
                            onAmountChange(newAmount.formatWithSpaces())
                        }
                    },
                    enabled = isEnabled,
                    selected = isEnabled
                )
            }
        }
    }
}
