package com.rafario.myhome

import android.content.res.Configuration
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.feature.settings.domain.AppearancePreferences
import com.rafario.myhome.feature.settings.domain.AppearancePreferencesRepository
import com.rafario.myhome.feature.settings.presentation.AppearanceViewModel
import com.rafario.myhome.feature.settings.TestAppearanceViewModelFactory
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import com.rafario.myhome.feature.settings.data.DataStoreAppearancePreferencesRepository
import com.rafario.myhome.feature.settings.data.appearanceDataStore
import com.rafario.myhome.ui.theme.DarkSurface
import com.rafario.myhome.ui.theme.DarkSurfaceContainer
import com.rafario.myhome.ui.theme.LightSurface
import com.rafario.myhome.ui.theme.LightSurfaceContainerLowest
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceThemeIntegrationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun rootAppliesManualAndSystemThemesToBothDestinationsAndKeepsPreferenceAfterRecreation() {
        val store = composeRule.activity.applicationContext.appearanceDataStore
        val repository = DataStoreAppearancePreferencesRepository(store)
        val originalPreferences = runBlocking { withTimeout(5_000) { store.data.first() } }
        val originalNightMode = currentNightMode()
        try {
            saveSource(repository, ColorSource.Own)
            setSystemDark(false)
            saveTheme(repository, ThemeMode.Dark)
            assertBothDestinations(DarkSurface, DarkSurfaceContainer)

            setSystemDark(true)
            saveTheme(repository, ThemeMode.Light)
            assertBothDestinations(LightSurface, LightSurfaceContainerLowest, recreate = true)

            saveTheme(repository, ThemeMode.System)
            assertBothDestinations(DarkSurface, DarkSurfaceContainer)
            setSystemDark(false)
            assertBothDestinations(LightSurface, LightSurfaceContainerLowest)
            setSystemDark(true)
            assertBothDestinations(DarkSurface, DarkSurfaceContainer)
        } finally {
            try {
                runBlocking { withTimeout(5_000) { store.updateData { originalPreferences } } }
            } finally {
                nightCommand(originalNightMode)
            }
        }
    }

    @Test
    fun rootUsesTheOwnSystemPaletteWhileLoadingAndAfterAReadFailure() {
        val originalNightMode = currentNightMode()
        val repository = ControlledReadRepository()
        try {
            setSystemDark(true)
            // Install the controlled ViewModel before MainActivity mounts its real root again.
            composeRule.activityRule.scenario.onActivity { activity ->
                activity.viewModelStore.clear()
                ViewModelProvider(activity, TestAppearanceViewModelFactory(repository))[
                    AppearanceViewModel::class.java
                ]
            }
            composeRule.activityRule.scenario.recreate()

            assertSurface(DarkSurface)
            composeRule.onNodeWithText(text(R.string.common_settings)).performClick()
            composeRule.onNodeWithText(text(R.string.settings_appearance_loading_message))
                .assertIsDisplayed()
            assertSurface(DarkSurface)

            composeRule.runOnIdle {
                check(repository.reads.trySend(Result.success(AppearancePreferences(ThemeMode.Light, ColorSource.Dynamic))).isSuccess)
            }
            val expectedLight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicLightColorScheme(composeRule.activity).surface
            } else LightSurface
            assertSurface(expectedLight)

            composeRule.runOnIdle {
                check(repository.reads.trySend(Result.failure(IllegalStateException("Read failed"))).isSuccess)
            }
            composeRule.onNodeWithText(text(R.string.settings_appearance_read_error_title))
                .assertIsDisplayed()
            assertSurface(DarkSurface)
            setSystemDark(false)
            assertSurface(LightSurface)
            composeRule.onNodeWithContentDescription(text(R.string.accessibility_back_to_home_content_description))
                .performClick()
            composeRule.onNodeWithText(text(R.string.home_welcome_title)).assertExists()
            assertSurface(LightSurface)
        } finally {
            nightCommand(originalNightMode)
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 31)
    fun dynamicSourceUsesDevicePaletteInBothDestinationsAndSurvivesRecreation() {
        val store = composeRule.activity.applicationContext.appearanceDataStore
        val repository = DataStoreAppearancePreferencesRepository(store)
        val originalPreferences = runBlocking { withTimeout(5_000) { store.data.first() } }
        val originalNightMode = currentNightMode()
        try {
            setSystemDark(false)
            saveTheme(repository, ThemeMode.Dark)
            saveSource(repository, ColorSource.Dynamic)
            val dark = dynamicDarkColorScheme(composeRule.activity)
            val light = dynamicLightColorScheme(composeRule.activity)
            assertBothDestinations(dark.surface, dark.surfaceContainer, darkTheme = true, expectedSource = R.string.settings_color_source_dynamic_label)

            setSystemDark(true)
            saveTheme(repository, ThemeMode.Light)
            assertBothDestinations(
                light.surface, light.surfaceContainerLowest, recreate = true, darkTheme = false,
                expectedSource = R.string.settings_color_source_dynamic_label
            )

            saveTheme(repository, ThemeMode.System)
            assertBothDestinations(dark.surface, dark.surfaceContainer, darkTheme = true, expectedSource = R.string.settings_color_source_dynamic_label)
            setSystemDark(false)
            assertBothDestinations(light.surface, light.surfaceContainerLowest, darkTheme = false, expectedSource = R.string.settings_color_source_dynamic_label)
            setSystemDark(true)
            assertBothDestinations(dark.surface, dark.surfaceContainer, darkTheme = true, expectedSource = R.string.settings_color_source_dynamic_label)
            assertEquals(ColorSource.Dynamic, runBlocking {
                withTimeout(5_000) { repository.observeAppearancePreferences().first().getOrThrow().colorSource }
            })

            saveSource(repository, ColorSource.Own)
            assertBothDestinations(DarkSurface, DarkSurfaceContainer)
        } finally {
            try {
                runBlocking { withTimeout(5_000) { store.updateData { originalPreferences } } }
            } finally {
                nightCommand(originalNightMode)
            }
        }
    }

    @Test
    @SdkSuppress(maxSdkVersion = 30)
    fun unsupportedDeviceKeepsStoredDynamicWhileDisplayingOwnPaletteAndDisabledOption() {
        val store = composeRule.activity.applicationContext.appearanceDataStore
        val repository = DataStoreAppearancePreferencesRepository(store)
        val originalPreferences = runBlocking { withTimeout(5_000) { store.data.first() } }
        try {
            saveTheme(repository, ThemeMode.Dark)
            saveSource(repository, ColorSource.Dynamic)
            assertSurface(DarkSurface)
            composeRule.onNodeWithText(text(R.string.common_settings)).performClick()
            assertSurface(DarkSurface)
            composeRule.onNodeWithText(text(R.string.settings_color_source_own_label))
                .performScrollTo().assertIsSelected()
            composeRule.onNodeWithText(text(R.string.settings_color_source_dynamic_label))
                .performScrollTo().assertIsNotEnabled().assertHasNoClickAction()
            composeRule.onNodeWithText(text(R.string.settings_color_source_dynamic_saved_message))
                .performScrollTo().assertIsDisplayed()
            assertEquals(ColorSource.Dynamic, runBlocking {
                withTimeout(5_000) { repository.observeAppearancePreferences().first().getOrThrow().colorSource }
            })
        } finally {
            runBlocking { withTimeout(5_000) { store.updateData { originalPreferences } } }
        }
    }

    private class ControlledReadRepository : AppearancePreferencesRepository {
        val reads = Channel<Result<AppearancePreferences>>(Channel.UNLIMITED)

        override fun observeAppearancePreferences() = reads.receiveAsFlow()

        override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> =
            error("Read-state tests do not save preferences")

        override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> =
            error("Read-state tests do not save preferences")
    }

    private fun saveTheme(repository: DataStoreAppearancePreferencesRepository, mode: ThemeMode) {
        runBlocking { withTimeout(5_000) { repository.updateThemeMode(mode).getOrThrow() } }
    }

    private fun saveSource(repository: DataStoreAppearancePreferencesRepository, source: ColorSource) {
        runBlocking { withTimeout(5_000) { repository.updateColorSource(source).getOrThrow() } }
    }

    private fun assertBothDestinations(
        surface: Color,
        rowColor: Color,
        recreate: Boolean = false,
        darkTheme: Boolean = surface == DarkSurface,
        expectedSource: Int = R.string.settings_color_source_own_label
    ) {
        composeRule.onNodeWithText(text(R.string.home_welcome_title)).assertExists()
        assertSurface(surface)
        composeRule.onNodeWithText(text(R.string.common_settings)).performClick()
        if (recreate) {
            composeRule.activityRule.scenario.recreate()
            composeRule.onNodeWithText(text(R.string.settings_theme_light_label)).assertIsSelected()
        }
        assertSurface(surface)
        composeRule.onNodeWithText(text(expectedSource)).assertIsSelected()
        val unselectedLabel = if (darkTheme) {
            R.string.settings_theme_light_label
        } else {
            R.string.settings_theme_dark_label
        }
        val row = composeRule.onNodeWithText(text(unselectedLabel))
        val image = row.performScrollTo().captureToImage().toPixelMap()
        assertEquals(rowColor.toArgb(), image[image.width * 2 / 100, image.height / 2].toArgb())
        composeRule.onNodeWithContentDescription(text(R.string.accessibility_back_to_home_content_description))
            .performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.home_welcome_title)).assertExists()
    }

    private fun assertSurface(expected: Color) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val image = composeRule.onRoot().captureToImage().toPixelMap()
            image[image.width * 2 / 100, image.height / 3].toArgb() == expected.toArgb()
        }
    }

    private fun setSystemDark(dark: Boolean) {
        nightCommand(if (dark) "yes" else "no")
        composeRule.waitUntil(timeoutMillis = 10_000) {
            val nightMode = composeRule.activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            nightMode == if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        }
    }

    private fun currentNightMode(): String {
        val mode = nightCommand().substringAfterLast(':').trim()
        check(mode in setOf("yes", "no", "auto", "custom")) { "Unexpected night mode: $mode" }
        return mode
    }

    private fun nightCommand(mode: String = ""): String {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        return ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand("cmd uimode night $mode"))
            .bufferedReader().use { it.readText() }
    }

    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
