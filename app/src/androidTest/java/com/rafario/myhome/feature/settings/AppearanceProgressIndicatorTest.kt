package com.rafario.myhome.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.R
import com.rafario.myhome.feature.settings.presentation.components.AppearanceProgressIndicator
import com.rafario.myhome.ui.theme.MyHomeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceProgressIndicatorTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loadingAndSavingUseASinglePoliteStatusAtLargeFontScale() {
        val message = mutableStateOf(R.string.settings_appearance_loading_message)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val loadingText = context.getString(R.string.settings_appearance_loading_message)
        val savingText = context.getString(R.string.settings_appearance_saving_message)
        val politeStatus = SemanticsMatcher.expectValue(
            SemanticsProperties.LiveRegion,
            LiveRegionMode.Polite
        )

        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                MyHomeTheme {
                    Box(Modifier.width(240.dp)) {
                        AppearanceProgressIndicator(message = stringResource(message.value))
                    }
                }
            }
        }

        composeRule.onNodeWithText(loadingText).assertIsDisplayed()
            .assert(politeStatus).assertHasNoClickAction()
        composeRule.runOnIdle { message.value = R.string.settings_appearance_saving_message }
        composeRule.onNodeWithText(loadingText).assertDoesNotExist()
        composeRule.onNodeWithText(savingText).assertIsDisplayed()
            .assert(politeStatus).assertHasNoClickAction()
        composeRule.onAllNodes(politeStatus).assertCountEquals(1)
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)
        ).assertCountEquals(0)
    }
}
