package com.rafario.myhome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.rafario.myhome.feature.home.HomeScreen
import com.rafario.myhome.feature.settings.AppearanceViewModel
import com.rafario.myhome.feature.settings.AppearanceViewModelFactory
import com.rafario.myhome.feature.settings.SettingsScreen
import com.rafario.myhome.feature.settings.data.DataStoreAppearancePreferencesRepository
import com.rafario.myhome.feature.settings.data.appearanceDataStore
import com.rafario.myhome.navigation.MyHomeDestination
import com.rafario.myhome.navigation.MyHomeNavigationViewModel
import com.rafario.myhome.ui.theme.MyHomeTheme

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
            MyHomeTheme {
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
                            val uiState by appearanceViewModel.appearanceUiState.collectAsStateWithLifecycle()
                            val isSaving by appearanceViewModel.isSaving.collectAsStateWithLifecycle()
                            val writeError by appearanceViewModel.writeError.collectAsStateWithLifecycle()
                            SettingsScreen(
                                modifier = Modifier.fillMaxSize(),
                                onBack = navigationViewModel::goBack,
                                appearanceUiState = uiState,
                                isSaving = isSaving,
                                onThemeModeSelected = appearanceViewModel::updateThemeMode,
                                onColorSourceSelected = appearanceViewModel::updateColorSource,
                                onRetryRead = appearanceViewModel::retryRead,
                                hasWriteError = writeError != null,
                                onRetryWrite = appearanceViewModel::retryWrite
                            )
                        }
                    })
            }
        }
    }
}