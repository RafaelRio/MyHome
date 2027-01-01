package com.rafario.myhome.feature.settings

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.feature.home.HomeScreen
import com.rafario.myhome.feature.auth.domain.AuthSession
import com.rafario.myhome.feature.settings.domain.AppearancePreferences
import com.rafario.myhome.feature.settings.domain.AppearancePreferencesRepository
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import com.rafario.myhome.feature.settings.presentation.AppearanceUiState
import com.rafario.myhome.feature.settings.presentation.AppearanceViewModel
import com.rafario.myhome.feature.settings.presentation.SettingsScreen
import com.rafario.myhome.navigation.MyHomeDestination
import com.rafario.myhome.navigation.MyHomeNavigationViewModel
import com.rafario.myhome.ui.theme.MyHomeTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceSaveNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val repository = SuspendedWriteRepository()
    private val radio = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
    private val originalPreferences = AppearancePreferences()
    private val confirmedPreferences = originalPreferences.copy(themeMode = ThemeMode.Dark)

    @Test
    fun leavingSettingsKeepsTheSingleWriteRunningAndReopeningShowsConfirmation() {
        val appearance = mountNavigation()
        startWrite()

        composeRule.onNodeWithContentDescription(text(R.string.accessibility_back_to_home_content_description))
            .performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.home_welcome_title)).assertIsDisplayed()
        savingMessage().assertDoesNotExist()
        assertWriteStillPending(appearance)

        finishWrite(appearance)
        openSettings()

        darkOption().performScrollTo().assertIsDisplayed().assertIsSelected()
        savingMessage().assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(listOf(ThemeMode.Dark), repository.requests) }
    }

    @Test
    fun recreatingActivityKeepsTheSameViewModelAndSuspendedWrite() {
        val appearance = mountNavigation()
        startWrite()
        assertWriteStillPending(appearance)

        composeRule.activityRule.scenario.recreate()
        val recreatedAppearance = mountNavigation()

        assertSame(appearance, recreatedAppearance)
        savingMessage().performScrollTo().assertIsDisplayed()
        composeRule.onAllNodes(radio and isNotEnabled()).assertCountEquals(5)
        composeRule.onNode(radio and hasText(text(R.string.settings_theme_system_label))).assertIsSelected()
        assertWriteStillPending(recreatedAppearance)

        finishWrite(recreatedAppearance)

        savingMessage().assertDoesNotExist()
        darkOption().performScrollTo().assertIsDisplayed().assertIsSelected()
        composeRule.runOnIdle { assertEquals(listOf(ThemeMode.Dark), repository.requests) }
    }

    private fun mountNavigation(): AppearanceViewModel {
        lateinit var appearance: AppearanceViewModel
        composeRule.activityRule.scenario.onActivity { activity ->
            appearance = ViewModelProvider(activity, TestAppearanceViewModelFactory(repository))[
                AppearanceViewModel::class.java
            ]
            val navigation = ViewModelProvider(activity)[MyHomeNavigationViewModel::class.java]
            activity.setContent {
                val backStack by navigation.backStack.collectAsStateWithLifecycle()
                MyHomeTheme {
                    NavDisplay(
                        backStack = backStack,
                        onBack = navigation::goBack,
                        entryProvider = entryProvider {
                            entry<MyHomeDestination.Home> {
                                HomeScreen(onOpenSettings = navigation::openSettings)
                            }
                            entry<MyHomeDestination.Settings> {
                                val state by appearance.appearanceUiState.collectAsStateWithLifecycle()
                                val isSaving by appearance.isSaving.collectAsStateWithLifecycle()
                                val error by appearance.writeError.collectAsStateWithLifecycle()
                                SettingsScreen(
                                    appearanceUiState = state,
                                    onBack = navigation::goBack,
                                    isSaving = isSaving,
                                    onThemeModeSelected = appearance::updateThemeMode,
                                    onColorSourceSelected = appearance::updateColorSource,
                                    onRetryRead = appearance::retryRead,
                                    hasWriteError = error != null,
                                    onRetryWrite = appearance::retryWrite,
                                    darkTheme = false,
                                    dynamicColorAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                                    session = AuthSession.SignedOut
                                )
                            }
                        }
                    )
                }
            }
        }
        return appearance
    }

    private fun startWrite() {
        openSettings()
        darkOption().performScrollTo().performClick()
        savingMessage().performScrollTo().assertIsDisplayed()
    }

    private fun assertWriteStillPending(appearance: AppearanceViewModel) {
        composeRule.runOnIdle {
            assertTrue(appearance.isSaving.value)
            assertEquals(AppearanceUiState.Success(originalPreferences), appearance.appearanceUiState.value)
            assertEquals(listOf(ThemeMode.Dark), repository.requests)
        }
    }

    private fun finishWrite(appearance: AppearanceViewModel) {
        composeRule.runOnIdle { repository.finishWrite.complete(Unit) }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            !appearance.isSaving.value &&
                appearance.appearanceUiState.value == AppearanceUiState.Success(confirmedPreferences)
        }
    }

    private fun openSettings() =
        composeRule.onNodeWithText(text(R.string.common_settings)).assertIsDisplayed().performClick()

    private fun darkOption() = composeRule.onNode(radio and hasText(text(R.string.settings_theme_dark_label)))

    private fun savingMessage() = composeRule.onNodeWithText(text(R.string.settings_appearance_saving_message))

    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private class SuspendedWriteRepository : AppearancePreferencesRepository {
        private val preferences = MutableStateFlow(Result.success(AppearancePreferences()))
        val finishWrite = CompletableDeferred<Unit>()
        val requests = mutableListOf<ThemeMode>()

        override fun observeAppearancePreferences() = preferences

        override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> {
            requests.add(themeMode)
            finishWrite.await()
            preferences.value = Result.success(AppearancePreferences(themeMode = themeMode))
            return Result.success(Unit)
        }

        override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> =
            error("This test writes only theme mode")
    }
}
