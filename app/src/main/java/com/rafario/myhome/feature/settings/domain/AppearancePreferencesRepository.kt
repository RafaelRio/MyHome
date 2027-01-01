package com.rafario.myhome.feature.settings.domain

import kotlinx.coroutines.flow.Flow

interface AppearancePreferencesRepository {

    fun observeAppearancePreferences(): Flow<Result<AppearancePreferences>>
    suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit>
    suspend fun updateColorSource(colorSource: ColorSource): Result<Unit>

}