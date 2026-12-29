package com.antcashmanager.android.ui.screen.charts

import com.antcashmanager.android.ui.screen.charts.ChartEvent
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.analytics.tracker.SegmentationTracker
import com.antcashmanager.android.testutil.FakeSettingsRepository
import com.antcashmanager.android.testutil.FakeTransactionRepository
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsByDateRangeUseCase
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class ChartsViewModelTest : BaseUnitTest() {
    private lateinit var fakeTransactionRepo: FakeTransactionRepository
    private lateinit var fakeSettingsRepo: FakeSettingsRepository
    private lateinit var performanceTracker: PerformanceTracker
    private lateinit var segmentationTracker: SegmentationTracker
    private lateinit var viewModel: ChartsViewModel

    @Before
    fun setup() {
        fakeTransactionRepo = FakeTransactionRepository()
        fakeSettingsRepo = FakeSettingsRepository()
        performanceTracker = mockk(relaxed = true)
        segmentationTracker = mockk(relaxed = true)
        // Pass testDispatcher to ensure ViewModel uses the same dispatcher as the test
        viewModel =
            ChartsViewModel(
                getTransactionsByDateRangeUseCase = GetTransactionsByDateRangeUseCase(fakeTransactionRepo, testDispatcher),
                getDateFilterStateUseCase = GetSettingUseCase<SavedDateFilter>(getter = fakeSettingsRepo::getDateFilterState),
                setDateFilterStateUseCase = SetSettingUseCase<SavedDateFilter>(setter = fakeSettingsRepo::setDateFilterState),
                settingsRepository = fakeSettingsRepo,
                dispatcher = testDispatcher,
                performanceTracker = performanceTracker,
                segmentationTracker = segmentationTracker,
                analyticsManager = mockk(relaxed = true),
            )
    }

    @Test
    fun initialChartDataIsEmpty() =
        runViewModelTest {
            val collectJob =
                launchInBackground {
                    viewModel.state.collect { }
                }
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(0, chartData.dailyTimeline.size)
            assertEquals(0, chartData.expenseByWeekday.size)

            collectJob.cancel()
        }

    /**
     * Test that dailyTimeline is correctly populated with daily aggregated expenses.
     */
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

            fakeTransactionRepo.transactions.value =
                listOf(
                    Transaction(
                        id = 1,
                        title = "Lunch",
                        amount = -100.0,
                        timestamp = jan1,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                    Transaction(
                        id = 2,
                        title = "Coffee",
                        amount = -50.0,
                        timestamp = jan1,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                    Transaction(
                        id = 3,
                        title = "Dinner",
                        amount = -75.0,
                        timestamp = jan2,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                    Transaction(
                        id = 4,
                        title = "Groceries",
                        amount = -200.0,
                        timestamp = jan3,
                        category = "Shopping",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.ELECTRONIC,
                    ),
                    Transaction(
                        id = 5,
                        title = "Snack",
                        amount = -50.0,
                        timestamp = jan3,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                )

            val collectJob =
                launchInBackground {
                    viewModel.state.collect { }
                }

            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(jan1 - 86_400_000L, jan3 + 86_400_000L))
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertEquals(3, chartData.dailyTimeline.size)
            assertEquals(150.0, chartData.dailyTimeline[0].expense, 0.01)
            assertEquals(75.0, chartData.dailyTimeline[1].expense, 0.01)
            assertEquals(250.0, chartData.dailyTimeline[2].expense, 0.01)

            collectJob.cancel()
        }

    /**
     * Test that expenseByWeekday normalizes Calendar.DAY_OF_WEEK to EU convention.
     */
    @Test
    fun expenseByWeekdayNormalizesCorrectly() =
        runViewModelTest {
            val cal = Calendar.getInstance()
            cal.set(2024, 0, 1, 12, 0, 0) // Monday
            val monday = cal.timeInMillis

            fakeTransactionRepo.transactions.value =
                listOf(
                    Transaction(
                        id = 1,
                        title = "Monday 1",
                        amount = -100.0,
                        timestamp = monday,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                    Transaction(
                        id = 2,
                        title = "Monday 2",
                        amount = -50.0,
                        timestamp = monday,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                )

            val collectJob =
                launchInBackground {
                    viewModel.state.collect { }
                }

            cal.set(2024, 0, 1, 0, 0, 0)
            val startDate = cal.timeInMillis
            cal.set(2024, 0, 10, 23, 59, 59)
            val endDate = cal.timeInMillis

            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(startDate, endDate))
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            assertTrue(chartData.expenseByWeekday.isNotEmpty())

            // Monday is day 1 in EU convention (sum = 150.0)
            val mondayAverage = chartData.expenseByWeekday[1]
            // The average should be the total amount on Monday (150.0), not average per transaction
            assertEquals(150.0, mondayAverage ?: 0.0, 0.01)

            collectJob.cancel()
        }

    /**
     * Test that expenseByWeekday ignores income transactions.
     */
    @Test
    fun expenseByWeekdayIgnoresIncomeTransactions() =
        runViewModelTest {
            val cal = Calendar.getInstance()
            cal.set(2024, 0, 1, 12, 0, 0)
            val monday = cal.timeInMillis

            fakeTransactionRepo.transactions.value =
                listOf(
                    Transaction(
                        id = 1,
                        title = "Expense",
                        amount = -100.0,
                        timestamp = monday,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                    Transaction(
                        id = 2,
                        title = "Salary",
                        amount = 5000.0,
                        timestamp = monday,
                        category = "Salary",
                        type = TransactionType.INCOME,
                        paymentType = PaymentType.ELECTRONIC,
                    ),
                )

            val collectJob =
                launchInBackground {
                    viewModel.state.collect { }
                }

            cal.set(2024, 0, 1, 0, 0, 0)
            val startDate = cal.timeInMillis
            cal.set(2024, 0, 10, 23, 59, 59)
            val endDate = cal.timeInMillis

            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(startDate, endDate))
            advanceUntilIdle()

            val chartData = viewModel.state.value.chartData
            // Monday expense should be 100.0 (only the expense, not the income of 5000)
            val mondayExpense = chartData.expenseByWeekday[1]
            // The value should only include the -100.0 expense, not the +5000.0 income
            // Note: weekday map stores actual amount (negative for expenses), take absolute value
            assertEquals(100.0, mondayExpense?.let { kotlin.math.abs(it) } ?: 0.0, 0.01)

            collectJob.cancel()
        }

    /**
     * Test that small datasets are handled correctly.
     */
    @Test
    fun chartDataHandlesSmallDatasetsCorrectly() =
        runViewModelTest {
            val cal = Calendar.getInstance()
            cal.set(2024, 0, 1, 12, 0, 0)
            val date1 = cal.timeInMillis

            fakeTransactionRepo.transactions.value =
                listOf(
                    Transaction(
                        id = 1,
                        title = "Single",
                        amount = -42.50,
                        timestamp = date1,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        paymentType = PaymentType.CASH,
                    ),
                )

            val collectJob =
                launchInBackground {
                    viewModel.state.collect { }
                }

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
            val prevExpense = Transaction(
                id = 10,
                title = "PrevFood",
                amount = -50.0,
                timestamp = now - 86_400_000L * 10, // 10 days ago
                category = "Food",
                type = TransactionType.EXPENSE,
                paymentType = PaymentType.CASH,
            )
            val currExpense = Transaction(
                id = 11,
                title = "CurrFood",
                amount = -80.0,
                timestamp = now - 86_400_000L * 2, // 2 days ago
                category = "Food",
                type = TransactionType.EXPENSE,
                paymentType = PaymentType.CASH,
            )
            fakeTransactionRepo.transactions.value = listOf(prevExpense, currExpense)

            val collectJob = launchInBackground { viewModel.state.collect { } }

            // 7-day window: prev period = [now-14d, now-7d], curr = [now-7d, now]
            val from = now - 86_400_000L * 7
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(from, now))
            advanceUntilIdle()

            val data = viewModel.state.value.chartData
            assertEquals(80.0, data.totalExpense, 0.01)
            assertEquals(50.0, data.previousPeriodExpense, 0.01)

            collectJob.cancel()
        }
}
