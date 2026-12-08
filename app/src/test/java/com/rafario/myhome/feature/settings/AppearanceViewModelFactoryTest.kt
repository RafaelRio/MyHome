package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertThrows
import org.junit.Test

class AppearanceViewModelFactoryTest {

    @Test
    fun rejectsUnsupportedViewModelClasses() {
        val repository = object : AppearancePreferencesRepository {
            override fun observeAppearancePreferences() =
                emptyFlow<Result<AppearancePreferences>>()

            override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> =
                error("The factory test does not write preferences")

            override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> =
                error("The factory test does not write preferences")
        }

        assertThrows(IllegalArgumentException::class.java) {
            AppearanceViewModelFactory(repository).create(UnsupportedViewModel::class.java)
        }
    }

    private class UnsupportedViewModel : ViewModel()
}
