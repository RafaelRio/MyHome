package com.rafario.myhome

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.rafario.myhome.feature.home.HomeScreen
import com.rafario.myhome.feature.settings.AppearanceUiState
import com.rafario.myhome.feature.settings.AppearanceViewModel
import com.rafario.myhome.feature.settings.AppearanceViewModelFactory
import com.rafario.myhome.feature.settings.ColorSource
import com.rafario.myhome.feature.settings.SettingsScreen
import com.rafario.myhome.feature.settings.ThemeMode
import com.rafario.myhome.feature.settings.data.DataStoreAppearancePreferencesRepository
import com.rafario.myhome.feature.settings.data.appearanceDataStore
import com.rafario.myhome.navigation.MyHomeDestination
import com.rafario.myhome.navigation.MyHomeNavigationViewModel
import com.rafario.myhome.ui.theme.MyHomeTheme
import com.rafario.myhome.ui.theme.resolveColorSource
import com.rafario.myhome.ui.theme.resolveDarkTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val navigationViewModel = ViewModelProvider(this)[MyHomeNavigationViewModel::class.java]

        val preferences = applicationContext.appearanceDataStore
        val repo = DataStoreAppearancePreferencesRepository(preferences)
        val factory = AppearanceViewModelFactory(repo)

        val appearanceViewModel = ViewModelProvider(this, factory)[AppearanceViewModel::class.java]

        setContent {
            val appearanceUiState by appearanceViewModel.appearanceUiState
                .collectAsStateWithLifecycle()
            val themeMode = when (val state = appearanceUiState) {
                is AppearanceUiState.Success ->
                    state.appearancePreferences.themeMode

                else -> ThemeMode.System
            }
            val darkTheme = resolveDarkTheme(
                themeMode = themeMode,
                systemInDarkTheme = isSystemInDarkTheme()
            )

            val colorSource = when (val state = appearanceUiState) {
                is AppearanceUiState.Success ->
                    state.appearancePreferences.colorSource

                else -> ColorSource.Own
            }
            val dynamicColorAvailable =
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

            val effectiveColorSource = resolveColorSource(
                colorSource = colorSource,
                dynamicColorAvailable = dynamicColorAvailable
            )
            MyHomeTheme(
                darkTheme = darkTheme,
                dynamicColor = effectiveColorSource == ColorSource.Dynamic
            ) {
                val backStack by navigationViewModel.backStack.collectAsStateWithLifecycle()

                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.fillMaxSize(),
                    onBack = navigationViewModel::goBack,
                    entryProvider = entryProvider {
                        entry<MyHomeDestination.Home> {
                            HomeScreen(
                                onOpenSettings = navigationViewModel::openSettings,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        entry<MyHomeDestination.Settings> {
                            val isSaving by appearanceViewModel.isSaving.collectAsStateWithLifecycle()
                            val writeError by appearanceViewModel.writeError.collectAsStateWithLifecycle()
                            SettingsScreen(
                                modifier = Modifier.fillMaxSize(),
                                onBack = navigationViewModel::goBack,
                                appearanceUiState = appearanceUiState,
                                isSaving = isSaving,
                                onThemeModeSelected = appearanceViewModel::updateThemeMode,
                                onColorSourceSelected = appearanceViewModel::updateColorSource,
                                onRetryRead = appearanceViewModel::retryRead,
                                hasWriteError = writeError != null,
                                onRetryWrite = appearanceViewModel::retryWrite,
                                darkTheme = darkTheme,
                                dynamicColorAvailable = dynamicColorAvailable
                            )
                        }
                    })
            }
        }
    }
}