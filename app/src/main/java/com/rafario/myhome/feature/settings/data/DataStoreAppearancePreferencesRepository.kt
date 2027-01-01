package com.rafario.myhome.feature.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rafario.myhome.feature.settings.domain.AppearancePreferences
import com.rafario.myhome.feature.settings.domain.AppearancePreferencesRepository
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DataStoreAppearancePreferencesRepository(
    private val preferences: DataStore<Preferences>
): AppearancePreferencesRepository {
    override fun observeAppearancePreferences(): Flow<Result<AppearancePreferences>> {
        return preferences.data.map {
            Result.success(mapPreferences(it))
        }.catch { exception ->
            if (exception is CancellationException) {
                throw exception
            }
            emit(Result.failure(exception))
        }
    }

    override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> {
        return updateKey(themeModeKey, themeMode.name)
    }

    override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> {
        return updateKey(colorSourceKey, colorSource.name)
    }

    private suspend fun updateKey(key: Preferences.Key<String>, value: String): Result<Unit> {
        return try {
            preferences.edit {
                it[key] = value
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private val themeModeKey = stringPreferencesKey("theme_mode")
        private val colorSourceKey = stringPreferencesKey("color_source")
    }

    private fun mapPreferences(preferences: Preferences): AppearancePreferences {
        val storedTheme = preferences[themeModeKey]
        val storedColorSource = preferences[colorSourceKey]

        val themeMode = ThemeMode.entries.firstOrNull {
            it.name == storedTheme
        } ?: ThemeMode.System
        val colorSource = ColorSource.entries.firstOrNull {
            it.name == storedColorSource
        } ?: ColorSource.Own

        return AppearancePreferences(
            themeMode = themeMode,
            colorSource = colorSource
        )
    }
}