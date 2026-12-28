package com.antcashmanager.android.ui.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.AntCashManagerNavHost
import com.antcashmanager.android.test.base.BaseInstrumentationTest
import com.antcashmanager.android.test.helpers.completeOnboardingPreferences
import com.antcashmanager.android.test.helpers.openSidebarItem
import com.antcashmanager.android.test.helpers.waitForTag
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Navigazione verso le sotto-schermate:
 * - Settings → Display / DataManagement / Profili (Settings si apre dalla sidebar);
 * - Transazioni → Aggiungi / ReceiptScan (dalla barra in basso e dalla barra superiore).
 *
 * Per ogni sotto-schermata verifica: apertura dal punto di ingresso reale, barra in basso
 * nascosta (isSubScreen), ritorno alla schermata precedente con il back di sistema.
 * Solo navigazione: nessuna transazione viene salvata e nessuna impostazione viene modificata.
 */
@RunWith(AndroidJUnit4::class)
class NavigationSubScreensTest : BaseInstrumentationTest() {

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

    private fun openSettings() {
        composeTestRule.openSidebarItem(getString(R.string.common_settings))
        composeTestRule.waitForTag("settings_screen")
    }

    private fun openTransactions() {
        composeTestRule.onNodeWithTag("nav_transactions").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitForTag("transactions_screen")
    }

    /** Tocca una riga di Settings (può essere fuori schermo: scorre fino a vederla). */
    private fun openSettingsRow(title: String) {
        composeTestRule.waitUntil(5_000L) {
            composeTestRule.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(title).performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    /** Back di sistema: stesso percorso di un gesto/tasto Indietro reale. */
    private fun pressSystemBack() {
        composeTestRule.runOnUiThread {
            getActivity().onBackPressedDispatcher.onBackPressed()
        }
        composeTestRule.waitForIdle()
    }

    private fun assertBottomBarHidden() {
        composeTestRule.onNodeWithTag("bottom_nav_bar").assertDoesNotExist()
    }

    // ── Settings → sotto-schermate ──────────────────────────────────────────

    @Test
    fun settingsDisplay_shouldOpen_hideBottomBar_andReturnToSettings() {
        launchApp()
        openSettings()

        openSettingsRow(getString(R.string.settings_display))
        composeTestRule.waitForTag("display_screen")
        assertBottomBarHidden()

        pressSystemBack()
        composeTestRule.waitForTag("settings_screen")
    }

    @Test
    fun settingsDataManagement_shouldOpen_hideBottomBar_andReturnToSettings() {
        launchApp()
        openSettings()

        openSettingsRow(getString(R.string.settings_data_management))
        composeTestRule.waitForTag("settings_data_screen")
        assertBottomBarHidden()

        pressSystemBack()
        composeTestRule.waitForTag("settings_screen")
    }

    @Test
    fun settingsProfiles_shouldOpen_hideBottomBar_andReturnToSettings() {
        launchApp()
        openSettings()

        openSettingsRow(getString(R.string.settings_profiles))
        composeTestRule.waitForTag("profiles_screen")
        assertBottomBarHidden()

        pressSystemBack()
        composeTestRule.waitForTag("settings_screen")
    }

    // ── Transazioni → Aggiungi / ReceiptScan ────────────────────────────────

    @Test
    fun addTransaction_shouldOpen_fromTransactions_hideBottomBar_andReturnToTransactions() {
        launchApp()
        openTransactions()

        composeTestRule
            .onNodeWithContentDescription(getString(R.string.transactions_add))
            .performClick()
        composeTestRule.waitForIdle()

        // Ancora testuale del primo step (selezione categoria) del flusso di aggiunta.
        composeTestRule.waitUntil(5_000L) {
            composeTestRule
                .onAllNodesWithText(getString(R.string.add_transaction_select_category))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule
            .onAllNodesWithText(getString(R.string.add_transaction_select_category))
            .onFirst()
            .assertIsDisplayed()
        assertBottomBarHidden()

        pressSystemBack()
        composeTestRule.waitForTag("transactions_screen")
    }

    @Test
    fun receiptScan_shouldOpen_fromTransactions_hideBottomBar_andReturnToTransactions() {
        launchApp()
        openTransactions()

        composeTestRule
            .onNodeWithContentDescription(getString(R.string.receipt_scan_nav_label))
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitForTag("receipt_scan_screen")
        assertBottomBarHidden()

        pressSystemBack()
        composeTestRule.waitForTag("transactions_screen")
    }
}
