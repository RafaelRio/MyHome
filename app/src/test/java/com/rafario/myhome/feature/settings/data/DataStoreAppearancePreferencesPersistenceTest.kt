package com.rafario.myhome.feature.settings.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.rafario.myhome.feature.settings.domain.AppearancePreferences
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreAppearancePreferencesPersistenceTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun bothPreferencesSurviveClosingAndReopeningDataStore() = runBlocking {
        withTimeout(10_000) {
            val file = File(temporaryFolder.root, "appearance.preferences_pb")
            val expected = AppearancePreferences(ThemeMode.Dark, ColorSource.Dynamic)

            withRepository(file) { repository ->
                assertEquals(AppearancePreferences(), repository.readPreferences())

                repository.updateThemeMode(ThemeMode.Dark).getOrThrow()
                repository.updateColorSource(ColorSource.Dynamic).getOrThrow()
                assertEquals(expected, repository.readPreferences())
            }

            withRepository(file) { repository ->
                assertEquals(expected, repository.readPreferences())
            }
        }
    }

    private suspend fun withRepository(
        file: File,
        verify: suspend (DataStoreAppearancePreferencesRepository) -> Unit,
    ) {
        val storeJob = Job()
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = CoroutineScope(Dispatchers.IO + storeJob),
                produceFile = { file },
            )
            verify(DataStoreAppearancePreferencesRepository(dataStore))
        } finally {
            // Wait for this instance to release the file before reopening it.
            withContext(NonCancellable) { storeJob.cancelAndJoin() }
        }
    }

    private suspend fun DataStoreAppearancePreferencesRepository.readPreferences() =
        observeAppearancePreferences().first().getOrThrow()
}
