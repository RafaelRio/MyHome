package com.rafario.myhome.feature.settings

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.feature.settings.presentation.components.AppearanceLoadingSkeleton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceLoadingSkeletonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun narrowSkeletonShowsFivePlaceholdersAndOnlyExposesTheGroupHeadings() {
        val iconBlockColor = Color.Magenta
        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                MaterialTheme(colorScheme = lightColorScheme(surfaceContainerHigh = iconBlockColor)) {
                    AppearanceLoadingSkeleton(
                        darkTheme = false,
                        modifier = Modifier.width(240.dp).testTag("appearance-skeleton")
                    )
                }
            }
        }

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        listOf(R.string.settings_theme_title, R.string.settings_color_source_title).forEach { id ->
            composeRule.onNode(hasText(context.getString(id)) and isHeading())
                .assertIsDisplayed()
                .assertHasNoClickAction()
        }
        composeRule.onAllNodes(isHeading()).assertCountEquals(2)
        composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(0)
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Role) or
                SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected),
            useUnmergedTree = true
        ).assertCountEquals(0)

        val pixels = composeRule.onNodeWithTag("appearance-skeleton")
            .assertWidthIsEqualTo(240.dp)
            .captureToImage().toPixelMap()
        // Scan vertically through the centers of the five decorative icon blocks.
        val iconCenterX = pixels.width * 48 / 240
        val expected = iconBlockColor.toArgb()
        val blockStarts = (0 until pixels.height).count { y ->
            pixels[iconCenterX, y].toArgb() == expected &&
                (y == 0 || pixels[iconCenterX, y - 1].toArgb() != expected)
        }
        assertEquals(5, blockStarts)
    }
}
