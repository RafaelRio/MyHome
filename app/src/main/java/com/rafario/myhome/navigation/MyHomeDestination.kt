package com.rafario.myhome.navigation

import androidx.navigation3.runtime.NavKey

sealed interface MyHomeDestination : NavKey {

    data object Home : MyHomeDestination

    data object Settings : MyHomeDestination
}