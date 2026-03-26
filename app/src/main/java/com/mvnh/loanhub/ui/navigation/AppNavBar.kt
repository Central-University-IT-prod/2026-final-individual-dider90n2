package com.mvnh.loanhub.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import com.mvnh.core.navigation.NavigationDefinition
import kotlinx.collections.immutable.ImmutableSet

@Composable
fun AppNavBar(
    navController: NavHostController,
    definitions: ImmutableSet<@JvmSuppressWildcards NavigationDefinition>,
    currentScreen: NavigationDefinition?,
    modifier: Modifier = Modifier
) {
    if (currentScreen == null) return

    NavigationBar(
        modifier = modifier.testTag("AppNavBar")
    ) {
        definitions.forEach { definition ->
            val entryInstance = definition.entry
            val navBarItemParams = definition.navBarItemParams ?: return@forEach

            val isSelected = definition == currentScreen

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (isSelected) return@NavigationBarItem

                    navController.navigate(entryInstance) {
                        anim {
                            enter = android.R.anim.slide_in_left
                            exit = android.R.anim.slide_out_right
                            popEnter = android.R.anim.slide_in_left
                            popExit = android.R.anim.slide_out_right
                        }
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = navBarItemParams.iconResId),
                        contentDescription = stringResource(id = navBarItemParams.labelResId)
                    )
                },
                label = {
                    Text(
                        text = stringResource(id = navBarItemParams.labelResId)
                    )
                },
            )
        }
    }
}