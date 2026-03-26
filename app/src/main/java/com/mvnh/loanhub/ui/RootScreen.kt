package com.mvnh.loanhub.ui

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mvnh.core.navigation.NavigationDefinition
import com.mvnh.loanhub.ui.navigation.AppNavBar
import com.mvnh.loanhub.ui.navigation.AppNavHost
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.toImmutableSet

@Composable
internal fun RootScreen(
    navController: NavHostController = rememberNavController(),
    definitions: ImmutableSet<@JvmSuppressWildcards NavigationDefinition>
) {
    val sortedNavBarDefinitions = remember(definitions) {
        definitions
            .filter { it.navBarItemParams != null }
            .sortedBy { it.navBarItemParams!!.order }
            .toImmutableSet()
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val currentScreen = remember(currentDestination, definitions) {
        definitions.find { definition ->
            currentDestination?.hierarchy?.any { destination ->
                destination.hasRoute(definition.entry::class)
            } == true
        }
    }
    val isOnRootRoute = remember(currentDestination, definitions) {
        definitions.any { definition ->
            val rootRoute = definition.rootRoute
            rootRoute != null && currentDestination?.hasRoute(rootRoute::class) == true
        }
    }

    val isBottomBarVisible = currentScreen != null && isOnRootRoute

    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val animatedBottomBarHeight by animateDpAsState(
        targetValue = if (isBottomBarVisible) {
            navBarPadding + 80.dp // MD3 navbar height const
        } else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow)
    )

    SharedTransitionLayout {
        Scaffold(
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(animatedBottomBarHeight)
                        .graphicsLayer {
                            alpha = if (animatedBottomBarHeight > 0.dp) 1f else 0f
                        }
                ) {
                    AppNavBar(
                        navController = navController,
                        definitions = sortedNavBarDefinitions,
                        currentScreen = currentScreen
                    )
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier.semantics { testTagsAsResourceId = true }
        ) { paddingValues ->
            AppNavHost(
                navController = navController,
                entries = definitions,
                sharedTransitionScope = this@SharedTransitionLayout,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        }
    }
}