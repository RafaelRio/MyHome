package com.rafario.myhome.navigation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


class MyHomeNavigationViewModel : ViewModel() {

    private val _backStack =
        MutableStateFlow<List<MyHomeDestination>>(
            listOf(MyHomeDestination.Home)
        )

    val backStack = _backStack.asStateFlow()

    fun openSettings() {
        _backStack.update { currentStack ->
            if (MyHomeDestination.Settings in currentStack) {
                currentStack
            } else {
                currentStack + MyHomeDestination.Settings
            }
        }
    }

    fun goBack() {
        _backStack.update { currentStack ->
            if (currentStack.lastOrNull() == MyHomeDestination.Settings) {
                currentStack.dropLast(1)
            } else {
                currentStack
            }
        }
    }
}