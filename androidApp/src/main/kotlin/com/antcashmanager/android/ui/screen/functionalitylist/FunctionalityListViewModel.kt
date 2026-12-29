package com.antcashmanager.android.ui.screen.functionalitylist

import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import kotlinx.coroutines.flow.update

/**
 * ViewModel della schermata "App functionality". Gestisce solo l'espansione/chiusura
 * delle categorie: il contenuto è statico ([FunctionalityListConstant]), nessun UseCase necessario.
 */
internal class FunctionalityListViewModel :
    AndroidBaseViewModel<FunctionalityListEvent, FunctionalityListState>(FunctionalityListState()) {
    override fun handleEvent(event: FunctionalityListEvent) {
        logDebug("Event: $event")
        when (event) {
            is FunctionalityListEvent.ToggleCategory -> toggleCategory(event.categoryId)
        }
    }

    private fun toggleCategory(categoryId: String) {
        _state.update { current ->
            val expanded = current.expandedCategoryIds
            current.copy(
                expandedCategoryIds =
                    if (categoryId in expanded) expanded - categoryId else expanded + categoryId,
            )
        }
    }
}
