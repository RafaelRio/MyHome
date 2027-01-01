package com.rafario.myhome.ui.theme

import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode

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

fun resolveColorSource(
    colorSource: ColorSource,
    dynamicColorAvailable: Boolean
): ColorSource {
    return when (colorSource) {
        ColorSource.Own -> ColorSource.Own
        ColorSource.Dynamic -> if (dynamicColorAvailable) ColorSource.Dynamic else ColorSource.Own
    }
}