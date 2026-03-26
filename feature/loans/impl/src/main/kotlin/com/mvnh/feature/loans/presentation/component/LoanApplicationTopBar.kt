package com.mvnh.feature.loans.presentation.component

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.mvnh.core.ui.component.LoanHubTopBar
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.asString
import com.mvnh.core.ui.util.rememberDebouncedClick
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.presentation.model.LoanUiModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SharedTransitionScope.LoanApplicationTopBar(
    loanOption: LoanUiModel,
    stepsCount: Int,
    currentStepIndex: Int,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNavigateBack: () -> Unit
) {
    LoanHubTopBar(
        title = {
            Column {
                Text(
                    text = loanOption.title.asString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState(key = "loan_title_${loanOption.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
                    )
                )
                LoanApplicationProgressBar(
                    stepsCount = stepsCount,
                    currentStepIndex = currentStepIndex,
                    modifier = Modifier.padding(
                        top = MaterialTheme.dimens.m,
                        end = MaterialTheme.dimens.l
                    )
                )
            }
        },
        navigationIcon = {
            IconButton(
                onClick = rememberDebouncedClick { onNavigateBack() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.close_24px),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}