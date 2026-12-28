package com.antcashmanager.android.ui.navigation

import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.AntCashManagerNavHost
import com.antcashmanager.android.test.base.BaseInstrumentationTest
import com.antcashmanager.android.test.helpers.completeOnboardingPreferences
import com.antcashmanager.android.test.helpers.openSidebarItem
import com.antcashmanager.android.test.helpers.waitForTag
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Navigazione tra le sezioni principali, con la struttura reale su telefono:
 * - barra in basso: Home, Charts (solo se abilitato nelle impostazioni), Transactions;
 * - sidebar laterale (hamburger `sidebar_toggle`): Home, Charts, Transactions, Categories, Settings.
 *
 * La barra in basso è nascosta su Categories e Settings: il ritorno avviene dalla sidebar.
 * Solo navigazione: nessun dato viene scritto. Le preferenze di onboarding sono impostate
 * da [completeOnboardingPreferences].
 */
@RunWith(AndroidJUnit4::class)
class NavigationSectionsTest : BaseInstrumentationTest() {

    @Before
    fun setUpOnboarding() {
        completeOnboardingPreferences()
    }

    private fun launchApp() {
        composeTestRule.setContent {
            AntCashManagerTheme {
                AntCashManagerNavHost()
            }
        }
        // La UI (barra, sidebar) compare solo dopo il caricamento iniziale: attendere Home.
        composeTestRule.waitForTag("home_screen")
    }

    /** Tocca un tab della barra in basso (visibile solo dove la barra è mostrata). */
    private fun openFromBottomBar(navTag: String) {
        composeTestRule.onNodeWithTag(navTag).performClick()
        composeTestRule.waitForIdle()
    }

    private fun isChartsTabEnabled(): Boolean =
        composeTestRule
            .onAllNodesWithTag("nav_charts")
            .fetchSemanticsNodes()
            .isNotEmpty()

    @Test
    fun home_shouldBeDisplayed_whenAppStarts() {
        launchApp()

        composeTestRule.waitForTag("home_screen")
        composeTestRule.waitForTag("bottom_nav_bar")
    }

    @Test
    fun transactions_shouldOpen_fromBottomBar_andReturnHome() {
        launchApp()

        openFromBottomBar("nav_transactions")
        composeTestRule.waitForTag("transactions_screen")
        composeTestRule.waitForTag("bottom_nav_bar")

        openFromBottomBar("nav_home")
        composeTestRule.waitForTag("home_screen")
    }

    @Test
    fun charts_shouldOpen_fromBottomBar_andReturnHome_whenEnabled() {
        launchApp()
        assumeTrue("Tab Charts disabilitato nelle impostazioni: test saltato", isChartsTabEnabled())

        openFromBottomBar("nav_charts")
        composeTestRule.waitForTag("charts_screen")

        openFromBottomBar("nav_home")
        composeTestRule.waitForTag("home_screen")
    }

    @Test
    fun categories_shouldOpen_fromSidebar_hideBottomBar_andReturnHome() {
        launchApp()

        composeTestRule.openSidebarItem(getString(R.string.common_categories))
        composeTestRule.waitForTag("categories_screen")
        composeTestRule.onNodeWithTag("bottom_nav_bar").assertDoesNotExist()

        composeTestRule.openSidebarItem(getString(R.string.common_home))
        composeTestRule.waitForTag("home_screen")
    }

    @Test
    fun settings_shouldOpen_fromSidebar_hideBottomBar_andReturnHome() {
        launchApp()

        composeTestRule.openSidebarItem(getString(R.string.common_settings))
        composeTestRule.waitForTag("settings_screen")
        composeTestRule.onNodeWithTag("bottom_nav_bar").assertDoesNotExist()

        composeTestRule.openSidebarItem(getString(R.string.common_home))
        composeTestRule.waitForTag("home_screen")
    }

    @Test
    fun allSections_shouldBeReachable_inSequence() {
        launchApp()

        openFromBottomBar("nav_transactions")
        composeTestRule.waitForTag("transactions_screen")

        composeTestRule.openSidebarItem(getString(R.string.common_categories))
        composeTestRule.waitForTag("categories_screen")

        composeTestRule.openSidebarItem(getString(R.string.common_settings))
        composeTestRule.waitForTag("settings_screen")

        composeTestRule.openSidebarItem(getString(R.string.common_home))
        composeTestRule.waitForTag("home_screen")
    }
}
