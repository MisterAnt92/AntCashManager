package com.antcashmanager.android.ui.screen.functionalityPrompt

import com.antcashmanager.architecture.UIState

/**
 * UI state for the one-time "discover the app functionality" prompt dialog.
 *
 * [isResolved] turns true as soon as the prompt decision is final (nothing to show, or the user
 * has already answered), without waiting for the persisted flag's DataStore round-trip — callers
 * that must sequence after this prompt (e.g. the GDPR consent dialog) should gate on it instead
 * of on the persisted flag.
 */
data class FunctionalityPromptState(
    val shouldShowPrompt: Boolean = false,
    val isResolved: Boolean = false,
) : UIState()
