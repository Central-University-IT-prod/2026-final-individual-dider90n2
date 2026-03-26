package com.mvnh.loanhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.mvnh.core.navigation.NavigationDefinition
import com.mvnh.core.ui.theme.LoanHubTheme
import com.mvnh.loanhub.ui.RootScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.collections.immutable.toImmutableSet
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navDefinitions: Set<@JvmSuppressWildcards NavigationDefinition>

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LoanHubTheme {
                RootScreen(definitions = navDefinitions.toImmutableSet())
            }
        }
    }
}