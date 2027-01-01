package com.rafario.myhome.feature.settings.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.feature.settings.domain.AppearancePreferences
import com.rafario.myhome.feature.settings.domain.AppearancePreferencesRepository
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceModuleTest {
    @Test
    fun providersReuseExistingDataStoreAndReadItsSavedPreferences() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
        val existingStore = context.appearanceDataStore
        val providedStore = AppearanceModule.provideAppearanceDataStore(context)
        assertSame(existingStore, providedStore)

        val existingRepository = DataStoreAppearancePreferencesRepository(existingStore)
        val providedRepository: AppearancePreferencesRepository =
            AppearanceModule.provideAppearancePreferencesRepository(providedStore)

        runBlocking {
            val originalPreferences = withTimeout(5_000) { existingStore.data.first() }
            try {
                withTimeout(5_000) {
                    existingRepository.updateThemeMode(ThemeMode.Dark).getOrThrow()
                    existingRepository.updateColorSource(ColorSource.Dynamic).getOrThrow()
                    assertEquals(
                        AppearancePreferences(ThemeMode.Dark, ColorSource.Dynamic),
                        providedRepository.observeAppearancePreferences().first().getOrThrow()
                    )
                }
            } finally {
                withTimeout(5_000) { existingStore.updateData { originalPreferences } }
            }
        }
    }
}
