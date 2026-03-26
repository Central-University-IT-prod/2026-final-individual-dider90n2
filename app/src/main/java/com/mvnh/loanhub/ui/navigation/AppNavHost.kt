package com.mvnh.loanhub.ui.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
import com.mvnh.core.navigation.Navigable
import com.mvnh.core.navigation.NavigableGraph
import com.mvnh.core.navigation.NavigationDefinition
import com.mvnh.core.navigation.PreviousScreen
import com.mvnh.feature.loans.api.navigation.LoansGraph
import kotlinx.collections.immutable.ImmutableSet

@Composable
fun AppNavHost(
    navController: NavHostController,
    entries: ImmutableSet<NavigationDefinition>,
    sharedTransitionScope: SharedTransitionScope,
    modifier: Modifier = Modifier,
    startDestination: NavigableGraph = LoansGraph
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        entries.forEach { entry ->
            val registerFunction = entry.register(
                onNavigateTo = { navigable, function ->
                    navController.navigateTo(navigable, navOptions {
                        anim {
                            enter = android.R.anim.slide_in_left
                            exit = android.R.anim.slide_out_right
                            popEnter = android.R.anim.slide_in_left
                            popExit = android.R.anim.slide_out_right
                        }
                        launchSingleTop = true
                        function()
                    })
                },
                sharedTransitionScope = sharedTransitionScope
            )
            registerFunction(this)
        }
    }
}

private fun NavHostController.navigateTo(
    navigable: Navigable,
    function: NavOptions?,
) {
    when (navigable) {
        is PreviousScreen -> {
            val isBackStackEmpty = previousBackStackEntry == null
            if (!isBackStackEmpty) {
                popBackStack()
            }
        }
        else -> navigate(navigable, function)
    }
}