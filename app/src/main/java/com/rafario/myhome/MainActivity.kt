package com.rafario.myhome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.rafario.myhome.feature.home.HomeScreen
import com.rafario.myhome.ui.theme.MyHomeTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyHomeTheme {
                HomeScreen(
                    onOpenSettings = {},
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}