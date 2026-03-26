package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.mvnh.core.common.util.formatWithSpaces
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.component.LoanHubTextField
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.ThousandSeparatorTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.presentation.model.LoanUiModel

// named calculator because it will be extended with more options in the future, like term, purpose, etc

@Composable
internal fun CardCalculator(
    loanOption: LoanUiModel,
    limit: String,
    onLimitChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.l),
        modifier = modifier
    ) {
        LimitSection(
            limit = limit,
            minLimit = loanOption.minAmount,
            maxLimit = loanOption.maxAmount,
            onLimitChange = onLimitChanged,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LimitSection(
    limit: String,
    minLimit: Int,
    maxLimit: Int,
    onLimitChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val limitInt by remember(limit) {
        derivedStateOf { limit.replace(" ", "").toIntOrNull() ?: 0 }
    }
    val isError = limitInt < minLimit

    ContentSection(
        title = UiText.Resource(R.string.what_credit_limit_do_you_want),
        modifier = modifier
    ) {
        LoanHubTextField(
            value = TextFieldValue(
                text = limit,
                selection = TextRange(limit.length)
            ),
            onValueChange = onLimitChange,
            label = UiText.Resource(R.string.limit),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            isError = isError,
            errorText = if (isError) {
                UiText.Resource(
                    resId = R.string.limit_must_be_at_least,
                    args = listOf(minLimit.formatWithSpaces())
                )
            } else null,
            visualTransformation = ThousandSeparatorTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        QuickAmountChips(
            currentAmount = limit,
            maxAmount = maxLimit,
            onAmountChange = onLimitChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = MaterialTheme.dimens.s)
        )
    }
}