package com.antcashmanager.android.ui.screen.functionalityPrompt

import com.antcashmanager.architecture.UIEvent

sealed class FunctionalityPromptEvent : UIEvent() {
    /** Evaluated once on first launch (or upgrade); applies the "existing user" safeguard. */
    data object CheckPrompt : FunctionalityPromptEvent()

    /** User chose to view the app functionality list. */
    data object Accept : FunctionalityPromptEvent()

    /** User dismissed the prompt without viewing the list. */
    data object Dismiss : FunctionalityPromptEvent()
}
