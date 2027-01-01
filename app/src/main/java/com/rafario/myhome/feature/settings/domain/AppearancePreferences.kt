package com.rafario.myhome.feature.settings.domain

enum class ThemeMode {
    System,
    Light,
    Dark
}

enum class ColorSource {
    Own,
    Dynamic
}

data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.System,
    val colorSource: ColorSource = ColorSource.Own
)