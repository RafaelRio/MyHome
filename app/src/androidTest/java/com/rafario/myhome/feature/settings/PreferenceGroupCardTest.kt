package com.rafario.myhome.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafario.myhome.feature.settings.presentation.components.PreferenceGroupCard
import com.rafario.myhome.ui.theme.MyHomeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreferenceGroupCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cardHonorsCallerWidthAndExposesTitleAndSlotContentAtLargeFontScale() {
        val title = "Tema de la aplicación"
        val content = "Contenido de prueba"

        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                MyHomeTheme {
                    Box(Modifier.width(280.dp)) {
                        PreferenceGroupCard(
                            title = title,
                            modifier = Modifier.width(240.dp).testTag("preference-group"),
                        ) {
                            Text(content)
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("preference-group").assertWidthIsEqualTo(240.dp)
        composeRule.onNode(hasText(title) and isHeading())
            .assertIsDisplayed()
            .assertHasNoClickAction()
        composeRule.onNodeWithText(content).assertIsDisplayed()
    }
}
