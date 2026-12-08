package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppearanceViewModel(
    private val repository: AppearancePreferencesRepository
) : ViewModel() {

    private val _appearanceUiState = MutableStateFlow<AppearanceUiState>(AppearanceUiState.Loading)
    val appearanceUiState = _appearanceUiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAppearancePreferences().collect {
                it.onSuccess { preferences ->
                    _appearanceUiState.value = AppearanceUiState.Success(preferences)
                }.onFailure { throwable ->
                    _appearanceUiState.value = AppearanceUiState.Error(throwable)
                }
            }
        }
    }
}