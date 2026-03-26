package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.feature.loans.R

@Composable
internal fun LoanApplicationBottomBar(
    isBackButtonEnabled: Boolean,
    isContinueButtonEnabled: Boolean,
    shouldShowApplyText: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val buttonSize = MaterialTheme.dimens.slimXxl

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = MaterialTheme.dimens.m,
                end = MaterialTheme.dimens.m,
                bottom = MaterialTheme.dimens.xxl
            )
            .safeContentPadding()
    ) {
        IconButton(
            onClick = onPrevious,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier.sizeIn(buttonSize, buttonSize),
            enabled = isBackButtonEnabled
        ) {
            Icon(
                painter = painterResource(R.drawable.arrow_back_24px),
                contentDescription = null,
                modifier = Modifier.size(MaterialTheme.dimens.slimXl)
            )
        }
        Button(
            onClick = onNext,
            enabled = isContinueButtonEnabled,
            modifier = Modifier
                .weight(1f)
                .padding(start = MaterialTheme.dimens.m)
                .heightIn(min = MaterialTheme.dimens.slimXxl)
        ) {
            Text(
                text = stringResource(
                    if (shouldShowApplyText) R.string.apply_label
                    else R.string.continue_label
                )
            )
        }
        // spacer to center the button
        Spacer(modifier = Modifier.width(buttonSize))
    }
}