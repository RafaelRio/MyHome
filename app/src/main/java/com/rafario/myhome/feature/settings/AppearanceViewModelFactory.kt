package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlin.jvm.java

class AppearanceViewModelFactory(
    private val repository: AppearancePreferencesRepository
): ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass == AppearanceViewModel::class.java) {
            return modelClass.cast(AppearanceViewModel(repository))
        } else {
            throw IllegalArgumentException(modelClass.name)
        }
    }
}