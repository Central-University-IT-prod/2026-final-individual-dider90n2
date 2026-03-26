package com.mvnh.feature.loans.presentation.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.mvnh.core.navigation.NavBarItemParams
import com.mvnh.core.navigation.NavigationDefinition
import com.mvnh.core.navigation.OnNavigateTo
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.api.navigation.LoanApplicationEditRoute
import com.mvnh.feature.loans.api.navigation.LoanApplicationViewRoute
import com.mvnh.feature.loans.api.navigation.LoansGraph
import com.mvnh.feature.loans.api.navigation.LoansRoute
import com.mvnh.feature.loans.presentation.screen.LoanApplicationScreen
import com.mvnh.feature.loans.presentation.screen.LoanSuccessScreen
import com.mvnh.feature.loans.presentation.screen.LoansScreen

class LoansNavigationDefinition : NavigationDefinition {

    override val entry = LoansGraph
    override val rootRoute = LoansRoute
    override val navBarItemParams = NavBarItemParams(
        labelResId = R.string.loans,
        order = 0,
        iconResId = R.drawable.money_bag_24px
    )

    override fun register(
        onNavigateTo: OnNavigateTo,
        sharedTransitionScope: SharedTransitionScope
    ): NavGraphBuilder.() -> Unit = {
        navigation<LoansGraph>(
            startDestination = LoansRoute
        ) {
            composable<LoansRoute> {
                LoansScreen(
                    onNavigateTo = onNavigateTo,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = this@composable
                )
            }
            composable<LoanApplicationRoute> {
                LoanApplicationScreen(
                    onNavigateTo = onNavigateTo,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = this@composable
                )
            }
            composable<LoanSuccessRoute> {
                LoanSuccessScreen(
                    onNavigateTo = onNavigateTo
                )
            }
            composable<LoanApplicationEditRoute> {
                LoanApplicationScreen(
                    onNavigateTo = onNavigateTo,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = this@composable
                )
            }
            composable<LoanApplicationViewRoute> {
                LoanApplicationScreen(
                    onNavigateTo = onNavigateTo,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = this@composable
                )
            }
        }
    }
}