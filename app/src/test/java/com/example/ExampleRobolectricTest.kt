package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenAndNavigationSmokeTest() {
        // Verify Home screen cards render without crashing
        composeRule.onNodeWithTag("new_video_card").assertIsDisplayed()
        composeRule.onNodeWithTag("edit_photo_card").assertIsDisplayed()

        // Navigate to All Tools
        composeRule.onNodeWithTag("tool_all").performClick()
        composeRule.onNodeWithTag("all_tools_new_project_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("all_tools_back_btn").performClick()

        // Navigate to Settings
        composeRule.onNodeWithTag("home_settings_btn").performClick()
        composeRule.onNodeWithTag("lang_chip_en").assertIsDisplayed()
        composeRule.onNodeWithTag("clear_cache_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_back_btn").performClick()

        // Create blank project and verify Editor + Export sheet
        composeRule.onNodeWithTag("new_video_card").performClick()
        composeRule.onNodeWithTag("blank_project_dialog_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(hasTestTag("editor_play_pause_btn")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("editor_play_pause_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("editor_export_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(hasTestTag("export_res_1080P")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("export_res_1080P").assertIsDisplayed()
    }
}
