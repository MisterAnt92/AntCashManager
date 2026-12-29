package com.antcashmanager.android.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.antcashmanager.android.navigation.AntCashManagerNavHost
import com.antcashmanager.android.test.base.BaseInstrumentationTest
import com.antcashmanager.compose.theme.AntCashManagerTheme
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Integration tests for Home Screen search: icon toggle and search input visibility.
 *
 * Filtering/debounce/suggestion logic is covered by unit tests
 * (HomeViewModelSearchTest, FilterTransactionsUseCaseTest), not here.
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenSearchIntegrationTest : BaseInstrumentationTest() {
    @Test
    fun homeScreen_shouldDisplayWithoutSearchExpanded() {
        composeTestRule.setContent {
            AntCashManagerTheme {
                AntCashManagerNavHost()
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("home_screen")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("search_input")
            .assertDoesNotExist()
    }

    @Test
    fun homeScreen_clickingSearchIcon_shouldShowSearchComponent() {
        composeTestRule.setContent {
            AntCashManagerTheme {
                AntCashManagerNavHost()
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("search_input")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithTag("header_search_icon")
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("search_input")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("search_clear_button")
            .assertDoesNotExist()
    }
}
