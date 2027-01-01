package com.rafario.myhome.feature.settings

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.presentation.components.ColorSourcePreferenceGroup
import com.rafario.myhome.ui.theme.MyHomeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ColorSourcePreferenceGroupTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val radioRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

    @Test
    fun supportedDeviceEmitsBothChoicesAndUsesTheSelectionFromTheCaller() {
        val selected = mutableStateOf(ColorSource.Own)
        val requests = mutableListOf<ColorSource>()
        composeRule.setContent {
            MyHomeTheme {
                ColorSourcePreferenceGroup(selected.value, false, true, { requests.add(it) })
            }
        }

        val own = composeRule.onNode(radioRole and hasText(text(R.string.settings_color_source_own_label)))
        val dynamic = composeRule.onNode(radioRole and hasText(text(R.string.settings_color_source_dynamic_label)))
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup),
            useUnmergedTree = true
        ).assertCountEquals(1)
        own.assertIsSelected()
        dynamic.performClick()
        own.assertIsSelected()
        composeRule.runOnIdle { selected.value = ColorSource.Dynamic }
        dynamic.assertIsSelected()
        composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(1)
        own.performClick()
        composeRule.runOnIdle { assertEquals(listOf(ColorSource.Dynamic, ColorSource.Own), requests) }
    }

    @Test
    fun unsupportedDeviceShowsEffectiveOwnAndPreservesSavedDynamicUntilExplicitChoice() {
        val selected = mutableStateOf(ColorSource.Own)
        val requests = mutableListOf<ColorSource>()
        composeRule.setContent {
            MyHomeTheme {
                ColorSourcePreferenceGroup(selected.value, false, false, { requests.add(it) })
            }
        }

        val own = composeRule.onNode(radioRole and hasText(text(R.string.settings_color_source_own_label)))
        val dynamic = composeRule.onNode(radioRole and hasText(text(R.string.settings_color_source_dynamic_label)))
        val reason = text(R.string.settings_color_source_dynamic_unavailable_description)
        val saved = composeRule.onNodeWithText(text(R.string.settings_color_source_dynamic_saved_message))
        own.assertIsSelected()
        saved.assertDoesNotExist()
        composeRule.onNodeWithText(reason).assertIsDisplayed()

        composeRule.runOnIdle { selected.value = ColorSource.Dynamic }

        saved.assertIsDisplayed()
        own.assertIsSelected()
        composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(1)
        dynamic.assertIsNotEnabled().assertHasNoClickAction()
            .assert(hasText(text(R.string.common_not_available)))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, reason))
            .performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(emptyList<ColorSource>(), requests) }
        own.performClick()
        composeRule.runOnIdle { assertEquals(listOf(ColorSource.Own), requests) }
    }

    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
