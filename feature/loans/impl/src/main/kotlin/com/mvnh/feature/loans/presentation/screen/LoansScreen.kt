package com.mvnh.feature.loans.presentation.screen

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mvnh.core.navigation.OnNavigateTo
import com.mvnh.core.ui.component.LoanHubTopBar
import com.mvnh.core.ui.screen.BaseScreen
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.presentation.component.LoanDashboardGrid
import com.mvnh.feature.loans.presentation.mvi.LoansViewModel
import com.mvnh.feature.loans.presentation.navigation.LoanApplicationRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoansScreen(
    onNavigateTo: OnNavigateTo,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: LoansViewModel = hiltViewModel()
) {
    BaseScreen(
        viewModel = viewModel,
        topBar = { _, _ ->
            LoanHubTopBar(
                title = stringResource(id = R.string.loans)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { state, _ ->
        LoanDashboardGrid(
            loans = state.loanOptions,
            onLoanClick = { loanOptionId ->
                onNavigateTo(
                    LoanApplicationRoute(loanOptionId)
                ) {}
            },
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        )
    }
}