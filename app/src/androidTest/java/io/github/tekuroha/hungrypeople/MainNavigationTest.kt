package io.github.tekuroha.hungrypeople

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun systemBackReturnsToHome() {
        composeRule.onNodeWithTag("tab_menu").performClick()
        Espresso.pressBack()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("A TABLE FOR", substring = true).assertIsDisplayed()
    }

    @Test
    fun menuScrollPositionSurvivesTabSwitch() {
        composeRule.onNodeWithTag("tab_menu").performClick()
        composeRule.onNodeWithTag("menu_list").performScrollToIndex(4)
        composeRule.onNodeWithText("Clam Chowder").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.onNodeWithTag("tab_menu").performClick()
        composeRule.onNodeWithText("Clam Chowder").assertIsDisplayed()
    }

    @Test
    fun menuSelectionSurvivesTabSwitch() {
        composeRule.onNodeWithTag("tab_menu").performClick()
        composeRule.onNodeWithText("DESSERT").performClick()
        composeRule.onNodeWithText("A SWEET FINISH").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.onNodeWithTag("tab_menu").performClick()
        composeRule.onNodeWithText("A SWEET FINISH").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationExposesEveryPrimaryDestination() {
        composeRule.onNodeWithText("A TABLE FOR", substring = true).assertIsDisplayed()

        composeRule.onNodeWithTag("tab_menu").performClick()
        composeRule.onNodeWithText("Search dishes, ingredients…").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_book").performClick()
        composeRule.onNodeWithText("WHEN ARE YOU COMING?").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_about").performClick()
        composeRule.onNodeWithText("OUR STORY").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.onNodeWithText("A TABLE FOR", substring = true).assertIsDisplayed()
    }
}
