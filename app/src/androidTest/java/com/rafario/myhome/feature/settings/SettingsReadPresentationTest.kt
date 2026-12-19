package com.rafario.myhome.feature.settings

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.ui.theme.MyHomeTheme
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
                SettingsScreen(appearanceUiState = state.value, onBack = { backActions++ })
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

    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
