package com.antcashmanager.android.domain.usecase.widget

import android.os.Bundle
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Parametri del tap su un widget: evento di apertura e azione tracciata. */
data class TrackWidgetTapParams(
    val openedEvent: String,
    val action: String,
)

/**
 * Traccia il tap su un widget della home: registra l'evento di apertura e l'azione eseguita.
 * I widget Glance non hanno un ViewModel, quindi l'analytics passa da questo use case.
 */
class TrackWidgetTapUseCase(
    private val analyticsManager: AnalyticsManager,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<TrackWidgetTapParams, Unit>(dispatcher) {
    override suspend fun execute(params: TrackWidgetTapParams) {
        analyticsManager.logEvent(params.openedEvent)
        analyticsManager.logEvent(
            "widget_tap_action_triggered",
            Bundle().apply { putString("action", params.action) },
        )
    }
}
