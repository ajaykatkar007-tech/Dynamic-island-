package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Dynamic Pill", appName)
    }

    @Test
    fun `dashboard triggers island music preview and expands`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dynamic_island_pill").assertIsDisplayed()

        composeRule.onNodeWithTag("trigger_music").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Midnight Horizon").assertIsDisplayed()

        composeRule.onNodeWithTag("dynamic_island_pill").performClick()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("island_music_play_pause").assertIsDisplayed()
    }

    @Test
    fun `navigation switches between Island Modules and Customize tabs`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_modules").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Modules & Privacy").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_customize").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Geometry & Motion").assertIsDisplayed()
    }
}
