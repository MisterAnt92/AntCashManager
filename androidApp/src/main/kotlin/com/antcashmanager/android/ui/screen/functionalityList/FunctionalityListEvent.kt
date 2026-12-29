package com.antcashmanager.android.ui.screen.functionalityList

import com.antcashmanager.architecture.UIEvent

/** Eventi della schermata "App functionality". */
internal sealed class FunctionalityListEvent : UIEvent() {
    /** Espande o richiude la categoria [categoryId]. */
    data class ToggleCategory(val categoryId: String) : FunctionalityListEvent()

    /** La schermata è stata aperta (da sidebar o dal prompt one-time): traccia l'analytics. */
    data object Opened : FunctionalityListEvent()
}
