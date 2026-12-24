package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

internal class TestAppearanceViewModelFactory(
    private val repository: AppearancePreferencesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == AppearanceViewModel::class.java) {
            "Unsupported ViewModel: ${modelClass.name}"
        }
        return modelClass.cast(AppearanceViewModel(repository))
    }
}
