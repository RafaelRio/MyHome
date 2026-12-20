package com.rafario.myhome.ui.theme

import com.rafario.myhome.feature.settings.ThemeMode

fun resolveDarkTheme(
    themeMode: ThemeMode,
    systemInDarkTheme: Boolean
): Boolean {
    return when (themeMode) {
        ThemeMode.System -> systemInDarkTheme
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
}