package com.antcashmanager.android.ui.screen.charts

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.analytics.tracker.SegmentationTracker
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsByDateRangeUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

/**
 * Unit test per [ChartsViewModel]: totali, aggregazione per categoria/giorno/mese,
 * range di date, preset e dettaglio categoria/metodo di pagamento selezionato.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ChartsViewModelTest : BaseUnitTest() {
    private lateinit var transactionsFlow: MutableStateFlow<List<Transaction>>
    private lateinit var dateFilterFlow: MutableStateFlow<SavedDateFilter>
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var viewModel: ChartsViewModel

    private fun includeAllTransactions() {
        dateFilterFlow.value = SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = 0L, to = Long.MAX_VALUE)
    }

    @Before
    fun setup() {
        transactionsFlow = MutableStateFlow(emptyList())
        dateFilterFlow = MutableStateFlow(SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = 0L, to = Long.MAX_VALUE))
        transactionRepository = mockk()
        settingsRepository = mockk(relaxed = true)
        stubRepositories()
        viewModel = buildViewModel()
    }

    @After
    override fun tearDownDispatchers() {
        if (::viewModel.isInitialized) {
            runBlocking { viewModel.viewModelScope.coroutineContext[Job]?.cancelAndJoin() }
            testDispatcher.scheduler.advanceUntilIdle()
        }
        super.tearDownDispatchers()
    }

    private fun stubRepositories() {
        every { transactionRepository.getTransactionsByDateRange(any(), any()) } answers {
            val from = firstArg<Long>()
            val to = secondArg<Long>()
            transactionsFlow.map { list -> list.filter { it.timestamp in from..to } }
        }
        every { settingsRepository.getDateFilterState() } returns dateFilterFlow
        coEvery { settingsRepository.setDateFilterState(any()) } answers { dateFilterFlow.value = firstArg() }
        every { settingsRepository.getChartsZoomEnabled() } returns MutableStateFlow(false)
        every { settingsRepository.getChartCardsOrder() } returns MutableStateFlow(ChartsConstant.DEFAULT_CHARTS_CARDS_ORDER)
    }

    private fun buildViewModel(
        performanceTracker: PerformanceTracker = mockk(relaxed = true),
        segmentationTracker: SegmentationTracker = mockk(relaxed = true),
    ): ChartsViewModel =
        ChartsViewModel(
            getTransactionsByDateRangeUseCase = GetTransactionsByDateRangeUseCase(transactionRepository, testDispatcher),
            getDateFilterStateUseCase = GetSettingUseCase(getter = settingsRepository::getDateFilterState, dispatcher = testDispatcher),
            setDateFilterStateUseCase = SetSettingUseCase(setter = settingsRepository::setDateFilterState, dispatcher = testDispatcher),
            performanceTracker = performanceTracker,
            segmentationTracker = segmentationTracker,
            settingsRepository = settingsRepository,
            analyticsManager = mockk<AnalyticsManager>(relaxed = true),
            dispatcher = testDispatcher,
        )

    private fun expense(
        id: Long,
        category: String,
        amount: Double,
        timestamp: Long,
        paymentType: PaymentType = PaymentType.CASH,
    ) = Transaction(
        id = id,
        title = "tx$id",
        amount = -amount,
        category = category,
        type = TransactionType.EXPENSE,
        timestamp = timestamp,
        paymentType = paymentType,
    )

    @Test
    fun chartData_shouldBeEmpty_whenRepositoryIsEmpty() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertTrue(chartData.incomeByCategory.isEmpty())
            assertTrue(chartData.expenseByCategory.isEmpty())
            assertEquals(0.0, chartData.totalIncome, 0.0)
            assertEquals(0.0, chartData.totalExpense, 0.0)
            assertEquals(0, chartData.dailyTimeline.size)
            assertEquals(0, chartData.expenseByWeekday.size)
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldComputeTotalsCorrectly_whenTransactionsLoaded() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            val t0 = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = t0),
                    Transaction(id = 2, title = "Food", amount = 150.0, category = "Food", type = TransactionType.EXPENSE, timestamp = t0),
                    Transaction(id = 3, title = "Transport", amount = 50.0, category = "Transport", type = TransactionType.EXPENSE, timestamp = t0),
                )
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(t0 - 86400000, t0 + 86400000))
            advanceUntilIdle()
            assertEquals(2000.0, viewModel.state.value.chartData.totalIncome, 0.01)
            assertEquals(200.0, viewModel.state.value.chartData.totalExpense, 0.01)
            assertEquals(2, viewModel.state.value.chartData.expenseByCategory.size)
            collectJob.cancel()
        }

    @Test
    fun setPresetRange_shouldReturnEarlierFrom_whenLongerPresetSelected() =
        runViewModelTest {
            val multiYearPresets = listOf(6, 7, 8, 9)
            var previousFrom = viewModel.state.value.dateRange.from

            // Ogni preset viene verificato su una ViewModel dedicata: setPresetRange persiste in modo
            // fire-and-forget, quindi selezioni multiple ravvicinate sulla stessa istanza potrebbero
            // risolversi fuori ordine e non sono rappresentative del calcolo del range in sé.
            multiYearPresets.forEach { preset ->
                val presetDateFilterFlow = MutableStateFlow(SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = 0L, to = Long.MAX_VALUE))
                val presetSettingsRepository = mockk<SettingsRepository>(relaxed = true)
                every { presetSettingsRepository.getDateFilterState() } returns presetDateFilterFlow
                coEvery { presetSettingsRepository.setDateFilterState(any()) } answers { presetDateFilterFlow.value = firstArg() }
                val presetViewModel =
                    ChartsViewModel(
                        getTransactionsByDateRangeUseCase = GetTransactionsByDateRangeUseCase(transactionRepository, testDispatcher),
                        getDateFilterStateUseCase = GetSettingUseCase(getter = presetSettingsRepository::getDateFilterState, dispatcher = testDispatcher),
                        setDateFilterStateUseCase = SetSettingUseCase(setter = presetSettingsRepository::setDateFilterState, dispatcher = testDispatcher),
                        performanceTracker = mockk(relaxed = true),
                        segmentationTracker = mockk(relaxed = true),
                        settingsRepository = presetSettingsRepository,
                        analyticsManager = mockk(relaxed = true),
                        dispatcher = testDispatcher,
                    )
                presetViewModel.emitEvent(ChartEvent.SetPresetRangeEvent(preset))
                advanceUntilIdle()

                val range = presetViewModel.state.value.dateRange
                // Ogni preset più lungo deve produrre un "from" più indietro nel tempo del precedente.
                assertTrue(range.from <= previousFrom)
                previousFrom = range.from
                presetViewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun dailyTimelineAggregatesExpensesByDate() =
        runViewModelTest {
            val cal = Calendar.getInstance()
            cal.set(2024, 0, 1, 12, 0, 0)
            val jan1 = cal.timeInMillis
            cal.set(2024, 0, 2, 12, 0, 0)
            val jan2 = cal.timeInMillis
            cal.set(2024, 0, 3, 12, 0, 0)
            val jan3 = cal.timeInMillis

            transactionsFlow.value =
                listOf(
                    expense(1, "Food", 100.0, jan1),
                    expense(2, "Food", 50.0, jan1),
                    expense(3, "Food", 75.0, jan2),
                    expense(4, "Shopping", 200.0, jan3, PaymentType.ELECTRONIC),
                    expense(5, "Food", 50.0, jan3),
                )

            val collectJob = launchInBackground { viewModel.state.collect {} }
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(jan1 - 86_400_000L, jan3 + 86_400_000L))
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(3, chartData.dailyTimeline.size)
            assertEquals(150.0, chartData.dailyTimeline[0].expense, 0.01)
            assertEquals(75.0, chartData.dailyTimeline[1].expense, 0.01)
            assertEquals(250.0, chartData.dailyTimeline[2].expense, 0.01)
            collectJob.cancel()
        }

    @Test
    fun expenseByWeekdayNormalizesCorrectly() =
        runViewModelTest {
            val cal = Calendar.getInstance()
            cal.set(2024, 0, 1, 12, 0, 0) // Monday
            val monday = cal.timeInMillis

            transactionsFlow.value = listOf(expense(1, "Food", 100.0, monday), expense(2, "Food", 50.0, monday))

            val collectJob = launchInBackground { viewModel.state.collect {} }

            cal.set(2024, 0, 1, 0, 0, 0)
            val startDate = cal.timeInMillis
            cal.set(2024, 0, 10, 23, 59, 59)
            val endDate = cal.timeInMillis

            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(startDate, endDate))
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertTrue(chartData.expenseByWeekday.isNotEmpty())
            // Monday is day 1 in EU convention, sum = 150.0 (not average per transaction)
            val mondayAverage = chartData.expenseByWeekday[1]
            assertEquals(150.0, mondayAverage ?: 0.0, 0.01)
            collectJob.cancel()
        }

    @Test
    fun expenseByWeekdayIgnoresIncomeTransactions() =
        runViewModelTest {
            val cal = Calendar.getInstance()
            cal.set(2024, 0, 1, 12, 0, 0)
            val monday = cal.timeInMillis

            transactionsFlow.value =
                listOf(
                    expense(1, "Food", 100.0, monday),
                    Transaction(id = 2, title = "Salary", amount = 5000.0, category = "Salary", type = TransactionType.INCOME, timestamp = monday, paymentType = PaymentType.ELECTRONIC),
                )

            val collectJob = launchInBackground { viewModel.state.collect {} }

            cal.set(2024, 0, 1, 0, 0, 0)
            val startDate = cal.timeInMillis
            cal.set(2024, 0, 10, 23, 59, 59)
            val endDate = cal.timeInMillis
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(startDate, endDate))
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            // Deve includere solo i -100.0 di spesa, non i +5000.0 di reddito
            val mondayExpense = chartData.expenseByWeekday[1]
            assertEquals(100.0, mondayExpense?.let { kotlin.math.abs(it) } ?: 0.0, 0.01)
            collectJob.cancel()
        }

    @Test
    fun chartDataHandlesSmallDatasetsCorrectly() =
        runViewModelTest {
            val cal = Calendar.getInstance()
            cal.set(2024, 0, 1, 12, 0, 0)
            val date1 = cal.timeInMillis
            transactionsFlow.value = listOf(expense(1, "Food", 42.50, date1))

            val collectJob = launchInBackground { viewModel.state.collect {} }
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(date1 - 86_400_000L, date1 + 86_400_000L))
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(1, chartData.dailyTimeline.size)
            assertEquals(42.50, chartData.dailyTimeline[0].expense, 0.01)
            assertTrue(chartData.expenseByWeekday.isNotEmpty())
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldHavePreviousPeriodValues_whenTransactionsExistInBothPeriods() =
        runViewModelTest {
            val now = System.currentTimeMillis()
            val prevExpense = expense(10, "Food", 50.0, now - 86_400_000L * 10)
            val currExpense = expense(11, "Food", 80.0, now - 86_400_000L * 2)
            transactionsFlow.value = listOf(prevExpense, currExpense)

            val collectJob = launchInBackground { viewModel.state.collect {} }

            // Finestra di 7 giorni: periodo precedente = [now-14g, now-7g], corrente = [now-7g, now]
            val from = now - 86_400_000L * 7
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(from, now))
            advanceUntilIdle()

            val data = viewModel.state.value.chartData
            assertEquals(80.0, data.totalExpense, 0.01)
            assertEquals(50.0, data.previousPeriodExpense, 0.01)
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldDisplayAllTransactions_whenLoaded() =
        runViewModelTest {
            val t0 = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 5000.0, category = "Salary", type = TransactionType.INCOME, timestamp = t0),
                    Transaction(id = 2, title = "Groceries", amount = -100.0, category = "Food", type = TransactionType.EXPENSE, timestamp = t0 - 1000),
                    Transaction(id = 3, title = "Rent", amount = -1500.0, category = "Housing", type = TransactionType.EXPENSE, timestamp = t0 - 2000),
                )

            includeAllTransactions()
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(5000.0, chartData.totalIncome, 0.01)
            assertEquals(1600.0, chartData.totalExpense, 0.01)
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldAggregateByCategoryCorrectly_whenMultipleTransactionsSameCategory() =
        runViewModelTest {
            val t0 = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    expense(1, "Food", 50.0, t0),
                    expense(2, "Food", 30.0, t0 - 1000),
                    expense(3, "Food", 40.0, t0 - 2000),
                )

            includeAllTransactions()
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            val foodTotal = chartData.expenseByCategory["Food"]
            assertEquals(120.0, foodTotal ?: 0.0, 0.01)
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldSeparateIncomeAndExpense_whenMixedTypesExist() =
        runViewModelTest {
            val t0 = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(1, "Salary", 3000.0, "Salary", TransactionType.INCOME, t0),
                    Transaction(2, "Bonus", 1000.0, "Bonus", TransactionType.INCOME, t0 - 1000),
                    Transaction(3, "Groceries", -200.0, "Food", TransactionType.EXPENSE, t0 - 2000),
                    Transaction(4, "Gas", -100.0, "Transport", TransactionType.EXPENSE, t0 - 3000),
                )

            includeAllTransactions()
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(4000.0, chartData.totalIncome, 0.01)
            assertEquals(300.0, chartData.totalExpense, 0.01)
            assertTrue(chartData.incomeByCategory.size >= 2)
            assertTrue(chartData.expenseByCategory.size >= 2)
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldAggregateFiveCategoriesEach_whenLargeDatasetLoaded() =
        runViewModelTest {
            val transactions =
                (1..100).map { index ->
                    Transaction(
                        id = index.toLong(),
                        title = "Transaction $index",
                        amount = if (index % 2 == 0) -50.0 else 100.0,
                        category = "Category ${index % 5}",
                        type = if (index % 2 == 0) TransactionType.EXPENSE else TransactionType.INCOME,
                        timestamp = 1_700_000_000_000L - (index * 1000L),
                    )
                }
            transactionsFlow.value = transactions
            includeAllTransactions()

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(5, chartData.expenseByCategory.size)
            assertEquals(5, chartData.incomeByCategory.size)
            assertEquals(2500.0, chartData.totalExpense, 0.01)
            assertEquals(5000.0, chartData.totalIncome, 0.01)
            collectJob.cancel()
        }

    @Test
    fun setDateRange_shouldUpdateState_whenValidRangeProvided() =
        runViewModelTest {
            val stateJob = launch { viewModel.state.collect {} }
            val now = System.currentTimeMillis()
            val from = now - 86400000
            val to = now

            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(from, to))
            advanceUntilIdle()

            val dateRange = viewModel.state.value.dateRange
            assertEquals(from, dateRange.from)
            assertEquals(to, dateRange.to)
            stateJob.cancel()
        }

    @Test
    fun setDateRange_shouldNormalizeFromAndTo_whenFromIsGreater() =
        runViewModelTest {
            val stateJob = launch { viewModel.state.collect {} }
            val now = System.currentTimeMillis()
            val from = now
            val to = now - 86400000 // Invertiti intenzionalmente

            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(from, to))
            advanceUntilIdle()

            val dateRange = viewModel.state.value.dateRange
            assertEquals(to, dateRange.from)
            assertEquals(from, dateRange.to)
            stateJob.cancel()
        }

    @Test
    fun setPresetRange_shouldSetWeekPreset_whenWeekPresetSelected() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            viewModel.emitEvent(ChartEvent.SetPresetRangeEvent(1))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.selectedPresetIndex)
            collectJob.cancel()
        }

    @Test
    fun setPresetRange_shouldSetMonthPreset_whenMonthPresetSelected() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            viewModel.emitEvent(ChartEvent.SetPresetRangeEvent(2))
            advanceUntilIdle()
            assertEquals(2, viewModel.state.value.selectedPresetIndex)
            collectJob.cancel()
        }

    @Test
    fun setPresetRange_shouldSetYearPreset_whenYearPresetSelected() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            viewModel.emitEvent(ChartEvent.SetPresetRangeEvent(5))
            advanceUntilIdle()
            assertEquals(5, viewModel.state.value.selectedPresetIndex)
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldHaveCorrectCategoryCount_whenMixedCategoriesExist() =
        runViewModelTest {
            val t0 = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(1, "Salary", 5000.0, "Salary", TransactionType.INCOME, t0),
                    Transaction(2, "Freelance", 1000.0, "Freelance", TransactionType.INCOME, t0 - 1000),
                    Transaction(3, "Food", -300.0, "Food", TransactionType.EXPENSE, t0 - 2000),
                    Transaction(4, "Transport", -200.0, "Transport", TransactionType.EXPENSE, t0 - 3000),
                    Transaction(5, "Entertainment", -150.0, "Entertainment", TransactionType.EXPENSE, t0 - 4000),
                )

            includeAllTransactions()
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(2, chartData.incomeByCategory.size)
            assertEquals(3, chartData.expenseByCategory.size)
            collectJob.cancel()
        }

    @Test
    fun chartData_shouldTotalToZero_whenAllAmountsAreZero() =
        runViewModelTest {
            transactionsFlow.value = listOf(Transaction(1, "Transfer", 0.0, "Transfer", TransactionType.EXPENSE, 1_700_000_000_000L))
            includeAllTransactions()

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(0.0, chartData.totalExpense, 0.0)
            collectJob.cancel()
        }

    @Test
    fun monthlyData_shouldShowTotalsForMonth_whenTransactionsLoaded() =
        runViewModelTest {
            // T0 = 14 nov 2023; T0_PREV_MONTH = 15 ott 2023 (mese diverso per l'aggregazione)
            val t0 = 1_700_000_000_000L
            val tPrevMonth = t0 - (30 * 24 * 60 * 60 * 1000L)

            transactionsFlow.value =
                listOf(
                    Transaction(1, "Income", 1000.0, "Salary", TransactionType.INCOME, t0),
                    Transaction(2, "Expense", -500.0, "Food", TransactionType.EXPENSE, t0),
                    Transaction(3, "Old Income", 500.0, "Salary", TransactionType.INCOME, tPrevMonth),
                )

            includeAllTransactions()
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            // 3 transazioni su 2 mesi di calendario → almeno 2 voci mensili
            assertTrue(chartData.monthlyData.size >= 2)
            assertEquals(1500.0, chartData.totalIncome, 0.01)
            assertEquals(500.0, chartData.totalExpense, 0.01)
            collectJob.cancel()
        }

    @Test
    fun selectExpenseCategory_shouldReportCountAndAverage_whenCategoryHasTransactions() =
        runViewModelTest {
            val rangeStart = 1_000_000_000_000L
            val rangeEnd = rangeStart + DAY_MS - 1
            transactionsFlow.value =
                listOf(
                    expense(1, "Food", 100.0, rangeStart + 1_000),
                    expense(2, "Food", 50.0, rangeStart + 2_000),
                    expense(3, "Transport", 50.0, rangeStart + 3_000),
                )
            launchInBackground { viewModel.state.collect {} }
            advanceUntilIdle()
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(rangeStart, rangeEnd))
            advanceUntilIdle()

            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 150.0, colorHex = 0xFF000000))
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertNotNull(details)
            assertEquals(2, details?.transactionCount)
            assertEquals(75.0, details?.averageAmount ?: 0.0, 0.01)
            assertEquals(100.0, details?.largestTransaction?.amount ?: 0.0, 0.01)
            assertEquals(2, details?.recentTransactions?.size)
            assertEquals(75, details?.percentage)
        }

    @Test
    fun selectExpenseCategory_shouldReturnTrendDelta_whenPreviousPeriodHasSpending() =
        runViewModelTest {
            val rangeStart = 1_000_000_000_000L
            val rangeEnd = rangeStart + DAY_MS - 1
            transactionsFlow.value = listOf(expense(1, "Food", 100.0, rangeStart - 1_000), expense(2, "Food", 150.0, rangeStart + 1_000))
            launchInBackground { viewModel.state.collect {} }
            advanceUntilIdle()
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(rangeStart, rangeEnd))
            advanceUntilIdle()

            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 150.0, colorHex = 0xFF000000))
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertNotNull(details)
            assertEquals(50.0, details?.trendDeltaPercent ?: 0.0, 0.01)
        }

    @Test
    fun selectExpenseCategory_shouldHaveNoTrend_whenPreviousPeriodIsEmpty() =
        runViewModelTest {
            val rangeStart = 1_000_000_000_000L
            val rangeEnd = rangeStart + DAY_MS - 1
            transactionsFlow.value = listOf(expense(1, "Food", 100.0, rangeStart + 1_000))
            launchInBackground { viewModel.state.collect {} }
            advanceUntilIdle()
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(rangeStart, rangeEnd))
            advanceUntilIdle()

            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 100.0, colorHex = 0xFF000000))
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertNull(details?.trendDeltaPercent)
            assertEquals(TrendDirection.NEUTRAL, details?.trend)
        }

    @Test
    fun selectPaymentType_shouldUsePaymentShareAndCount_whenPaymentSelected() =
        runViewModelTest {
            val rangeStart = 1_000_000_000_000L
            val rangeEnd = rangeStart + DAY_MS - 1
            transactionsFlow.value =
                listOf(
                    expense(1, "Food", 75.0, rangeStart + 1_000, PaymentType.CASH),
                    expense(2, "Food", 25.0, rangeStart + 2_000, PaymentType.ELECTRONIC),
                    expense(3, "Food", 25.0, rangeStart + 3_000, PaymentType.CASH),
                )
            launchInBackground { viewModel.state.collect {} }
            advanceUntilIdle()
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(rangeStart, rangeEnd))
            advanceUntilIdle()

            viewModel.emitEvent(
                ChartEvent.SelectChartCategoryEvent(
                    categoryName = "Cash",
                    amount = 100.0,
                    colorHex = 0xFF000000,
                    paymentType = PaymentType.CASH,
                ),
            )
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertNotNull(details)
            assertEquals(2, details?.transactionCount)
            assertEquals(80, details?.percentage)
        }

    @Test
    fun onSelectChartCategoryEvent_shouldUpdateDetails_whenCategoryExists() =
        runViewModelTest {
            val collectJob = launchInBackground { viewModel.state.collect {} }

            viewModel.emitEvent(
                ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 250.0, colorHex = 0xFFE57373, isExpense = true),
            )
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertNotNull(details)
            assertEquals("Food", details?.categoryName)
            assertEquals(250.0, details?.amount ?: 0.0, 0.01)
            collectJob.cancel()
        }

    @Test
    fun onSelectChartCategoryEvent_shouldCalculatePercentage_whenTotalAmountIsKnown() =
        runViewModelTest {
            val timestamp = 1_704_106_800_000L // 2024-01-01 12:00 UTC (fisso)
            transactionsFlow.value =
                listOf(
                    expense(1, "Food", 100.0, timestamp),
                    expense(2, "Transport", 150.0, timestamp),
                )

            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(timestamp - 86_400_000L, timestamp + 86_400_000L))
            advanceUntilIdle()

            // Food = 100 su 250 totali = 40%
            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 100.0, colorHex = 0xFFE57373, isExpense = true))
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertEquals(40, details?.percentage)
            collectJob.cancel()
        }

    @Test
    fun onSelectChartCategoryEvent_shouldReturnZeroPercent_whenTotalIsZero() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Empty", amount = 100.0, colorHex = 0xFFE57373, isExpense = true))
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertEquals(0, details?.percentage)
            collectJob.cancel()
        }

    @Test
    fun onSelectChartCategoryEvent_shouldStoreColorHex_whenCategoryHasColor() =
        runViewModelTest {
            val collectJob = launchInBackground { viewModel.state.collect {} }

            val colorHex = 0xFFE57373L
            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 250.0, colorHex = colorHex, isExpense = true))
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertEquals(colorHex, details?.colorHex)
            collectJob.cancel()
        }

    @Test
    fun onClearChartSelectionEvent_shouldClearDetails_whenSelectionExists() =
        runViewModelTest {
            val collectJob = launchInBackground { viewModel.state.collect {} }

            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 250.0, colorHex = 0xFFE57373, isExpense = true))
            advanceUntilIdle()
            assertNotNull(viewModel.state.value.selectedChartDetails)

            viewModel.emitEvent(ChartEvent.ClearChartSelectionEvent)
            advanceUntilIdle()
            assertNull(viewModel.state.value.selectedChartDetails)
            collectJob.cancel()
        }

    @Test
    fun onSelectChartCategoryEvent_shouldDefaultTrendToNeutral_whenTrendNotComputed() =
        runViewModelTest {
            val collectJob = launchInBackground { viewModel.state.collect {} }

            viewModel.emitEvent(ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 250.0, colorHex = 0xFFE57373, isExpense = true))
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertEquals(TrendDirection.NEUTRAL, details?.trend)
            collectJob.cancel()
        }

    private companion object {
        const val DAY_MS = 86_400_000L
    }
}
