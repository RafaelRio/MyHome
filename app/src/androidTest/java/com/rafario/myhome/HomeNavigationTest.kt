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
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import com.rafario.myhome.feature.settings.data.DataStoreAppearancePreferencesRepository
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
    fun settingsShowsStoredPreferencesAcrossRecreationAndReentry() {
        val dataStore = composeRule.activity.applicationContext.appearanceDataStore
        val repository = DataStoreAppearancePreferencesRepository(dataStore)
        val initialPreferences = runBlocking { withTimeout(5_000) { dataStore.data.first() } }
        try {
            val storedPreferences = runBlocking {
                withTimeout(5_000) {
                    repository.updateThemeMode(ThemeMode.Dark).getOrThrow()
                    repository.updateColorSource(ColorSource.Dynamic).getOrThrow()
                    dataStore.data.first()
                }
            }
            openSettings()
            val radioRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
            val dark = composeRule.activity.getString(R.string.settings_theme_dark_label)
            val dynamic = composeRule.activity.getString(R.string.settings_color_source_dynamic_label)
            val own = composeRule.activity.getString(R.string.settings_color_source_own_label)
            val source = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamic else own
            val darkRow = composeRule.onNode(radioRole and hasText(dark))
            val sourceRow = composeRule.onNode(radioRole and hasText(source))
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodes(radioRole and isSelected() and hasText(dark))
                    .fetchSemanticsNodes().size == 1
            }
            sourceRow.assertIsSelected()
            composeRule.onAllNodes(radioRole).assertCountEquals(5)

            composeRule.activityRule.scenario.recreate()

            darkRow.assertIsSelected()
            sourceRow.assertIsSelected()
            composeRule.onAllNodes(radioRole and isSelected()).assertCountEquals(2)
            backToHomeButton().performScrollTo().performClick()
            assertHomeIsDisplayed()
            openSettings()
            darkRow.assertIsSelected()
            sourceRow.assertIsSelected()
            assertEquals(storedPreferences, runBlocking { withTimeout(5_000) { dataStore.data.first() } })
        } finally {
            runBlocking { withTimeout(5_000) { dataStore.updateData { initialPreferences } } }
        }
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
