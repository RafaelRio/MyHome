package com.rafario.myhome.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class AppearancePreferencesTest {

    @Test
    fun defaultsToSystemThemeAndOwnColors() {
        val preferences = AppearancePreferences()

        assertEquals(ThemeMode.System, preferences.themeMode)
        assertEquals(ColorSource.Own, preferences.colorSource)
    }

    @Test
    fun everyThemeModeCanBeCombinedWithEitherColorSource() {
        for (themeMode in ThemeMode.entries) {
            for (colorSource in ColorSource.entries) {
                val preferences = AppearancePreferences(
                    themeMode = themeMode,
                    colorSource = colorSource,
                )

                assertEquals(themeMode, preferences.themeMode)
                assertEquals(colorSource, preferences.colorSource)
            }
        }
    }
}
