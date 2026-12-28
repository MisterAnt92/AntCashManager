package com.antcashmanager.android.ui.screen.charts

import com.antcashmanager.architecture.UIEvent
import com.antcashmanager.domain.model.PaymentType

/**
 * UDF Pattern: Events for Charts screen.
 *
 * All user interactions (date range changes, category selection) emit events
 * that the ViewModel processes to update chart state and selection.
 */
sealed class ChartEvent : UIEvent() {
    data class SetDateRangeEvent(
        val from: Long,
        val to: Long,
    ) : ChartEvent()

    data class SetPresetRangeEvent(
        val presetIndex: Int,
    ) : ChartEvent()

    data class SelectChartCategoryEvent(
        val categoryName: String,
        val amount: Double,
        val colorHex: Long,
        val isExpense: Boolean = true,
        val paymentType: PaymentType? = null,
    ) : ChartEvent()

    data object ClearChartSelectionEvent : ChartEvent()

    data object RetryLastOperationEvent : ChartEvent()

    data class SetChartCardsOrderEvent(
        val order: String,
    ) : ChartEvent()

    data class UpdateLocaleEvent(val languageTag: String) : ChartEvent()

    data class LogChartLoadingCompletedEvent(val dataPoints: Int) : ChartEvent()

    data class LogChartItemClickedEvent(
        val chartType: String,
        val category: String,
    ) : ChartEvent()

    data object LogPresetFilterAppliedEvent : ChartEvent()

    data object LogCustomDateFilterAppliedEvent : ChartEvent()

    data object LogChartSharedEvent : ChartEvent()
}
