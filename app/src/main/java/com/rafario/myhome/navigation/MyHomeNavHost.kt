package com.rafario.myhome.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.rafario.myhome.feature.home.HomeScreen

@Composable
fun MyHomeNavHost(
    backStack: List<MyHomeDestination>,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    settingsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = onBack,
        entryProvider = entryProvider {
            entry<MyHomeDestination.Home> {
                HomeScreen(
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.fillMaxSize()
                )
            }

            entry<MyHomeDestination.Settings> {
                settingsContent()
            }
        })
}