package com.antcashmanager.android.ui.screen.charts

import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChartsViewModelDetailsTest : BaseUnitTest() {
    private lateinit var fakeTransactionRepo: FakeTransactionRepository
    private lateinit var fakeSettingsRepo: FakeSettingsRepository
    private lateinit var viewModel: ChartsViewModel

    private val rangeStart = 1_000_000_000_000L
    private val rangeEnd = rangeStart + DAY_MS - 1

    @Before
    fun setup() {
        fakeTransactionRepo = FakeTransactionRepository()
        fakeSettingsRepo = FakeSettingsRepository()
        viewModel =
            ChartsViewModel(
                getTransactionsByDateRangeUseCase = GetTransactionsByDateRangeUseCase(fakeTransactionRepo, testDispatcher),
                getDateFilterStateUseCase = GetSettingUseCase<SavedDateFilter>(getter = fakeSettingsRepo::getDateFilterState),
                setDateFilterStateUseCase = SetSettingUseCase<SavedDateFilter>(setter = fakeSettingsRepo::setDateFilterState),
                settingsRepository = fakeSettingsRepo,
                dispatcher = testDispatcher,
                performanceTracker = mockk<PerformanceTracker>(relaxed = true),
                segmentationTracker = mockk<SegmentationTracker>(relaxed = true),
                analyticsManager = mockk(relaxed = true),
            )
    }

    @After
    override fun tearDownDispatchers() {
        if (::viewModel.isInitialized) {
            runBlocking { viewModel.viewModelScope.coroutineContext[Job]?.cancelAndJoin() }
            testDispatcher.scheduler.advanceUntilIdle()
        }
        super.tearDownDispatchers()
    }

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
    fun selectExpenseCategory_shouldReportCountAndAverage_whenCategoryHasTransactions() =
        runViewModelTest {
            fakeTransactionRepo.transactions.value =
                listOf(
                    expense(1, "Food", 100.0, rangeStart + 1_000),
                    expense(2, "Food", 50.0, rangeStart + 2_000),
                    expense(3, "Transport", 50.0, rangeStart + 3_000),
                )
            launchInBackground { viewModel.state.collect { } }
            advanceUntilIdle()
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(rangeStart, rangeEnd))
            advanceUntilIdle()

            viewModel.emitEvent(
                ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 150.0, colorHex = 0xFF000000),
            )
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
            fakeTransactionRepo.transactions.value =
                listOf(
                    expense(1, "Food", 100.0, rangeStart - 1_000),
                    expense(2, "Food", 150.0, rangeStart + 1_000),
                )
            launchInBackground { viewModel.state.collect { } }
            advanceUntilIdle()
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(rangeStart, rangeEnd))
            advanceUntilIdle()

            viewModel.emitEvent(
                ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 150.0, colorHex = 0xFF000000),
            )
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertNotNull(details)
            assertEquals(50.0, details?.trendDeltaPercent ?: 0.0, 0.01)
        }

    @Test
    fun selectExpenseCategory_shouldHaveNoTrend_whenPreviousPeriodIsEmpty() =
        runViewModelTest {
            fakeTransactionRepo.transactions.value = listOf(expense(1, "Food", 100.0, rangeStart + 1_000))
            launchInBackground { viewModel.state.collect { } }
            advanceUntilIdle()
            viewModel.emitEvent(ChartEvent.SetDateRangeEvent(rangeStart, rangeEnd))
            advanceUntilIdle()

            viewModel.emitEvent(
                ChartEvent.SelectChartCategoryEvent(categoryName = "Food", amount = 100.0, colorHex = 0xFF000000),
            )
            advanceUntilIdle()

            val details = viewModel.state.value.selectedChartDetails
            assertNull(details?.trendDeltaPercent)
            assertEquals(TrendDirection.NEUTRAL, details?.trend)
        }

    @Test
    fun selectPaymentType_shouldUsePaymentShareAndCount_whenPaymentSelected() =
        runViewModelTest {
            fakeTransactionRepo.transactions.value =
                listOf(
                    expense(1, "Food", 75.0, rangeStart + 1_000, PaymentType.CASH),
                    expense(2, "Food", 25.0, rangeStart + 2_000, PaymentType.ELECTRONIC),
                    expense(3, "Food", 25.0, rangeStart + 3_000, PaymentType.CASH),
                )
            launchInBackground { viewModel.state.collect { } }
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

    private companion object {
        const val DAY_MS = 86_400_000L
    }
}
