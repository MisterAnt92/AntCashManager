package com.antcashmanager.android.ui.settingsDisplay

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.EngagementTracker
import com.antcashmanager.android.testutil.FakeSettingsRepository
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayEvent
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayViewModel
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.service.WidgetUpdateNotifier
import com.antcashmanager.android.domain.usecase.widget.NotifyWidgetsTransactionsChangedUseCase
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DisplayViewModelTest : BaseUnitTest() {
    private lateinit var fakeSettingsRepo: FakeSettingsRepository
    private lateinit var fakeWidgetUpdateNotifier: FakeWidgetUpdateNotifier
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var engagementTracker: EngagementTracker
    private lateinit var viewModel: DisplayViewModel

    @Before
    fun setup() {
        fakeSettingsRepo = FakeSettingsRepository()
        fakeWidgetUpdateNotifier = FakeWidgetUpdateNotifier()
        analyticsManager = mockk(relaxed = true)
        engagementTracker = mockk(relaxed = true)
        viewModel = DisplayViewModel(
            fakeSettingsRepo,
            NotifyWidgetsTransactionsChangedUseCase(fakeWidgetUpdateNotifier, testDispatcher),
            analyticsManager,
            engagementTracker,
        )
    }

    // --- Default state ---

    @Test
    fun state_shouldExposeDefaults_whenViewModelIsCreated() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            assertEquals("€", viewModel.state.value.currencySymbol)
            assertEquals(2, viewModel.state.value.decimalDigits)
            assertEquals(",", viewModel.state.value.decimalSeparator)
            assertEquals("", viewModel.state.value.thousandsSeparator)

            collectJob.cancel()
        }

    @Test
    fun state_shouldExposeWidgetDefaults_whenViewModelIsCreated() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            assertEquals(0xFFFFFFFFL, viewModel.state.value.widgetBackgroundColor)
            assertEquals(100, viewModel.state.value.widgetOpacity)

            collectJob.cancel()
        }

    // --- Currency & formatting ---

    @Test
    fun onSetCurrencySymbolEvent_shouldUpdateCurrencySymbol_whenValidSymbolProvided() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetCurrencySymbolEvent("$"))
            advanceUntilIdle()

            assertEquals("$", viewModel.state.value.currencySymbol)
            collectJob.cancel()
        }

    @Test
    fun onSetCurrencySymbolEvent_shouldKeepCurrentValue_whenSymbolExceedsMaxLength() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetCurrencySymbolEvent("INVALID"))
            advanceUntilIdle()

            assertEquals("€", viewModel.state.value.currencySymbol)
            collectJob.cancel()
        }

    @Test
    fun onSetDecimalDigitsEvent_shouldUpdateDecimalDigits_whenValidCountProvided() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetDecimalDigitsEvent(0))
            advanceUntilIdle()

            assertEquals(0, viewModel.state.value.decimalDigits)
            collectJob.cancel()
        }

    @Test
    fun onSetDecimalDigitsEvent_shouldClampToMaximum_whenValueExceedsMax() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetDecimalDigitsEvent(9))
            advanceUntilIdle()

            assertEquals(4, viewModel.state.value.decimalDigits)
            collectJob.cancel()
        }

    @Test
    fun onSetDecimalDigitsEvent_shouldClampToZero_whenValueIsNegative() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetDecimalDigitsEvent(-5))
            advanceUntilIdle()

            assertEquals(0, viewModel.state.value.decimalDigits)
            collectJob.cancel()
        }

    @Test
    fun onSetThousandsSeparatorEvent_shouldKeepDefault_whenSeparatorExceedsMaxLength() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetThousandsSeparatorEvent("INVALID"))
            advanceUntilIdle()

            assertEquals("", viewModel.state.value.thousandsSeparator)
            collectJob.cancel()
        }

    @Test
    fun onSetDecimalSeparatorEvent_shouldUpdateDecimalSeparator_whenValidValueProvided() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetDecimalSeparatorEvent("."))
            viewModel.emitEvent(DisplayEvent.SetThousandsSeparatorEvent(","))
            advanceUntilIdle()

            assertEquals(".", viewModel.state.value.decimalSeparator)
            assertEquals(",", viewModel.state.value.thousandsSeparator)
            collectJob.cancel()
        }

    @Test
    fun onResetPreferencesEvent_shouldRestoreAllDefaults_whenResetCalled() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetDecimalSeparatorEvent("."))
            viewModel.emitEvent(DisplayEvent.SetThousandsSeparatorEvent(","))
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.ResetAllPreferencesEvent)
            advanceUntilIdle()

            assertEquals("€", viewModel.state.value.currencySymbol)
            assertEquals(2, viewModel.state.value.decimalDigits)
            assertEquals(",", viewModel.state.value.decimalSeparator)
            assertEquals("", viewModel.state.value.thousandsSeparator)
            collectJob.cancel()
        }

    @Test
    fun onSetThousandsSeparatorEvent_shouldRejectValue_whenEqualToDecimalSeparator() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            // Thousands cannot equal decimal default ","
            viewModel.emitEvent(DisplayEvent.SetThousandsSeparatorEvent(","))
            advanceUntilIdle()

            assertEquals(",", viewModel.state.value.decimalSeparator)
            assertEquals("", viewModel.state.value.thousandsSeparator)
            collectJob.cancel()
        }

    @Test
    fun onSetDecimalSeparatorEvent_shouldClearThousands_whenEqualToThousandsSeparator() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            // Set up state: thousands = ".", decimal = ","
            viewModel.emitEvent(DisplayEvent.SetThousandsSeparatorEvent("."))
            advanceUntilIdle()
            assertEquals(".", viewModel.state.value.thousandsSeparator)

            // Setting decimal to same value as thousands → thousands must be cleared
            viewModel.emitEvent(DisplayEvent.SetDecimalSeparatorEvent("."))
            advanceUntilIdle()

            assertEquals(".", viewModel.state.value.decimalSeparator)
            assertEquals("", viewModel.state.value.thousandsSeparator)
            collectJob.cancel()
        }

    // --- Meal voucher ---

    @Test
    fun onSetMealVoucherValueEvent_shouldUpdateValue_whenValueIsPositive() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetMealVoucherValueEvent(7.5))
            advanceUntilIdle()

            assertEquals(7.5, viewModel.state.value.mealVoucherValue, 0.0)
            collectJob.cancel()
        }

    @Test
    fun onSetMealVoucherValueEvent_shouldClampToZero_whenValueIsNegative() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetMealVoucherValueEvent(-1.0))
            advanceUntilIdle()

            assertEquals(0.0, viewModel.state.value.mealVoucherValue, 0.0)
            collectJob.cancel()
        }

    // --- Date format ---

    @Test
    fun onSetDateFormatEvent_shouldUpdateDateFormat_whenValidFormatProvided() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetDateFormatEvent("yyyy-MM-dd"))
            advanceUntilIdle()

            assertEquals("yyyy-MM-dd", viewModel.state.value.dateFormat)
            collectJob.cancel()
        }

    // --- Display switches ---

    @Test
    fun onSetShowChartsSectionEvent_shouldUpdateShowChartsSection_whenEventReceived() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetShowChartsSectionEvent(false))
            advanceUntilIdle()

            assertFalse(viewModel.state.value.showChartsSection)
            collectJob.cancel()
        }

    @Test
    fun onSetChartsZoomEnabledEvent_shouldUpdateChartsZoomEnabled_whenEventReceived() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetChartsZoomEnabledEvent(true))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.chartsZoomEnabled)
            collectJob.cancel()
        }

    @Test
    fun onSetShowTransactionNotesEvent_shouldUpdateShowTransactionNotes_whenEventReceived() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetShowTransactionNotesEvent(false))
            advanceUntilIdle()

            assertFalse(viewModel.state.value.showTransactionNotes)
            collectJob.cancel()
        }

    @Test
    fun onSetShowPaymentTypeBreakdownEvent_shouldUpdateShowPaymentTypeBreakdown_whenEventReceived() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetShowPaymentTypeBreakdownEvent(true))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.showPaymentTypeBreakdown)
            collectJob.cancel()
        }

    @Test
    fun onSetShowQuickInsightsCardEvent_shouldUpdateShowQuickInsightsCard_whenEventReceived() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetShowQuickInsightsCardEvent(true))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.showQuickInsightsCard)
            collectJob.cancel()
        }

    @Test
    fun onSetMaskAmountsEvent_shouldUpdateMaskAmounts_whenEventReceived() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetMaskAmountsEvent(true))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.maskAmounts)
            collectJob.cancel()
        }

    // --- Transaction display types ---

    @Test
    fun onSetTransactionDisplayTypeEvent_shouldUpdateHomeDisplayType_whenTypeChanged() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetTransactionDisplayTypeEvent(TransactionDisplayType.CATEGORY))
            advanceUntilIdle()

            assertEquals(TransactionDisplayType.CATEGORY, viewModel.state.value.transactionDisplayType)
            collectJob.cancel()
        }

    @Test
    fun onSetTransactionsTransactionDisplayTypeEvent_shouldUpdateTransactionsDisplayType_whenTypeChanged() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetTransactionsTransactionDisplayTypeEvent(TransactionDisplayType.CATEGORY))
            advanceUntilIdle()

            assertEquals(TransactionDisplayType.CATEGORY, viewModel.state.value.transactionsTransactionDisplayType)
            collectJob.cancel()
        }

    // --- Widget appearance ---

    @Test
    fun onSetWidgetBackgroundColorEvent_shouldUpdateColorAndNotify_whenColorChanged() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    launch { viewModel.state.collect { } }
                }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetWidgetBackgroundColorEvent(0xFF212121L))
            advanceUntilIdle()

            assertEquals(0xFF212121L, viewModel.state.value.widgetBackgroundColor)
            assertEquals(1, fakeWidgetUpdateNotifier.notifyCount)
            collectJob.cancel()
        }

    @Test
    fun onSetWidgetOpacityEvent_shouldUpdateOpacityAndNotify_whenValueInRange() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetWidgetOpacityEvent(40))
            advanceUntilIdle()

            assertEquals(40, viewModel.state.value.widgetOpacity)
            assertEquals(1, fakeWidgetUpdateNotifier.notifyCount)
            collectJob.cancel()
        }

    @Test
    fun onSetWidgetOpacityEvent_shouldClampToHundred_whenValueExceedsMax() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetWidgetOpacityEvent(150))
            advanceUntilIdle()

            assertEquals(100, viewModel.state.value.widgetOpacity)
            collectJob.cancel()
        }

    @Test
    fun onSetWidgetOpacityEvent_shouldClampToZero_whenValueIsNegative() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) { launch { viewModel.state.collect { } } }
            advanceUntilIdle()

            viewModel.emitEvent(DisplayEvent.SetWidgetOpacityEvent(-20))
            advanceUntilIdle()

            assertEquals(0, viewModel.state.value.widgetOpacity)
            collectJob.cancel()
        }
}

private class FakeWidgetUpdateNotifier : WidgetUpdateNotifier {
    var notifyCount = 0
        private set

    override suspend fun notifyTransactionsChanged() {
        notifyCount++
    }
}
