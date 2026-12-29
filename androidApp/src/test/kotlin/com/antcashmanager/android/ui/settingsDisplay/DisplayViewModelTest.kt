package com.antcashmanager.android.ui.settingsDisplay

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.EngagementTracker
import com.antcashmanager.android.domain.usecase.widget.NotifyWidgetsTransactionsChangedUseCase
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayConstant
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayEvent
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayViewModel
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.service.WidgetUpdateNotifier
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
    private lateinit var currencySymbolFlow: MutableStateFlow<String>
    private lateinit var decimalDigitsFlow: MutableStateFlow<Int>
    private lateinit var decimalSeparatorFlow: MutableStateFlow<String>
    private lateinit var thousandsSeparatorFlow: MutableStateFlow<String>
    private lateinit var mealVoucherValueFlow: MutableStateFlow<Double>
    private lateinit var showChartsFlow: MutableStateFlow<Boolean>
    private lateinit var chartsZoomEnabledFlow: MutableStateFlow<Boolean>
    private lateinit var dateFormatFlow: MutableStateFlow<String>
    private lateinit var showTransactionNotesFlow: MutableStateFlow<Boolean>
    private lateinit var maskAmountsFlow: MutableStateFlow<Boolean>
    private lateinit var showPaymentTypeBreakdownFlow: MutableStateFlow<Boolean>
    private lateinit var showQuickInsightsCardFlow: MutableStateFlow<Boolean>
    private lateinit var showRealBalanceCardFlow: MutableStateFlow<Boolean>
    private lateinit var defaultPaymentTypeFlow: MutableStateFlow<String>
    private lateinit var transactionDisplayTypeFlow: MutableStateFlow<TransactionDisplayType>
    private lateinit var transactionsTransactionDisplayTypeFlow: MutableStateFlow<TransactionDisplayType>
    private lateinit var widgetBackgroundColorFlow: MutableStateFlow<Long>
    private lateinit var widgetOpacityFlow: MutableStateFlow<Int>
    private lateinit var useDynamicColorFlow: MutableStateFlow<Boolean>
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var widgetUpdateNotifier: WidgetUpdateNotifier
    private var widgetNotifyCount = 0
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var engagementTracker: EngagementTracker
    private lateinit var viewModel: DisplayViewModel

    @Before
    fun setup() {
        currencySymbolFlow = MutableStateFlow(DisplayConstant.DEFAULT_CURRENCY_SYMBOL)
        decimalDigitsFlow = MutableStateFlow(DisplayConstant.DEFAULT_DECIMAL_DIGITS)
        decimalSeparatorFlow = MutableStateFlow(DisplayConstant.DEFAULT_DECIMAL_SEPARATOR)
        thousandsSeparatorFlow = MutableStateFlow(DisplayConstant.DEFAULT_THOUSANDS_SEPARATOR)
        mealVoucherValueFlow = MutableStateFlow(DisplayConstant.DEFAULT_MEAL_VOUCHER_VALUE)
        showChartsFlow = MutableStateFlow(DisplayConstant.DEFAULT_SHOW_CHARTS_SECTION)
        chartsZoomEnabledFlow = MutableStateFlow(DisplayConstant.DEFAULT_SHOW_CHARTS_ZOOM)
        dateFormatFlow = MutableStateFlow(DisplayConstant.DEFAULT_DATE_FORMAT)
        showTransactionNotesFlow = MutableStateFlow(DisplayConstant.DEFAULT_SHOW_TRANSACTION_NOTES)
        maskAmountsFlow = MutableStateFlow(DisplayConstant.DEFAULT_MASK_AMOUNTS)
        showPaymentTypeBreakdownFlow = MutableStateFlow(DisplayConstant.DEFAULT_SHOW_PAYMENT_BREAKDOWN)
        showQuickInsightsCardFlow = MutableStateFlow(DisplayConstant.DEFAULT_SHOW_QUICK_INSIGHTS_CARD)
        showRealBalanceCardFlow = MutableStateFlow(DisplayConstant.DEFAULT_SHOW_REAL_BALANCE_CARD)
        defaultPaymentTypeFlow = MutableStateFlow(DisplayConstant.DEFAULT_PAYMENT_TYPE)
        transactionDisplayTypeFlow = MutableStateFlow(DisplayConstant.DEFAULT_TRANSACTION_DISPLAY_TYPE)
        transactionsTransactionDisplayTypeFlow = MutableStateFlow(DisplayConstant.DEFAULT_TRANSACTION_DISPLAY_TYPE)
        widgetBackgroundColorFlow = MutableStateFlow(DisplayConstant.DEFAULT_WIDGET_BACKGROUND_COLOR)
        widgetOpacityFlow = MutableStateFlow(DisplayConstant.DEFAULT_WIDGET_OPACITY)
        useDynamicColorFlow = MutableStateFlow(DisplayConstant.DEFAULT_USE_DYNAMIC_COLOR)

        settingsRepository = mockk(relaxed = true)
        every { settingsRepository.getCurrencySymbol() } returns currencySymbolFlow
        every { settingsRepository.getDecimalDigits() } returns decimalDigitsFlow
        every { settingsRepository.getDecimalSeparator() } returns decimalSeparatorFlow
        every { settingsRepository.getThousandsSeparator() } returns thousandsSeparatorFlow
        every { settingsRepository.getMealVoucherValue() } returns mealVoucherValueFlow
        every { settingsRepository.getShowCharts() } returns showChartsFlow
        every { settingsRepository.getChartsZoomEnabled() } returns chartsZoomEnabledFlow
        every { settingsRepository.getDateFormat() } returns dateFormatFlow
        every { settingsRepository.getShowTransactionNotes() } returns showTransactionNotesFlow
        every { settingsRepository.getMaskAmounts() } returns maskAmountsFlow
        every { settingsRepository.getShowPaymentTypeBreakdown() } returns showPaymentTypeBreakdownFlow
        every { settingsRepository.getShowQuickInsightsCard() } returns showQuickInsightsCardFlow
        every { settingsRepository.getShowRealBalanceCard() } returns showRealBalanceCardFlow
        every { settingsRepository.getDefaultPaymentType() } returns defaultPaymentTypeFlow
        every { settingsRepository.getTransactionDisplayType() } returns transactionDisplayTypeFlow
        every { settingsRepository.getTransactionsTransactionDisplayType() } returns transactionsTransactionDisplayTypeFlow
        every { settingsRepository.getWidgetBackgroundColor() } returns widgetBackgroundColorFlow
        every { settingsRepository.getWidgetOpacity() } returns widgetOpacityFlow
        every { settingsRepository.getUseDynamicColor() } returns useDynamicColorFlow

        coEvery { settingsRepository.setCurrencySymbol(any()) } answers { currencySymbolFlow.value = firstArg() }
        coEvery { settingsRepository.setDecimalDigits(any()) } answers { decimalDigitsFlow.value = firstArg() }
        coEvery { settingsRepository.setDecimalSeparator(any()) } answers { decimalSeparatorFlow.value = firstArg() }
        coEvery { settingsRepository.setThousandsSeparator(any()) } answers { thousandsSeparatorFlow.value = firstArg() }
        coEvery { settingsRepository.setMealVoucherValue(any()) } answers { mealVoucherValueFlow.value = firstArg() }
        coEvery { settingsRepository.setShowCharts(any()) } answers { showChartsFlow.value = firstArg() }
        coEvery { settingsRepository.setChartsZoomEnabled(any()) } answers { chartsZoomEnabledFlow.value = firstArg() }
        coEvery { settingsRepository.setDateFormat(any()) } answers { dateFormatFlow.value = firstArg() }
        coEvery { settingsRepository.setShowTransactionNotes(any()) } answers { showTransactionNotesFlow.value = firstArg() }
        coEvery { settingsRepository.setMaskAmounts(any()) } answers { maskAmountsFlow.value = firstArg() }
        coEvery { settingsRepository.setShowPaymentTypeBreakdown(any()) } answers { showPaymentTypeBreakdownFlow.value = firstArg() }
        coEvery { settingsRepository.setShowQuickInsightsCard(any()) } answers { showQuickInsightsCardFlow.value = firstArg() }
        coEvery { settingsRepository.setShowRealBalanceCard(any()) } answers { showRealBalanceCardFlow.value = firstArg() }
        coEvery { settingsRepository.setDefaultPaymentType(any()) } answers { defaultPaymentTypeFlow.value = firstArg() }
        coEvery { settingsRepository.setTransactionDisplayType(any()) } answers { transactionDisplayTypeFlow.value = firstArg() }
        coEvery { settingsRepository.setTransactionsTransactionDisplayType(any()) } answers { transactionsTransactionDisplayTypeFlow.value = firstArg() }
        coEvery { settingsRepository.setWidgetBackgroundColor(any()) } answers { widgetBackgroundColorFlow.value = firstArg() }
        coEvery { settingsRepository.setWidgetOpacity(any()) } answers { widgetOpacityFlow.value = firstArg() }
        coEvery { settingsRepository.setUseDynamicColor(any()) } answers { useDynamicColorFlow.value = firstArg() }
        coEvery { settingsRepository.resetAllPreferences() } answers {
            currencySymbolFlow.value = DisplayConstant.DEFAULT_CURRENCY_SYMBOL
            decimalDigitsFlow.value = DisplayConstant.DEFAULT_DECIMAL_DIGITS
            decimalSeparatorFlow.value = DisplayConstant.DEFAULT_DECIMAL_SEPARATOR
            thousandsSeparatorFlow.value = DisplayConstant.DEFAULT_THOUSANDS_SEPARATOR
            mealVoucherValueFlow.value = DisplayConstant.DEFAULT_MEAL_VOUCHER_VALUE
            showChartsFlow.value = DisplayConstant.DEFAULT_SHOW_CHARTS_SECTION
            chartsZoomEnabledFlow.value = DisplayConstant.DEFAULT_SHOW_CHARTS_ZOOM
            dateFormatFlow.value = DisplayConstant.DEFAULT_DATE_FORMAT
            showTransactionNotesFlow.value = DisplayConstant.DEFAULT_SHOW_TRANSACTION_NOTES
            maskAmountsFlow.value = DisplayConstant.DEFAULT_MASK_AMOUNTS
            showPaymentTypeBreakdownFlow.value = DisplayConstant.DEFAULT_SHOW_PAYMENT_BREAKDOWN
            showQuickInsightsCardFlow.value = DisplayConstant.DEFAULT_SHOW_QUICK_INSIGHTS_CARD
            showRealBalanceCardFlow.value = DisplayConstant.DEFAULT_SHOW_REAL_BALANCE_CARD
            defaultPaymentTypeFlow.value = DisplayConstant.DEFAULT_PAYMENT_TYPE
            transactionDisplayTypeFlow.value = DisplayConstant.DEFAULT_TRANSACTION_DISPLAY_TYPE
            transactionsTransactionDisplayTypeFlow.value = DisplayConstant.DEFAULT_TRANSACTION_DISPLAY_TYPE
            widgetBackgroundColorFlow.value = DisplayConstant.DEFAULT_WIDGET_BACKGROUND_COLOR
            widgetOpacityFlow.value = DisplayConstant.DEFAULT_WIDGET_OPACITY
            useDynamicColorFlow.value = DisplayConstant.DEFAULT_USE_DYNAMIC_COLOR
        }

        widgetNotifyCount = 0
        widgetUpdateNotifier = mockk()
        coEvery { widgetUpdateNotifier.notifyTransactionsChanged() } answers { widgetNotifyCount++ }
        analyticsManager = mockk(relaxed = true)
        engagementTracker = mockk(relaxed = true)
        viewModel = DisplayViewModel(
            settingsRepository,
            NotifyWidgetsTransactionsChangedUseCase(widgetUpdateNotifier, testDispatcher),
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
            assertEquals(1, widgetNotifyCount)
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
            assertEquals(1, widgetNotifyCount)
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
