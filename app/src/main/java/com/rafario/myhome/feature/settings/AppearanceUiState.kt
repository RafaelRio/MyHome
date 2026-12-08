package com.rafario.myhome.feature.settings

sealed interface AppearanceUiState {
    data object Loading: AppearanceUiState
    data class Success(val appearancePreferences: AppearancePreferences): AppearanceUiState
    data class Error(val cause: Throwable): AppearanceUiState
}