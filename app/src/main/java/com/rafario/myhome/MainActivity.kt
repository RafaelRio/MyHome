package com.rafario.myhome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.rafario.myhome.feature.settings.AppearanceViewModel
import com.rafario.myhome.feature.settings.AppearanceViewModelFactory
import com.rafario.myhome.feature.settings.data.DataStoreAppearancePreferencesRepository
import com.rafario.myhome.feature.settings.data.appearanceDataStore
import com.rafario.myhome.navigation.MyHomeNavigationViewModel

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
            MyHomeApp(
                navigationViewModel = navigationViewModel,
                appearanceViewModel = appearanceViewModel
            )
        }
    }
}