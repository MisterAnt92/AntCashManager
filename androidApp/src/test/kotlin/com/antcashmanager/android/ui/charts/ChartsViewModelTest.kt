package com.antcashmanager.android.ui.charts

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.analytics.tracker.SegmentationTracker
import com.antcashmanager.android.testutil.FakeSettingsRepository
import com.antcashmanager.android.testutil.FakeTransactionRepository
import com.antcashmanager.android.ui.screen.charts.ChartEvent
import com.antcashmanager.android.ui.screen.charts.ChartsViewModel
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsByDateRangeUseCase
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChartsViewModelTest : BaseUnitTest() {
    private lateinit var fakeRepo: FakeTransactionRepository
    private lateinit var fakeSettingsRepository: FakeSettingsRepository
    private lateinit var performanceTracker: PerformanceTracker
    private lateinit var segmentationTracker: SegmentationTracker
    private lateinit var viewModel: ChartsViewModel

    @Before
    fun setup() {
        fakeRepo = FakeTransactionRepository()
        fakeSettingsRepository = FakeSettingsRepository()
        performanceTracker = mockk(relaxed = true)
        segmentationTracker = mockk(relaxed = true)
        viewModel =
            ChartsViewModel(
                getTransactionsByDateRangeUseCase = GetTransactionsByDateRangeUseCase(fakeRepo, testDispatcher),
                getDateFilterStateUseCase = GetSettingUseCase<SavedDateFilter>(getter = fakeSettingsRepository::getDateFilterState),
                setDateFilterStateUseCase = SetSettingUseCase<SavedDateFilter>(setter = fakeSettingsRepository::setDateFilterState),
                settingsRepository = fakeSettingsRepository,
                dispatcher = testDispatcher,
                performanceTracker = performanceTracker,
                segmentationTracker = segmentationTracker,
                analyticsManager = mockk(relaxed = true),
            )
    }

    @Test
    fun chartData_shouldComputeTotalsCorrectly_whenTransactionsLoaded() =
        runViewModelTest {
            val collectJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    viewModel.state.collect {}
                }
            val t0 = 1_700_000_000_000L
            fakeRepo.transactions.value =
                listOf(
                    Transaction(
                        id = 1,
                        title = "Salary",
                        amount = 2000.0,
                        category = "Work",
                        type = TransactionType.INCOME,
                        timestamp = t0,
                    ),
                    Transaction(
                        id = 2,
                        title = "Food",
                        amount = 150.0,
                        category = "Food",
                        type = TransactionType.EXPENSE,
                        timestamp = t0,
                    ),
                    Transaction(
                        id = 3,
                        title = "Transport",
                        amount = 50.0,
                        category = "Transport",
                        type = TransactionType.EXPENSE,
                        timestamp = t0,
                    ),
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
            val multiYearPresets =
                listOf(
                    6,
                    7,
                    8,
                    9,
                )
            var previousFrom = viewModel.state.value.dateRange.from

            // Ogni preset viene verificato su una ViewModel dedicata: setPresetRange persiste in modo
            // fire-and-forget, quindi selezioni multiple ravvicinate sulla stessa istanza potrebbero
            // risolversi fuori ordine e non sono rappresentative del calcolo del range in sé.
            multiYearPresets.forEach { preset ->
                val presetSettingsRepository = FakeSettingsRepository()
                val presetViewModel =
                    ChartsViewModel(
                        getTransactionsByDateRangeUseCase = GetTransactionsByDateRangeUseCase(fakeRepo, testDispatcher),
                        getDateFilterStateUseCase =
                            GetSettingUseCase<SavedDateFilter>(getter = presetSettingsRepository::getDateFilterState),
                        setDateFilterStateUseCase =
                            SetSettingUseCase<SavedDateFilter>(setter = presetSettingsRepository::setDateFilterState),
                        settingsRepository = presetSettingsRepository,
                        dispatcher = testDispatcher,
                        performanceTracker = mockk(relaxed = true),
                        segmentationTracker = mockk(relaxed = true),
                        analyticsManager = mockk(relaxed = true),
                    )
                presetViewModel.emitEvent(ChartEvent.SetPresetRangeEvent(preset))
                advanceUntilIdle()

                val range = presetViewModel.state.value.dateRange
                // Ogni preset più lungo deve produrre un "from" più indietro nel tempo del precedente.
                assertTrue(range.from <= previousFrom)
                previousFrom = range.from
            }
        }
}
