package com.rafario.myhome

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafario.myhome.feature.auth.presentation.AuthViewModel
import com.rafario.myhome.feature.settings.presentation.AppearanceUiState
import com.rafario.myhome.feature.settings.presentation.AppearanceViewModel
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.presentation.SettingsScreen
import com.rafario.myhome.feature.settings.domain.ThemeMode
import com.rafario.myhome.navigation.MyHomeNavHost
import com.rafario.myhome.navigation.MyHomeNavigationViewModel
import com.rafario.myhome.ui.theme.MyHomeTheme
import com.rafario.myhome.ui.theme.resolveColorSource
import com.rafario.myhome.ui.theme.resolveDarkTheme

@Composable
fun MyHomeApp(
    navigationViewModel: MyHomeNavigationViewModel,
    appearanceViewModel: AppearanceViewModel,
    authViewModel: AuthViewModel
) {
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

        MyHomeNavHost(
            backStack = backStack,
            onOpenSettings = navigationViewModel::openSettings,
            onBack = navigationViewModel::goBack,
            modifier = Modifier.fillMaxSize(),
            settingsContent = {
                val isSaving by appearanceViewModel.isSaving.collectAsStateWithLifecycle()
                val writeError by appearanceViewModel.writeError.collectAsStateWithLifecycle()
                val session by authViewModel.session.collectAsStateWithLifecycle()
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
                    dynamicColorAvailable = dynamicColorAvailable,
                    session = session
                )
            }
        )
    }
}