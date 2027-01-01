package com.rafario.myhome.feature.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rafario.myhome.feature.settings.domain.AppearancePreferences
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class DataStoreAppearancePreferencesRepositoryTest {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val colorKey = stringPreferencesKey("color_source")

    @Test
    fun emptyPreferencesUseBothDefaults() {
        assertEquals(
            AppearancePreferences(ThemeMode.System, ColorSource.Own),
            read(emptyPreferences()),
        )
    }

    @Test
    fun absentOrUnknownThemeKeepsStoredColorSource() {
        val expected = AppearancePreferences(ThemeMode.System, ColorSource.Dynamic)

        assertEquals(expected, read(preferencesOf(colorKey to "Dynamic")))
        assertEquals(expected, read(preferencesOf(themeKey to "unknown", colorKey to "Dynamic")))
    }

    @Test
    fun absentOrUnknownColorSourceKeepsStoredTheme() {
        val expected = AppearancePreferences(ThemeMode.Dark, ColorSource.Own)

        assertEquals(expected, read(preferencesOf(themeKey to "Dark")))
        assertEquals(expected, read(preferencesOf(themeKey to "Dark", colorKey to "unknown")))
    }

    @Test
    fun validPreferencesKeepBothStoredValues() {
        assertEquals(
            AppearancePreferences(ThemeMode.Light, ColorSource.Dynamic),
            read(preferencesOf(themeKey to "Light", colorKey to "Dynamic")),
        )
    }

    @Test
    fun readFailureIsReportedWithoutReplacingItWithDefaults() {
        val failure = IOException("Read failed")
        val repository = repositoryWith(flow { throw failure })

        val result = runBlocking { repository.observeAppearancePreferences().first() }

        assertSame(failure, result.exceptionOrNull())
    }

    @Test
    fun upstreamCancellationPropagatesWithoutProducingAFailureResult() {
        val cancellation = CancellationException("Read cancelled")
        val repository = repositoryWith(flow { throw cancellation })

        val thrown = assertThrows(CancellationException::class.java) {
            runBlocking { repository.observeAppearancePreferences().first() }
        }

        assertSame(cancellation, thrown)
    }

    @Test
    fun cancellingCollectionCancelsTheReadWithoutEmittingAResult() = runBlocking {
        withTimeout(5_000) {
            val started = CompletableDeferred<Unit>()
            val finished = CompletableDeferred<Unit>()
            val repository = repositoryWith(flow {
                started.complete(Unit)
                try {
                    awaitCancellation()
                } finally {
                    finished.complete(Unit)
                }
            })
            val results = mutableListOf<Result<AppearancePreferences>>()
            val collector = launch {
                repository.observeAppearancePreferences().collect { results += it }
            }

            started.await()
            collector.cancelAndJoin()

            assertEquals(emptyList<Result<AppearancePreferences>>(), results)
            finished.await()
        }
    }

    private fun read(preferences: Preferences): AppearancePreferences = runBlocking {
        repositoryWith(flowOf(preferences)).observeAppearancePreferences().first().getOrThrow()
    }

    private fun repositoryWith(data: Flow<Preferences>): DataStoreAppearancePreferencesRepository {
        val dataStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = data

            override suspend fun updateData(
                transform: suspend (Preferences) -> Preferences,
            ): Preferences = error("The observation tests do not write preferences")
        }
        return DataStoreAppearancePreferencesRepository(dataStore)
    }
}
