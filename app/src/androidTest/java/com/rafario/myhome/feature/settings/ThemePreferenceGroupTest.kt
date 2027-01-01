package com.rafario.myhome.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.feature.settings.domain.ThemeMode
import com.rafario.myhome.feature.settings.presentation.components.ThemePreferenceGroup
import com.rafario.myhome.ui.theme.MyHomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemePreferenceGroupTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val labels get() = mapOf(
        ThemeMode.System to context.getString(R.string.settings_theme_system_label),
        ThemeMode.Light to context.getString(R.string.settings_theme_light_label),
        ThemeMode.Dark to context.getString(R.string.settings_theme_dark_label)
    )
    private val radioRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

    @Test
    fun groupEmitsEachModeAndChangesSelectionOnlyWhenCallerUpdatesIt() {
        val selected = mutableStateOf(ThemeMode.System)
        val requests = mutableListOf<ThemeMode>()
        composeRule.setContent {
            MyHomeTheme {
                ThemePreferenceGroup(
                    selectedThemeMode = selected.value,
                    darkTheme = false,
                    onThemeModeSelected = { requests.add(it) }
                )
            }
        }

        composeRule.onNode(
            hasText(context.getString(R.string.settings_theme_title)) and isHeading()
        ).assertExists()
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup),
            useUnmergedTree = true
        ).assertCountEquals(1)
        composeRule.onAllNodes(radioRole).assertCountEquals(3)

        var confirmedMode = ThemeMode.System
        labels.keys.forEach { mode ->
            row(mode).performClick()
            row(confirmedMode).assertIsSelected()
            composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(1)
            composeRule.runOnIdle { selected.value = mode }
            row(mode).assertIsSelected()
            composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(1)
            confirmedMode = mode
        }
        composeRule.runOnIdle { assertEquals(labels.keys.toList(), requests) }
    }

    @Test
    fun disabledGroupKeepsItsConfirmedModeAndExposesNoClickActions() {
        var requests = 0
        composeRule.setContent {
            MyHomeTheme {
                ThemePreferenceGroup(
                    selectedThemeMode = ThemeMode.Dark,
                    darkTheme = true,
                    onThemeModeSelected = { requests++ },
                    enabled = false
                )
            }
        }

        row(ThemeMode.Dark).assertIsSelected()
        composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(1)
        composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(0)
        labels.keys.forEach { mode ->
            row(mode).assertIsNotEnabled().performTouchInput { click() }
        }
        composeRule.runOnIdle { assertEquals(0, requests) }
    }

    @Test
    fun deselectedAutomaticRowReturnsToTheSameRestingColorAsOtherUnselectedRows() {
        val selected = mutableStateOf(ThemeMode.System)
        val dark = mutableStateOf(false)
        var expectedBackground = Color.Unspecified
        composeRule.setContent {
            MyHomeTheme(darkTheme = dark.value) {
                val scheme = MaterialTheme.colorScheme
                expectedBackground = if (dark.value) scheme.surfaceContainer else scheme.surfaceContainerLowest
                ThemePreferenceGroup(
                    selectedThemeMode = selected.value,
                    darkTheme = dark.value,
                    onThemeModeSelected = { selected.value = it }
                )
            }
        }

        for (darkTheme in listOf(false, true)) {
            composeRule.runOnIdle {
                dark.value = darkTheme
                selected.value = ThemeMode.System
            }
            row(ThemeMode.Light).performTouchInput { click() }
            row(ThemeMode.Light).assertIsSelected()
            val expected = composeRule.runOnIdle { expectedBackground }.toArgb()
            assertEquals(expected, sampleContainerColor(ThemeMode.System))
            assertEquals(expected, sampleContainerColor(ThemeMode.Dark))
        }
    }

    private fun row(mode: ThemeMode) = composeRule.onNode(radioRole and hasText(labels.getValue(mode)))

    private fun sampleContainerColor(mode: ThemeMode): Int {
        val pixels = row(mode).captureToImage().toPixelMap()
        // The middle of the left padding is clear of the border, icon and rounded corners.
        return pixels[(pixels.width * 0.02f).toInt(), pixels.height / 2].toArgb()
    }
}
