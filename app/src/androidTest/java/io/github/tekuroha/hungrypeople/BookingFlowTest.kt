package io.github.tekuroha.hungrypeople

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookingFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun demoBookingHasReviewAndExplicitOutcome() {
        composeRule.onNodeWithTag("tab_book").performClick()
        composeRule.onNodeWithText("CONTINUE").performClick()

        val fields = composeRule.onAllNodes(hasSetTextAction())
        fields[0].performTextInput("Alex")
        fields[1].performTextInput("alex@example.com")
        fields[2].performTextInput("+40 729 131 637")
        fields[2].performImeAction()

        composeRule.onNodeWithText("REVIEW REQUEST").performScrollTo().performClick()
        composeRule.onNodeWithText("SEND REQUEST").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("DEMO MODE").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("DEMO MODE").assertIsDisplayed()
        composeRule.onNodeWithText("EDIT REQUEST").performClick()
        composeRule.onNodeWithText("YOUR DETAILS").assertIsDisplayed()
    }
}
