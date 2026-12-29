package com.antcashmanager.android.ui.screen.functionalityList

import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import kotlinx.coroutines.flow.update

/**
 * ViewModel della schermata "App functionality". Gestisce l'espansione/chiusura delle
 * categorie (contenuto statico, [FunctionalityListConstant]) e traccia l'apertura della
 * schermata.
 */
internal class FunctionalityListViewModel(
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<FunctionalityListEvent, FunctionalityListState>(FunctionalityListState()) {
    override fun handleEvent(event: FunctionalityListEvent) {
        logDebug("Event: $event")
        when (event) {
            is FunctionalityListEvent.ToggleCategory -> toggleCategory(event.categoryId)
            is FunctionalityListEvent.Opened -> analyticsManager.logEvent(Events.FUNCTIONALITY_LIST_OPENED)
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
