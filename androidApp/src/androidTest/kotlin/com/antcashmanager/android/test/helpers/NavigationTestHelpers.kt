package com.antcashmanager.android.test.helpers

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performClick

private const val NAV_TIMEOUT_MS = 5_000L

/**
 * Attende che il nodo con [tag] compaia (le schermate caricano dati in modo asincrono)
 * e ne verifica la visibilità.
 */
fun ComposeTestRule.waitForTag(tag: String) {
    waitUntil(NAV_TIMEOUT_MS) {
        onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }
    onNodeWithTag(tag).assertIsDisplayed()
}

/** Attende che compaia un nodo con il [text] indicato, poi lo tocca. */
fun ComposeTestRule.waitAndClickText(text: String) {
    waitUntil(NAV_TIMEOUT_MS) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
    onNodeWithText(text).performClick()
    waitForIdle()
}

/** Apre la sidebar laterale (hamburger `sidebar_toggle`) e tocca la voce [title]. */
fun ComposeTestRule.openSidebarItem(title: String) {
    onNodeWithTag("sidebar_toggle").performClick()
    waitForIdle()
    waitAndClickText(title)
}
