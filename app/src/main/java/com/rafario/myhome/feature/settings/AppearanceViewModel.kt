package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppearanceViewModel(
    private val repository: AppearancePreferencesRepository
) : ViewModel() {

    private val _appearanceUiState = MutableStateFlow<AppearanceUiState>(AppearanceUiState.Loading)
    val appearanceUiState = _appearanceUiState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    private var readJob: Job? = null

    init {
        readJob = viewModelScope.launch {
            observePreferences()
        }
    }

    private fun savePreference(
        operation: suspend () -> Result<Unit>
    ) {
        if (_appearanceUiState.value !is AppearanceUiState.Success) return
        if (!_isSaving.compareAndSet(expect = false, update = true)) return

        viewModelScope.launch {
            try {
                operation()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        savePreference {
            repository.updateThemeMode(themeMode)
        }
    }

    fun updateColorSource(colorSource: ColorSource) {
        savePreference {
            repository.updateColorSource(colorSource)
        }
    }

    private suspend fun observePreferences() {
        repository.observeAppearancePreferences().collect {
            it.onSuccess { preferences ->
                _appearanceUiState.value =
                    AppearanceUiState.Success(preferences)
            }.onFailure { throwable ->
                _appearanceUiState.value =
                    AppearanceUiState.Error(throwable)
            }
        }
    }

    fun retryRead() {
        if (_appearanceUiState.value !is AppearanceUiState.Error) return
        _appearanceUiState.value = AppearanceUiState.Loading
        val previousJob = readJob

        readJob = viewModelScope.launch {
            previousJob?.cancelAndJoin()
            observePreferences()
        }
    }
}