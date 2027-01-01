package com.rafario.myhome.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.feature.settings.presentation.components.AppearanceErrorCard
import com.rafario.myhome.feature.settings.presentation.components.AppearanceErrorVariant
import com.rafario.myhome.ui.theme.MyHomeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceErrorCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun readErrorInLightTheme() = assertErrorCard(AppearanceErrorVariant.Read, darkTheme = false)

    @Test
    fun readErrorInDarkTheme() = assertErrorCard(AppearanceErrorVariant.Read, darkTheme = true)

    @Test
    fun writeErrorInLightTheme() = assertErrorCard(AppearanceErrorVariant.Write, darkTheme = false)

    @Test
    fun writeErrorInDarkTheme() = assertErrorCard(AppearanceErrorVariant.Write, darkTheme = true)

    private fun assertErrorCard(variant: AppearanceErrorVariant, darkTheme: Boolean) {
        val (title, description, retry) = when (variant) {
            AppearanceErrorVariant.Read -> Triple(
                R.string.settings_appearance_read_error_title,
                R.string.settings_appearance_read_error_description,
                R.string.settings_appearance_read_retry_action
            )
            AppearanceErrorVariant.Write -> Triple(
                R.string.settings_appearance_write_error_title,
                R.string.settings_appearance_write_error_description,
                R.string.settings_appearance_write_retry_action
            )
        }
        var retries = 0
        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                MyHomeTheme(darkTheme = darkTheme) {
                    Box(Modifier.width(240.dp)) {
                        AppearanceErrorCard(
                            title = stringResource(title),
                            description = stringResource(description),
                            retryLabel = stringResource(retry),
                            variant = variant,
                            onRetry = { retries++ }
                        )
                    }
                }
            }
        }

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNode(hasText(context.getString(title)) and isHeading()).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(description)).assertIsDisplayed()
        composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(1)
        val button = composeRule.onNode(hasText(context.getString(retry)) and hasClickAction())
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsAtLeast(48.dp)
        val bounds = button.getUnclippedBoundsInRoot()
        assertTrue(bounds.right - bounds.left >= 48.dp)

        composeRule.runOnIdle { assertEquals(0, retries) }
        button.performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(1, retries) }
        button.performTouchInput { click() }
        composeRule.runOnIdle { assertEquals(2, retries) }
    }
}
