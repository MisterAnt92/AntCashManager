package com.antcashmanager.android.domain.usecase.widget

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import io.mockk.mockk
import io.mockk.verifyOrder
import org.junit.Before
import org.junit.Test

class TrackWidgetTapUseCaseTest : BaseUnitTest() {
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var useCase: TrackWidgetTapUseCase

    @Before
    fun setUp() {
        analyticsManager = mockk(relaxed = true)
        useCase = TrackWidgetTapUseCase(analyticsManager, testDispatcher)
    }

    @Test
    fun invoke_shouldLogOpenedEventThenTapAction_whenWidgetTapped() = runViewModelTest {
        useCase(TrackWidgetTapParams(openedEvent = "widget_recent_transactions_opened", action = "view_recent"))

        verifyOrder {
            analyticsManager.logEvent("widget_recent_transactions_opened", any())
            analyticsManager.logEvent("widget_tap_action_triggered", any())
        }
    }
}
