package com.rafario.myhome.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafario.myhome.feature.settings.presentation.components.OwnColorPaletteSwatch
import com.rafario.myhome.ui.theme.DarkPrimary
import com.rafario.myhome.ui.theme.DarkPrimaryContainer
import com.rafario.myhome.ui.theme.DarkSurfaceContainerHighest
import com.rafario.myhome.ui.theme.LightPrimary
import com.rafario.myhome.ui.theme.LightPrimaryContainer
import com.rafario.myhome.ui.theme.LightSurfaceContainerHighest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OwnColorPaletteSwatchTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun lightSwatchKeepsBrandDotsAndUsesTheActiveCapsuleColor() {
        assertSwatchColors(
            darkTheme = false,
            brandColors = listOf(LightPrimary, LightPrimaryContainer, LightSurfaceContainerHighest),
            capsuleColor = Color.Red
        )
    }

    @Test
    fun darkSwatchKeepsBrandDotsAndUsesTheActiveCapsuleColor() {
        assertSwatchColors(
            darkTheme = true,
            brandColors = listOf(DarkPrimary, DarkPrimaryContainer, DarkSurfaceContainerHighest),
            capsuleColor = Color.Blue
        )
    }

    private fun assertSwatchColors(darkTheme: Boolean, brandColors: List<Color>, capsuleColor: Color) {
        val backdrop = Color.Black
        composeRule.setContent {
            val scheme = if (darkTheme) {
                darkColorScheme(
                    primary = Color.Magenta,
                    primaryContainer = Color.Yellow,
                    surfaceContainerHighest = Color.Cyan,
                    surfaceContainerLowest = Color.Green,
                    surfaceContainerLow = capsuleColor
                )
            } else {
                lightColorScheme(
                    primary = Color.Magenta,
                    primaryContainer = Color.Yellow,
                    surfaceContainerHighest = Color.Cyan,
                    surfaceContainerLowest = capsuleColor,
                    surfaceContainerLow = Color.Green
                )
            }
            MaterialTheme(colorScheme = scheme) {
                Box(Modifier.background(backdrop)) {
                    OwnColorPaletteSwatch(darkTheme, Modifier.testTag("own-color-swatch"))
                }
            }
        }

        val swatch = composeRule.onNodeWithTag("own-color-swatch")
            .assertHasNoClickAction()
        val bounds = swatch.getUnclippedBoundsInRoot()
        // Each dot, gap and padding is rounded separately to physical pixels.
        assertTrue((bounds.right.value - bounds.left.value) in 58f..62f)
        assertTrue((bounds.bottom.value - bounds.top.value) in 18f..22f)
        val pixels = swatch.captureToImage().toPixelMap()
        val centerY = pixels.height / 2
        // Sample each dot center and the midpoint of the gap between the first two dots.
        val dots = listOf(14, 30, 46).map { x ->
            pixels[x * pixels.width / 60, centerY].toArgb()
        }
        assertEquals(brandColors.map { it.toArgb() }, dots)
        val capsulePixel = pixels[22 * pixels.width / 60, centerY].toArgb()
        assertEquals(capsuleColor.copy(alpha = 0.8f).compositeOver(backdrop).toArgb(), capsulePixel)
    }
}
