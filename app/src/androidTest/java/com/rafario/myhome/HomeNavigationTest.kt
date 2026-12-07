package com.rafario.myhome

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeIsSelectedAndFutureDestinationsAreUnavailable() {
        val navigationLabel = composeRule.activity.getString(R.string.accessibility_main_navigation)
        val inNavigationBar = hasAnyAncestor(hasContentDescription(navigationLabel))
        val homeLabel = composeRule.activity.getString(R.string.navigation_home)
        val unavailable = composeRule.activity.getString(R.string.common_not_available)

        composeRule.onNode(inNavigationBar and hasText(homeLabel))
            .assertIsDisplayed()
            .assertIsSelected()

        val futureDestinations = listOf(
            R.string.navigation_shopping,
            R.string.navigation_food,
            R.string.navigation_household,
        )
        for (destination in futureDestinations) {
            val label = composeRule.activity.getString(destination)
            composeRule.onNode(inNavigationBar and hasText(label))
                .assertIsDisplayed()
                .assertIsNotEnabled()
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, unavailable))
                .assertHasNoClickAction()
        }
    }

    @Test
    fun settingsReturnsHomeWithVisibleBackButton() {
        openSettings()

        val back = composeRule.activity.getString(R.string.common_back_action)
        composeRule.onNodeWithText(back).assertIsDisplayed().performClick()

        assertHomeIsDisplayed()
    }

    @Test
    fun settingsReturnsHomeWithSystemBack() {
        openSettings()

        pressBack()

        assertHomeIsDisplayed()
    }

    @Test
    fun settingsRemainsVisibleAfterActivityRecreation() {
        openSettings()

        composeRule.activityRule.scenario.recreate()

        val back = composeRule.activity.getString(R.string.common_back_action)
        composeRule.onNodeWithText(back).assertIsDisplayed()
        val settings = composeRule.activity.getString(R.string.common_settings)
        composeRule.onNodeWithText(settings).assertIsDisplayed()
    }

    private fun openSettings() {
        val settings = composeRule.activity.getString(R.string.common_settings)
        composeRule.onNodeWithText(settings).assertIsDisplayed().performClick()

        val back = composeRule.activity.getString(R.string.common_back_action)
        composeRule.onNodeWithText(back).assertIsDisplayed()
        composeRule.onNodeWithText(settings).assertIsDisplayed()
    }

    private fun assertHomeIsDisplayed() {
        val homeWelcome = composeRule.activity.getString(R.string.home_welcome_title)
        composeRule.onNodeWithText(homeWelcome).assertIsDisplayed()

        val back = composeRule.activity.getString(R.string.common_back_action)
        composeRule.onNodeWithText(back).assertDoesNotExist()
    }
}
