package com.rafario.myhome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.rafario.myhome.feature.home.HomeScreen
import com.rafario.myhome.feature.settings.AppearancePreferencesRepository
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

        val navigationViewModel =
            ViewModelProvider(this)[
                MyHomeNavigationViewModel::class.java
            ]

        val preferences = applicationContext.appearanceDataStore
        val repo = DataStoreAppearancePreferencesRepository(preferences)
        val factory = AppearanceViewModelFactory(repo)

        val appearanceViewModel =
            ViewModelProvider(this, factory)[
                AppearanceViewModel::class.java
            ]

        setContent {
            MyHomeTheme {
                val backStack by navigationViewModel
                    .backStack.collectAsStateWithLifecycle()

                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.fillMaxSize(),
                    onBack = navigationViewModel::goBack,
                    entryProvider = entryProvider {
                        entry<MyHomeDestination.Home> {
                            HomeScreen(
                                onOpenSettings =
                                    navigationViewModel::openSettings,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        entry<MyHomeDestination.Settings> {
                            SettingsScreen(
                                modifier = Modifier.fillMaxSize(),
                                onBack = navigationViewModel::goBack
                            )
                        }
                    }
                )
            }
        }
    }
}