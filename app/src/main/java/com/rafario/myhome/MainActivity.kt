package com.rafario.myhome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.rafario.myhome.feature.auth.presentation.AuthViewModel
import com.rafario.myhome.feature.settings.presentation.AppearanceViewModel
import com.rafario.myhome.navigation.MyHomeNavigationViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val navigationViewModel = ViewModelProvider(this)[MyHomeNavigationViewModel::class.java]
        val appearanceViewModel = ViewModelProvider(this)[AppearanceViewModel::class.java]
        val authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        setContent {
            MyHomeApp(
                navigationViewModel = navigationViewModel,
                appearanceViewModel = appearanceViewModel,
                authViewModel = authViewModel
            )
        }
    }
}