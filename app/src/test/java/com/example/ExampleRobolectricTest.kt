package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
    fun readStringFromContext_returnsLupaOs() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("HyperSearch", appName)
    }

    @Test
    fun spotlightScreen_displaysSearchAndInstantCalculator() {
        composeRule.onNodeWithTag("spotlight_search_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("close_spotlight_button").assertIsDisplayed()
        composeRule.onNodeWithTag("category_chip_system").assertIsDisplayed()

        composeRule.onNodeWithTag("search_input_field").performTextInput("25*4")
        composeRule.onNodeWithTag("calculator_result_card").assertIsDisplayed()
        composeRule.onNodeWithText("= 100").assertIsDisplayed()

        composeRule.onNodeWithTag("clear_search_button").performClick()
        composeRule.onNodeWithTag("search_input_field").performTextInput("wifi")
        composeRule.onNodeWithTag("system_result_wifi").assertIsDisplayed()
        composeRule.onNodeWithTag("web_search_fallback_card").assertDoesNotExist()
    }
}
