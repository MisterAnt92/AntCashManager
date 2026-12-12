package com.antcashmanager.android.ui.screen.charts

import com.antcashmanager.architecture.ErrorState
import com.antcashmanager.architecture.UIState
import com.antcashmanager.android.ui.screen.charts.view.ChartDetailsData
import com.antcashmanager.domain.usecase.transaction.DateRange

/**
 * UDF Pattern: Consolidated state for Charts screen.
 *
 * Combines all chart screen state into a single data class for predictable state management
 * and easier testing.
 */
data class ChartsState(
    val dateRange: DateRange = DateRange(0L, 0L),
    val selectedPresetIndex: Int = 1,
    val selectedChartDetails: ChartDetailsData? = null,
    val chartData: ChartData = ChartData(),
    // Error handling (FASE 5: Error Feedback UX)
    val errorState: ErrorState = ErrorState(),
    override val isLoading: Boolean = false,
    val chartsZoomEnabled: Boolean = false,
    val chartsCardOrder: String = ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER,
) : UIState()
