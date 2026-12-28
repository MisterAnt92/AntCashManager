package com.antcashmanager.android.domain.usecase.widget

import com.antcashmanager.domain.service.WidgetUpdateNotifier
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Notifica ai widget della home screen che le transazioni o l'aspetto sono cambiati,
 * così da ricaricarsi.
 */
class NotifyWidgetsTransactionsChangedUseCase(
    private val widgetUpdateNotifier: WidgetUpdateNotifier,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Unit>(dispatcher) {
    override suspend fun execute(params: Unit) {
        widgetUpdateNotifier.notifyTransactionsChanged()
    }
}
