package com.rafario.myhome.feature.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStoreAppearancePreferencesWriteTest {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val colorKey = stringPreferencesKey("color_source")
    private val otherKey = stringPreferencesKey("other_preference")

    private val initialPreferences = preferencesOf(
        themeKey to "Light",
        colorKey to "Own",
        otherKey to "keep",
    )

    @Test
    fun updatingThemePreservesOtherPreferences() = runBlocking {
        val store = TestPreferencesStore(initialPreferences)
        val repository = DataStoreAppearancePreferencesRepository(store)

        assertTrue(repository.updateThemeMode(ThemeMode.Dark).isSuccess)

        assertEquals(
            preferencesOf(themeKey to "Dark", colorKey to "Own", otherKey to "keep"),
            store.data.value,
        )
    }

    @Test
    fun updatingColorSourcePreservesOtherPreferences() = runBlocking {
        val store = TestPreferencesStore(initialPreferences)
        val repository = DataStoreAppearancePreferencesRepository(store)

        assertTrue(repository.updateColorSource(ColorSource.Dynamic).isSuccess)

        assertEquals(
            preferencesOf(themeKey to "Light", colorKey to "Dynamic", otherKey to "keep"),
            store.data.value,
        )
    }

    @Test
    fun commitFailureIsReportedByBothWriteMethods() = runBlocking {
        val failure = IOException("Commit failed")
        val store = TestPreferencesStore(initialPreferences, failure)
        val repository = DataStoreAppearancePreferencesRepository(store)

        assertSame(failure, repository.updateThemeMode(ThemeMode.Dark).exceptionOrNull())
        assertSame(failure, repository.updateColorSource(ColorSource.Dynamic).exceptionOrNull())
        assertEquals(initialPreferences, store.data.value)
    }

    @Test
    fun commitCancellationPropagatesFromBothWriteMethods() {
        val cancellation = CancellationException("Commit cancelled")
        val store = TestPreferencesStore(initialPreferences, cancellation)
        val repository = DataStoreAppearancePreferencesRepository(store)

        val themeCancellation = assertThrows(CancellationException::class.java) {
            runBlocking { repository.updateThemeMode(ThemeMode.Dark) }
        }
        val colorCancellation = assertThrows(CancellationException::class.java) {
            runBlocking { repository.updateColorSource(ColorSource.Dynamic) }
        }

        assertSame(cancellation, themeCancellation)
        assertSame(cancellation, colorCancellation)
        assertEquals(initialPreferences, store.data.value)
    }

    private class TestPreferencesStore(
        initialPreferences: Preferences,
        private val commitFailure: Exception? = null,
    ) : DataStore<Preferences> {
        override val data = MutableStateFlow(initialPreferences)

        override suspend fun updateData(
            transform: suspend (Preferences) -> Preferences,
        ): Preferences {
            val updated = transform(data.value)
            commitFailure?.let { throw it }
            data.value = updated
            return updated
        }
    }
}
