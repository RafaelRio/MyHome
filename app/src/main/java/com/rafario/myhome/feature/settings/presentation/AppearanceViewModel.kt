package com.rafario.myhome.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafario.myhome.feature.settings.domain.AppearancePreferencesRepository
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class AppearanceViewModel @Inject constructor(
    private val repository: AppearancePreferencesRepository
) : ViewModel() {

    private val _appearanceUiState = MutableStateFlow<AppearanceUiState>(AppearanceUiState.Loading)
    val appearanceUiState = _appearanceUiState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    private val _writeError = MutableStateFlow<AppearanceWriteError?>(null)
    val writeError = _writeError.asStateFlow()

    private var readJob: Job? = null

    init {
        readJob = viewModelScope.launch {
            observePreferences()
        }
    }

    private fun savePreference(
        request: AppearanceWriteRequest
    ) {
        if (_appearanceUiState.value !is AppearanceUiState.Success) return
        if (!_isSaving.compareAndSet(expect = false, update = true)) return

        _writeError.value = null

        viewModelScope.launch {
            try {
                val result = when (request) {
                    is AppearanceWriteRequest.ChangeThemeMode ->
                        repository.updateThemeMode(request.themeMode)

                    is AppearanceWriteRequest.ChangeColorSource ->
                        repository.updateColorSource(request.colorSource)
                }
                result.onFailure { throwable ->
                    if (throwable is CancellationException) throw throwable

                    _writeError.value = AppearanceWriteError(
                        request = request,
                        cause = throwable
                    )
                }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        savePreference(
            AppearanceWriteRequest.ChangeThemeMode(themeMode)
        )
    }

    fun updateColorSource(colorSource: ColorSource) {
        savePreference(
            AppearanceWriteRequest.ChangeColorSource(colorSource)
        )
    }

    private suspend fun observePreferences() {
        repository.observeAppearancePreferences().collect {
            it.onSuccess { preferences ->
                _appearanceUiState.value = AppearanceUiState.Success(preferences)
            }.onFailure { throwable ->
                _appearanceUiState.value = AppearanceUiState.Error(throwable)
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

    fun retryWrite() {
        val request = _writeError.value?.request ?: return

        savePreference(request)
    }
}

sealed interface AppearanceWriteRequest {
    data class ChangeThemeMode(val themeMode: ThemeMode) : AppearanceWriteRequest
    data class ChangeColorSource(val colorSource: ColorSource) : AppearanceWriteRequest
}

data class AppearanceWriteError(
    val request: AppearanceWriteRequest, val cause: Throwable
)