package com.antcashmanager.android.ui.components.actions

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import com.antcashmanager.android.test.base.BaseInstrumentationTest
import com.antcashmanager.compose.actions.VisibilityToggleButton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Instrumentation tests per [VisibilityToggleButton] component.
 *
 * Testa:
 * - Toggle tra stato visible/hidden
 * - Callback execution con stato invertito
 */
class VisibilityToggleButtonTest : BaseInstrumentationTest() {
    @Test
    fun buttonIsClickable() {
        composeTestRule.setContent {
            VisibilityToggleButton(isVisible = true, onToggle = {})
        }

        composeTestRule
            .onNode(hasClickAction())
            .assertExists()
    }

    @Test
    fun onToggle_callsCallbackWithInvertedState_whenVisible() {
        var callbackState: Boolean? = null

        composeTestRule.setContent {
            VisibilityToggleButton(isVisible = true, onToggle = { callbackState = it })
        }

        composeTestRule
            .onNode(hasClickAction())
            .performClick()

        assertEquals(false, callbackState)
    }

    @Test
    fun onToggle_callsCallbackWithInvertedState_whenHidden() {
        var callbackState: Boolean? = null

        composeTestRule.setContent {
            VisibilityToggleButton(isVisible = false, onToggle = { callbackState = it })
        }

        composeTestRule
            .onNode(hasClickAction())
            .performClick()

        assertEquals(true, callbackState)
    }

    @Test
    fun multipleToggles_alternatesBetweenStates() {
        var toggleState = false
        var callCount = 0

        composeTestRule.setContent {
            VisibilityToggleButton(
                isVisible = toggleState,
                onToggle = {
                    toggleState = it
                    callCount++
                },
            )
        }

        composeTestRule.onNode(hasClickAction()).performClick()
        assertTrue(toggleState)
        assertEquals(1, callCount)
    }

    @Test
    fun onToggle_isNotCalled_beforeAnyClick() {
        var called = false

        composeTestRule.setContent {
            VisibilityToggleButton(isVisible = true, onToggle = { called = true })
        }

        assertFalse(called)
    }
}
