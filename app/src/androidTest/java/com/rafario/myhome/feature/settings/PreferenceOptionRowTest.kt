package com.rafario.myhome.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafario.myhome.feature.settings.presentation.components.PreferenceOptionRow
import com.rafario.myhome.ui.theme.MyHomeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreferenceOptionRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rowsExposeSelectionAndAvailabilityWithOnlyOneActionPerEnabledRow() {
        var clicks = 0
        val states = listOf(
            OptionState("editable-selected", selected = true, enabled = true),
            OptionState("editable-unselected", selected = false, enabled = true),
            OptionState("disabled-selected", selected = true, enabled = false),
            OptionState("disabled-unselected", selected = false, enabled = false)
        )
        composeRule.setContent {
            MyHomeTheme {
                Column(Modifier.width(240.dp)) {
                    states.forEach { state ->
                        PreferenceOptionRow(
                            title = state.tag,
                            icon = ColorPainter(Color.Magenta),
                            selected = state.selected,
                            enabled = state.enabled,
                            onClick = { clicks++ },
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.testTag(state.tag)
                        )
                    }
                }
            }
        }

        composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true)
            .assertCountEquals(2)
        states.forEach { state ->
            val row = composeRule.onNodeWithTag(state.tag)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
                .assert(hasText(state.tag))
                .assertIsDisplayed()
            if (state.selected) row.assertIsSelected() else row.assertIsNotSelected()
            if (state.enabled) {
                row.assertIsEnabled().assertHasClickAction()
            } else {
                row.assertIsNotEnabled().assertHasNoClickAction()
                row.performTouchInput { click() }
            }
        }
        composeRule.runOnIdle { assertEquals(0, clicks) }
    }

    @Test
    fun touchingIconTextAndIndicatorDispatchesOncePerTapWithoutChangingSelection() {
        var clicks = 0
        composeRule.setContent {
            MyHomeTheme {
                PreferenceOptionRow(
                    title = "Claro",
                    icon = ColorPainter(Color.Magenta),
                    selected = false,
                    onClick = { clicks++ },
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.width(240.dp).testTag("option")
                )
            }
        }

        val row = composeRule.onNodeWithTag("option")
        row.assertWidthIsEqualTo(240.dp).assertHeightIsAtLeast(48.dp)
        composeRule.onAllNodes(hasText("Claro"), useUnmergedTree = true).assertCountEquals(1)

        // The icon and indicator centers are 32 dp and 24 dp from the row edges.
        row.performTouchInput { click(Offset(width * (32f / 240f), center.y)) }
        composeRule.runOnIdle { assertEquals(1, clicks) }
        composeRule.onNodeWithText("Claro", useUnmergedTree = true)
            .performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(2, clicks) }
        row.performTouchInput { click(Offset(width * (216f / 240f), center.y)) }
        composeRule.runOnIdle { assertEquals(3, clicks) }
        row.assertIsNotSelected()
    }

    @Test
    fun narrowRowAtLargeFontScaleDisplaysOptionalDescriptionAndCanOmitIt() {
        val title = "Apariencia de la aplicación"
        val description = "Utiliza la configuración del dispositivo"
        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                MyHomeTheme {
                    Column(Modifier.width(240.dp)) {
                        PreferenceOptionRow(
                            title = title,
                            description = description,
                            icon = ColorPainter(Color.Magenta),
                            selected = true,
                            onClick = {},
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.testTag("with-description")
                        )
                        PreferenceOptionRow(
                            title = "Claro",
                            icon = ColorPainter(Color.Magenta),
                            selected = false,
                            onClick = {},
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.testTag("without-description")
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("with-description")
            .assertWidthIsEqualTo(240.dp)
            .assert(hasText(title) and hasText(description))
        composeRule.onNodeWithText(title, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText(description, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("without-description")
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Text, listOf(AnnotatedString("Claro"))))
    }

    @Test
    fun accessoryFitsNextToTitleAtNormalWidthAndSharesTheRowAction() {
        var clicks = 0
        showRowWithAccessory(widthDp = 360, fontScale = 1f, enabled = true) { clicks++ }

        val title = composeRule.onNodeWithText("Colores propios", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val accessory = composeRule.onNodeWithTag("title-accessory", useUnmergedTree = true)
        val bounds = accessory.assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(bounds.left >= title.right)
        assertTrue(bounds.top < title.bottom && bounds.bottom > title.top)
        composeRule.onNodeWithTag("option-with-accessory").assertHasClickAction()
        composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(1)
        accessory.assertHasNoClickAction().performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun accessoryWrapsAboveDescriptionAtLargeFontScaleAndDisabledRowHasNoAction() {
        var clicks = 0
        showRowWithAccessory(widthDp = 240, fontScale = 2f, enabled = false) { clicks++ }

        val title = composeRule.onNodeWithText("Colores propios", useUnmergedTree = true)
            .assertIsDisplayed().getUnclippedBoundsInRoot()
        val description = composeRule.onNodeWithText("Paleta original", useUnmergedTree = true)
            .assertIsDisplayed().getUnclippedBoundsInRoot()
        val accessory = composeRule.onNodeWithTag("title-accessory", useUnmergedTree = true)
        val bounds = accessory.assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(bounds.top >= title.bottom)
        assertTrue(bounds.bottom <= description.top)
        composeRule.onNodeWithTag("option-with-accessory")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assert(hasText("Colores propios") and hasText("Paleta original"))
            .assertIsSelected()
            .assertIsNotEnabled()
        composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(0)
        accessory.performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(0, clicks) }
    }

    private fun showRowWithAccessory(widthDp: Int, fontScale: Float, enabled: Boolean, onClick: () -> Unit) {
        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                MyHomeTheme {
                    PreferenceOptionRow(
                        title = "Colores propios",
                        description = "Paleta original",
                        icon = ColorPainter(Color.Magenta),
                        selected = true,
                        enabled = enabled,
                        onClick = onClick,
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.width(widthDp.dp).testTag("option-with-accessory"),
                        titleAccessory = {
                            Box(
                                Modifier.size(width = 60.dp, height = 20.dp)
                                    .testTag("title-accessory")
                            )
                        }
                    )
                }
            }
        }
    }

    private data class OptionState(val tag: String, val selected: Boolean, val enabled: Boolean)
}
