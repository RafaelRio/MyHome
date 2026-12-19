package com.rafario.myhome.feature.settings

import android.os.Build
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.ui.theme.MyHomeTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsReadPresentationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun readStatesShowTheExpectedContentAndKeepBackAvailable() {
        val state = mutableStateOf<AppearanceUiState>(AppearanceUiState.Loading)
        var backActions = 0
        composeRule.setContent {
            MyHomeTheme {
                SettingsScreen(
                    appearanceUiState = state.value,
                    onBack = { backActions++ },
                    isSaving = false,
                    onThemeModeSelected = {},
                    onColorSourceSelected = {},
                    onRetryRead = {}
                )
            }
        }

        val radioRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        val loadingText = composeRule.onNodeWithText(text(R.string.settings_appearance_loading_message))
        val retry = composeRule.onNodeWithText(text(R.string.settings_appearance_read_retry_action))
        val back = composeRule.onNodeWithContentDescription(
            text(R.string.accessibility_back_to_home_content_description)
        )

        loadingText.assertIsDisplayed()
        retry.assertDoesNotExist()
        composeRule.onAllNodes(radioRole).assertCountEquals(0)
        back.performScrollTo().performClick()

        composeRule.runOnIdle {
            state.value = AppearanceUiState.Success(AppearancePreferences(themeMode = ThemeMode.Dark))
        }
        loadingText.assertDoesNotExist()
        retry.assertDoesNotExist()
        composeRule.onAllNodes(radioRole).assertCountEquals(5)
        composeRule.onNode(radioRole and hasText(text(R.string.settings_theme_dark_label)))
            .assertIsSelected()
        composeRule.onNode(radioRole and hasText(text(R.string.settings_color_source_own_label)))
            .assertIsSelected()
        back.performScrollTo().performClick()

        composeRule.runOnIdle {
            state.value = AppearanceUiState.Error(IllegalStateException("Test read failure"))
        }
        loadingText.assertDoesNotExist()
        composeRule.onAllNodes(radioRole).assertCountEquals(0)
        composeRule.onNodeWithText(text(R.string.settings_appearance_read_error_title))
            .performScrollTo().assertIsDisplayed()
        retry.performScrollTo().assertIsDisplayed()
        back.performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(3, backActions) }
    }

    @Test
    fun suspendedSaveLocksBothGroupsAndKeepsBackAvailableUntilConfirmation() {
        val repository = SuspendedSaveRepository()
        val owner = object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
        lateinit var viewModel: AppearanceViewModel
        composeRule.runOnUiThread {
            viewModel = ViewModelProvider(owner, AppearanceViewModelFactory(repository))[
                AppearanceViewModel::class.java
            ]
        }
        try {
            var backActions = 0
            composeRule.setContent {
                val appearance by viewModel.appearanceUiState.collectAsStateWithLifecycle()
                val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
                MyHomeTheme {
                    SettingsScreen(
                        appearanceUiState = appearance,
                        isSaving = isSaving,
                        onThemeModeSelected = viewModel::updateThemeMode,
                        onColorSourceSelected = viewModel::updateColorSource,
                        onRetryRead = viewModel::retryRead,
                        onBack = { backActions++ }
                    )
                }
            }

            val radio = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
            val automatic = composeRule.onNode(radio and hasText(text(R.string.settings_theme_system_label)))
            val dark = composeRule.onNode(radio and hasText(text(R.string.settings_theme_dark_label)))
            val own = composeRule.onNode(radio and hasText(text(R.string.settings_color_source_own_label)))
            val saving = composeRule.onNodeWithText(text(R.string.settings_appearance_saving_message))

            dark.performScrollTo().performClick()

            saving.performScrollTo().assertIsDisplayed()
            composeRule.onAllNodes(radio and isNotEnabled()).assertCountEquals(5)
            composeRule.onAllNodes(radio and hasClickAction()).assertCountEquals(0)
            automatic.assertIsSelected().assertIsNotEnabled().assertHasNoClickAction()
            own.assertIsSelected().assertIsNotEnabled().assertHasNoClickAction()
            composeRule.onNodeWithContentDescription(text(R.string.accessibility_back_to_home_content_description))
                .performScrollTo().assertIsDisplayed().performClick()
            composeRule.runOnIdle {
                assertEquals(1, backActions)
                assertEquals(1, repository.writes)
                assertEquals(true, viewModel.isSaving.value)
                repository.finishWrite.complete(Unit)
            }

            saving.assertDoesNotExist()
            dark.assertIsSelected()
            own.assertIsSelected()
            val enabledOptions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 5 else 4
            composeRule.onAllNodes(radio and hasClickAction()).assertCountEquals(enabledOptions)
        } finally {
            composeRule.runOnUiThread { owner.viewModelStore.clear() }
        }
    }

    @Test
    fun retryFromSettingsRestartsReadingAndShowsFailureOrConfirmedPreferences() {
        val repository = RetryReadRepository()
        val owner = object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
        lateinit var viewModel: AppearanceViewModel
        composeRule.runOnUiThread {
            viewModel = ViewModelProvider(owner, AppearanceViewModelFactory(repository))[
                AppearanceViewModel::class.java
            ]
        }
        try {
            var backActions = 0
            composeRule.setContent {
                val appearance by viewModel.appearanceUiState.collectAsStateWithLifecycle()
                MyHomeTheme {
                    SettingsScreen(
                        appearanceUiState = appearance,
                        isSaving = false,
                        onThemeModeSelected = {},
                        onColorSourceSelected = {},
                        onRetryRead = viewModel::retryRead,
                        onBack = { backActions++ }
                    )
                }
            }

            val radioRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
            val error = composeRule.onNodeWithText(text(R.string.settings_appearance_read_error_title))
            val retry = composeRule.onNodeWithText(text(R.string.settings_appearance_read_retry_action))
            val loading = composeRule.onNodeWithText(text(R.string.settings_appearance_loading_message))
            val back = composeRule.onNodeWithContentDescription(
                text(R.string.accessibility_back_to_home_content_description)
            )

            for (attempt in 1..2) {
                composeRule.runOnIdle {
                    check(repository.reads.trySend(Result.failure(IllegalStateException("Read attempt $attempt"))).isSuccess)
                }
                error.performScrollTo().assertIsDisplayed()
                loading.assertDoesNotExist()
                composeRule.onAllNodes(radioRole).assertCountEquals(0)
                back.performScrollTo().performClick()
                retry.performScrollTo().performClick()

                loading.performScrollTo().assertIsDisplayed()
                error.assertDoesNotExist()
                retry.assertDoesNotExist()
                composeRule.onAllNodes(radioRole).assertCountEquals(0)
                composeRule.onNode(hasText(text(R.string.settings_theme_title)) and isHeading())
                    .performScrollTo().assertIsDisplayed()
                composeRule.onNode(hasText(text(R.string.settings_color_source_title)) and isHeading())
                    .performScrollTo().assertIsDisplayed()
                back.performScrollTo().performClick()
                composeRule.runOnIdle { assertEquals(attempt + 1, repository.subscriptions) }
            }

            composeRule.runOnIdle {
                check(repository.reads.trySend(Result.success(AppearancePreferences(ThemeMode.Dark))).isSuccess)
            }
            loading.assertDoesNotExist()
            error.assertDoesNotExist()
            composeRule.onAllNodes(radioRole).assertCountEquals(5)
            composeRule.onNode(radioRole and hasText(text(R.string.settings_theme_dark_label)))
                .assertIsSelected()
            composeRule.onNode(radioRole and hasText(text(R.string.settings_color_source_own_label)))
                .assertIsSelected()
            back.performScrollTo().performClick()
            composeRule.runOnIdle { assertEquals(5, backActions) }
        } finally {
            composeRule.runOnUiThread { owner.viewModelStore.clear() }
        }
    }

    private class RetryReadRepository : AppearancePreferencesRepository {
        val reads = Channel<Result<AppearancePreferences>>(Channel.UNLIMITED)
        var subscriptions = 0
            private set

        override fun observeAppearancePreferences() = reads.receiveAsFlow()
            .onStart { subscriptions++ }

        override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> =
            error("Read recovery must not write preferences")

        override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> =
            error("Read recovery must not write preferences")
    }

    private class SuspendedSaveRepository : AppearancePreferencesRepository {
        private val preferences = MutableStateFlow(Result.success(AppearancePreferences()))
        val finishWrite = CompletableDeferred<Unit>()
        var writes = 0
            private set

        override fun observeAppearancePreferences() = preferences

        override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> {
            writes++
            finishWrite.await()
            preferences.value = Result.success(AppearancePreferences(themeMode = themeMode))
            return Result.success(Unit)
        }

        override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> =
            error("This test saves the theme only")
    }

    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
