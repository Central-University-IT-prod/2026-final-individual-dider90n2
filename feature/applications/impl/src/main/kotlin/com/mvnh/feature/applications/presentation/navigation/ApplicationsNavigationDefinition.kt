package com.mvnh.feature.applications.presentation.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.mvnh.core.navigation.NavBarItemParams
import com.mvnh.core.navigation.NavigationDefinition
import com.mvnh.core.navigation.OnNavigateTo
import com.mvnh.core.navigation.PreviousScreen
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.api.ApplicationsGraph
import com.mvnh.feature.applications.api.ApplicationsRoute
import com.mvnh.feature.applications.presentation.screen.ApplicationsScreen
import com.mvnh.feature.applications.presentation.screen.DraftsScreen

class ApplicationsNavigationDefinition : NavigationDefinition {

    override val entry = ApplicationsGraph
    override val rootRoute = ApplicationsRoute
    override val navBarItemParams = NavBarItemParams(
        labelResId = R.string.applications,
        order = 1,
        iconResId = R.drawable.pending_actions_24px
    )

    override fun register(
        onNavigateTo: OnNavigateTo,
        sharedTransitionScope: SharedTransitionScope
    ): NavGraphBuilder.() -> Unit = {
        navigation<ApplicationsGraph>(
            startDestination = ApplicationsRoute
        ) {
            composable<ApplicationsRoute> {
                ApplicationsScreen(
                    onNavigateTo = onNavigateTo,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = this@composable
                )
            }
            composable<DraftsRoute> {
                DraftsScreen(
                    onNavigateTo = onNavigateTo,
                    onNavigateBack = { onNavigateTo(PreviousScreen) {} },
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = this@composable
                )
            }
        }
    }
}