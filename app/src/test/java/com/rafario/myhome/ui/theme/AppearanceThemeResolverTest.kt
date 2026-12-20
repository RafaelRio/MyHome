package com.rafario.myhome.ui.theme

import com.rafario.myhome.feature.settings.ThemeMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceThemeResolverTest {
    @Test
    fun systemModeUsesLightAppearanceWhenSystemIsLight() {
        assertFalse(resolveDarkTheme(ThemeMode.System, systemInDarkTheme = false))
    }

    @Test
    fun systemModeUsesDarkAppearanceWhenSystemIsDark() {
        assertTrue(resolveDarkTheme(ThemeMode.System, systemInDarkTheme = true))
    }

    @Test
    fun lightModeUsesLightAppearanceWhenSystemIsLight() {
        assertFalse(resolveDarkTheme(ThemeMode.Light, systemInDarkTheme = false))
    }

    @Test
    fun lightModeUsesLightAppearanceWhenSystemIsDark() {
        assertFalse(resolveDarkTheme(ThemeMode.Light, systemInDarkTheme = true))
    }

    @Test
    fun darkModeUsesDarkAppearanceWhenSystemIsLight() {
        assertTrue(resolveDarkTheme(ThemeMode.Dark, systemInDarkTheme = false))
    }

    @Test
    fun darkModeUsesDarkAppearanceWhenSystemIsDark() {
        assertTrue(resolveDarkTheme(ThemeMode.Dark, systemInDarkTheme = true))
    }
}
