package com.antcashmanager.android.ui.screen.functionalityList

import com.antcashmanager.architecture.UIState

/**
 * Stato della schermata "App functionality": quali categorie sono espanse.
 * L'elenco delle categorie è statico ([FunctionalityListConstant]), non fa parte dello state.
 */
internal data class FunctionalityListState(
    val expandedCategoryIds: Set<String> = emptySet(),
) : UIState()
