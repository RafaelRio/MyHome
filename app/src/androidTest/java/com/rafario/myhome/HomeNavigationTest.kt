package com.rafario.myhome

import android.os.Build
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafario.myhome.feature.settings.data.appearanceDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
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

        backToHomeButton()
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertTouchWidthIsEqualTo(48.dp)
            .assertTouchHeightIsEqualTo(48.dp)
            .performClick()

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

        assertSettingsIsDisplayed()
    }

    @Test
    fun temporaryAppearanceSelectionsStayIndependentAcrossRecreationWithoutChangingStoredPreferences() {
        val dataStore = composeRule.activity.applicationContext.appearanceDataStore
        val initialPreferences = runBlocking { withTimeout(5_000) { dataStore.data.first() } }
        openSettings()

        val radioRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        val automatic = composeRule.activity.getString(R.string.settings_theme_system_label)
        val dark = composeRule.activity.getString(R.string.settings_theme_dark_label)
        val own = composeRule.activity.getString(R.string.settings_color_source_own_label)
        val dynamic = composeRule.activity.getString(R.string.settings_color_source_dynamic_label)
        val darkRow = composeRule.onNode(radioRole and hasText(dark))
        val ownRow = composeRule.onNode(radioRole and hasText(own))
        val dynamicRow = composeRule.onNode(radioRole and hasText(dynamic))

        composeRule.onAllNodes(radioRole).assertCountEquals(5)
        composeRule.onNode(radioRole and hasText(automatic)).assertIsSelected()
        ownRow.assertIsSelected()
        darkRow.performScrollTo().assertIsDisplayed().performClick()
        darkRow.assertIsSelected()
        ownRow.assertIsSelected()

        dynamicRow.performScrollTo().assertIsDisplayed()
        val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val expectedSource = if (dynamicAvailable) {
            dynamicRow.assertHasClickAction().performClick()
            ownRow.assertIsNotSelected()
            dynamicRow
        } else {
            val reason = composeRule.activity.getString(
                R.string.settings_color_source_dynamic_unavailable_description
            )
            dynamicRow.assertIsNotEnabled().assertHasNoClickAction()
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, reason))
            composeRule.onNodeWithText(reason).performScrollTo().assertIsDisplayed()
            ownRow
        }
        expectedSource.assertIsSelected()
        darkRow.assertIsSelected()
        composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(2)

        composeRule.activityRule.scenario.recreate()

        darkRow.assertIsSelected()
        expectedSource.assertIsSelected()
        composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(2)
        assertEquals(initialPreferences, runBlocking { withTimeout(5_000) { dataStore.data.first() } })

        backToHomeButton().performScrollTo().performClick()
        assertHomeIsDisplayed()
        openSettings()
        composeRule.onNode(radioRole and hasText(automatic)).assertIsSelected()
        ownRow.assertIsSelected()
    }

    private fun openSettings() {
        val settings = composeRule.activity.getString(R.string.common_settings)
        composeRule.onNodeWithText(settings).assertIsDisplayed().performClick()

        assertSettingsIsDisplayed()
    }

    private fun assertHomeIsDisplayed() {
        val homeWelcome = composeRule.activity.getString(R.string.home_welcome_title)
        composeRule.onNodeWithText(homeWelcome).assertIsDisplayed()

        backToHomeButton().assertDoesNotExist()
    }

    private fun assertSettingsIsDisplayed() {
        val settings = composeRule.activity.getString(R.string.common_settings)
        val appearance = composeRule.activity.getString(R.string.settings_appearance_title)
        val description = composeRule.activity.getString(R.string.settings_appearance_description)

        composeRule.onNode(hasText(settings) and isHeading()).assertIsDisplayed()
        composeRule.onNode(hasText(appearance) and isHeading()).assertIsDisplayed()
        composeRule.onNodeWithText(description).assertIsDisplayed()
        backToHomeButton().assertIsDisplayed()
    }

    private fun backToHomeButton() = composeRule.onNodeWithContentDescription(
        composeRule.activity.getString(R.string.accessibility_back_to_home_content_description),
    )
}
