package com.antcashmanager.android.ui.screen.home

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.SegmentationTracker
import com.antcashmanager.android.ui.screen.home.event.HomeEvent
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionSuggestions
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.realBalance.GetLatestRealBalanceUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit test per [HomeViewModel]: totali, saldo, breakdown per tipo di pagamento,
 * filtro per data e selezione transazione.
 *
 * La logica di search/suggerimenti è coperta da [HomeViewModelSearchTest].
 */
private const val WEEK_IN_MILLIS = 7L * 24 * 60 * 60 * 1000

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest : BaseUnitTest() {
    private lateinit var transactionsFlow: MutableStateFlow<List<Transaction>>
    private lateinit var dateFilterFlow: MutableStateFlow<SavedDateFilter>
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var realBalanceRepository: RealBalanceRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        transactionsFlow = MutableStateFlow(emptyList())
        val now = System.currentTimeMillis()
        dateFilterFlow = MutableStateFlow(SavedDateFilter(presetIndex = 1, from = now - WEEK_IN_MILLIS, to = now))
        transactionRepository = mockk()
        settingsRepository = mockk(relaxed = true)
        categoryRepository = mockk()
        realBalanceRepository = mockk()
        stubRepositories()
        viewModel = buildViewModel()
    }

    @After
    override fun tearDownDispatchers() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
            testDispatcher.scheduler.advanceUntilIdle()
        }
        super.tearDownDispatchers()
    }

    private fun stubRepositories() {
        every { transactionRepository.getAllTransactions() } returns transactionsFlow
        coEvery { transactionRepository.getSuggestions(any()) } returns TransactionSuggestions()
        every { categoryRepository.getAllCategories() } returns MutableStateFlow(emptyList<Category>())
        every { settingsRepository.getDateFilterState() } returns dateFilterFlow
        coEvery { settingsRepository.setDateFilterState(any()) } answers { dateFilterFlow.value = firstArg() }
        every { settingsRepository.getHomeTopCardsOrder() } returns MutableStateFlow(HomeConstant.DEFAULT_TOP_CARDS_ORDER)
        every { settingsRepository.getDateFilterExpanded() } returns MutableStateFlow(false)
        every { settingsRepository.getShowPaymentTypeBreakdown() } returns MutableStateFlow(false)
        every { settingsRepository.getShowQuickInsightsCard() } returns MutableStateFlow(false)
        every { settingsRepository.getShowRealBalanceCard() } returns MutableStateFlow(true)
        every { realBalanceRepository.getLatest() } returns MutableStateFlow(null)
        every { settingsRepository.getReduceMotion() } returns MutableStateFlow(false)
        every { settingsRepository.getTransactionDisplayType() } returns
            MutableStateFlow(com.antcashmanager.domain.model.TransactionDisplayType.TREND)
        every { settingsRepository.getHasSeenFunctionalityPrompt() } returns MutableStateFlow(false)
        every { settingsRepository.getMealVoucherValue() } returns MutableStateFlow(0.0)
        every { settingsRepository.getSuggestionsEnabled() } returns MutableStateFlow(true)
        every { settingsRepository.getSuggestionsClearedAt() } returns MutableStateFlow(null)
    }

    private fun buildViewModel(segmentationTracker: SegmentationTracker = mockk(relaxed = true)): HomeViewModel =
        HomeViewModel(
            getTransactionsUseCase = GetTransactionsUseCase(transactionRepository, testDispatcher),
            filterTransactionsUseCase = FilterTransactionsUseCase(testDispatcher),
            getTransactionSuggestionsUseCase = GetTransactionSuggestionsUseCase(transactionRepository, settingsRepository, testDispatcher),
            getDateFilterStateUseCase = GetSettingUseCase(getter = settingsRepository::getDateFilterState, dispatcher = testDispatcher),
            setDateFilterStateUseCase = SetSettingUseCase(setter = settingsRepository::setDateFilterState, dispatcher = testDispatcher),
            getCategoriesUseCase = GetCategoriesUseCase(categoryRepository, testDispatcher),
            getLatestRealBalanceUseCase = GetLatestRealBalanceUseCase(realBalanceRepository, testDispatcher),
            settingsRepository = settingsRepository,
            dispatcher = testDispatcher,
            searchDebounceMs = 0L,
            segmentationTracker = segmentationTracker,
            analyticsManager = mockk<AnalyticsManager>(relaxed = true),
        )

    @Test
    fun transactions_shouldBeEmpty_whenViewModelIsInitialized() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            assertTrue(viewModel.state.value.filteredTransactions.isEmpty())
            collectJob.cancel()
        }

    @Test
    fun transactions_shouldReflectRepositoryData_whenDateRangeIncludesAllTransactions() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2, title = "Groceries", amount = 50.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(0L, Long.MAX_VALUE))
            advanceUntilIdle()

            assertEquals(2, viewModel.state.value.filteredTransactions.size)
            assertEquals("Salary", viewModel.state.value.filteredTransactions[0].title)
            assertEquals("Groceries", viewModel.state.value.filteredTransactions[1].title)
            collectJob.cancel()
        }

    @Test
    fun stateTransactions_shouldUpdate_whenRepositoryEmitsNewData() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()
            assertTrue(viewModel.state.value.transactions.isEmpty())

            val now = dateFilterFlow.value.to - 1L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Bonus", amount = 500.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                )
            advanceUntilIdle()

            assertEquals(1, viewModel.state.value.transactions.size)
            assertEquals("Bonus", viewModel.state.value.transactions.first().title)
            collectJob.cancel()
        }

    @Test
    fun transactions_shouldContainIncomeAndExpenseWithNormalizedAmounts_whenRepositoryHasMixedTypes() =
        runViewModelTest {
            dateFilterFlow.value = SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = 0L, to = Long.MAX_VALUE)

            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 3000.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2, title = "Rent", amount = 800.0, category = "Housing", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(0L, Long.MAX_VALUE))
            advanceUntilIdle()

            val incomes = viewModel.state.value.filteredTransactions.filter { it.type == TransactionType.INCOME }
            val expenses = viewModel.state.value.filteredTransactions.filter { it.type == TransactionType.EXPENSE }
            assertEquals(1, incomes.size)
            assertEquals(1, expenses.size)
            assertEquals(3000.0, incomes.first().amount, 0.01)
            assertEquals(-800.0, expenses.first().amount, 0.01)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldSetSelectedTransaction_whenShowTransactionDetailsIsReceived() =
        runViewModelTest {
            val now = dateFilterFlow.value.to - 1_000L
            val transaction = Transaction(id = 1, title = "Test Transaction", amount = 100.0, category = "Test", type = TransactionType.INCOME, timestamp = now)
            transactionsFlow.value = listOf(transaction)

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.ShowTransactionDetailsEvent(transaction))
            advanceUntilIdle()

            assertEquals(transaction, viewModel.state.value.selectedTransaction)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldClearSelectedTransaction_whenDismissTransactionDetailsIsReceived() =
        runViewModelTest {
            val now = dateFilterFlow.value.to - 1_000L
            val transaction = Transaction(id = 1, title = "Test Transaction", amount = 100.0, category = "Test", type = TransactionType.INCOME, timestamp = now)
            transactionsFlow.value = listOf(transaction)

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.ShowTransactionDetailsEvent(transaction))
            advanceUntilIdle()
            assertEquals(transaction, viewModel.state.value.selectedTransaction)

            viewModel.emitEvent(HomeEvent.DismissTransactionDetailsEvent)
            advanceUntilIdle()
            assertEquals(null, viewModel.state.value.selectedTransaction)
            collectJob.cancel()
        }

    @Test
    fun balanceByPaymentType_shouldCalculatePerPaymentType_whenTransactionsContainMixedPaymentTypes() =
        runViewModelTest {
            val now = dateFilterFlow.value.to - 1_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now, paymentType = PaymentType.ELECTRONIC),
                    Transaction(id = 2, title = "Cash Bonus", amount = 300.0, category = "Work", type = TransactionType.INCOME, timestamp = now, paymentType = PaymentType.CASH),
                    Transaction(id = 3, title = "Groceries", amount = 150.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now, paymentType = PaymentType.CASH),
                    Transaction(id = 4, title = "Meal Voucher", amount = 50.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now, paymentType = PaymentType.MEAL_VOUCHERS),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val balanceByPaymentType = viewModel.state.value.balanceByPaymentType
            // ELECTRONIC: 2000 income = 2000
            assertEquals(2000.0, balanceByPaymentType[PaymentType.ELECTRONIC] ?: 0.0, 0.01)
            // CASH: 300 income - 150 expense = 150
            assertEquals(150.0, balanceByPaymentType[PaymentType.CASH] ?: 0.0, 0.01)
            // MEAL_VOUCHERS: 0 income - 50 expense = -50
            assertEquals(-50.0, balanceByPaymentType[PaymentType.MEAL_VOUCHERS] ?: 0.0, 0.01)
            collectJob.cancel()
        }

    @Test
    fun balanceByPaymentType_shouldExcludePaymentType_whenNetBalanceIsZero() =
        runViewModelTest {
            val now = dateFilterFlow.value.to - 1_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Income", amount = 100.0, category = "Work", type = TransactionType.INCOME, timestamp = now, paymentType = PaymentType.ELECTRONIC),
                    Transaction(id = 2, title = "Expense", amount = 100.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now, paymentType = PaymentType.ELECTRONIC),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val balanceByPaymentType = viewModel.state.value.balanceByPaymentType
            assertFalse(balanceByPaymentType.containsKey(PaymentType.ELECTRONIC))
            collectJob.cancel()
        }

    @Test
    fun balanceByPaymentType_shouldBeEmpty_whenThereAreNoTransactions() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            assertTrue(viewModel.state.value.balanceByPaymentType.isEmpty())
            collectJob.cancel()
        }

    @Test
    fun balanceByPaymentType_shouldIncludeOnlyTransactionsWithinDefaultDateFilter_whenInitialized() =
        runViewModelTest {
            val inRangeTimestamp = dateFilterFlow.value.to - 1_000L
            val outOfRangeTimestamp = dateFilterFlow.value.from - 1_000L

            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Recent Income", amount = 1000.0, category = "Work", type = TransactionType.INCOME, timestamp = inRangeTimestamp, paymentType = PaymentType.ELECTRONIC),
                    Transaction(id = 2, title = "Old Income", amount = 500.0, category = "Work", type = TransactionType.INCOME, timestamp = outOfRangeTimestamp, paymentType = PaymentType.CASH),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val balanceByPaymentType = viewModel.state.value.balanceByPaymentType
            assertEquals(1000.0, balanceByPaymentType[PaymentType.ELECTRONIC] ?: 0.0, 0.01)
            assertFalse(
                "Old Income dovrebbe essere escluso dal filtro data",
                balanceByPaymentType.containsKey(PaymentType.CASH),
            )
            collectJob.cancel()
        }

    @Test
    fun totalsAndBalance_shouldBeCalculatedCorrectly_whenTransactionsContainIncomeAndExpense() =
        runViewModelTest {
            val now = dateFilterFlow.value.to - 1_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2, title = "Freelance", amount = 500.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 3, title = "Rent", amount = 800.0, category = "Home", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 4, title = "Groceries", amount = 200.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(0L, Long.MAX_VALUE))
            advanceUntilIdle()

            val uiState = viewModel.state.value
            assertEquals(2500.0, uiState.totalIncome, 0.01)
            assertEquals(-1000.0, uiState.totalExpense, 0.01)
            assertEquals(1500.0, uiState.balance, 0.01)
            collectJob.cancel()
        }

    @Test
    fun totals_shouldUseNormalizedAmountSigns_whenStoredTransactionSignsAreInconsistent() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    // Segno sbagliato per INCOME in storage -> va normalizzato a positivo
                    Transaction(id = 1, title = "Refund", amount = -120.0, category = "Other", type = TransactionType.INCOME, timestamp = now),
                    // Segno sbagliato per EXPENSE in storage -> va normalizzato a negativo
                    Transaction(id = 2, title = "Coffee", amount = 20.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(0L, Long.MAX_VALUE))
            advanceUntilIdle()

            val uiState = viewModel.state.value
            assertEquals(120.0, uiState.totalIncome, 0.01)
            assertEquals(-20.0, uiState.totalExpense, 0.01)
            assertEquals(100.0, uiState.balance, 0.01)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldUpdateTotals_whenSetDateRangeIsReceived() =
        runViewModelTest {
            val recentTimestamp = 1_720_000_000_000L
            val rangeFrom = 1_719_800_000_000L
            val rangeTo = 1_720_100_000_000L
            val oldTimestamp = 1_718_000_000_000L

            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Recent Income", amount = 1000.0, category = "Work", type = TransactionType.INCOME, timestamp = recentTimestamp),
                    Transaction(id = 2, title = "Recent Expense", amount = 300.0, category = "Food", type = TransactionType.EXPENSE, timestamp = recentTimestamp),
                    Transaction(id = 3, title = "Old Income", amount = 900.0, category = "Work", type = TransactionType.INCOME, timestamp = oldTimestamp),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(rangeFrom, rangeTo))
            advanceUntilIdle()

            val uiState = viewModel.state.value
            assertEquals(1000.0, uiState.totalIncome, 0.01)
            assertEquals(-300.0, uiState.totalExpense, 0.01)
            assertEquals(700.0, uiState.balance, 0.01)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldPersistCustomFilterState_whenSetDateRangeIsReceived() =
        runViewModelTest {
            val from = 1_700_000_000_000L
            val to = 1_700_100_000_000L

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(from, to))
            advanceUntilIdle()

            assertEquals(SavedDateFilter.CUSTOM_PRESET_INDEX, viewModel.state.value.selectedPresetIndex)
            assertEquals(from, dateFilterFlow.value.from)
            assertEquals(to, dateFilterFlow.value.to)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldNormalizeRange_whenFromIsGreaterThanTo() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val larger = 1_710_100_000_000L
            val smaller = 1_710_000_000_000L
            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(from = larger, to = smaller))
            advanceUntilIdle()

            assertEquals(smaller, dateFilterFlow.value.from)
            assertEquals(larger, dateFilterFlow.value.to)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldKeepConsistentRange_whenPersistDateFilterFails() =
        runViewModelTest {
            coEvery { settingsRepository.setDateFilterState(any()) } throws IllegalStateException("persist-failed")
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val from = 1_712_000_000_000L
            val to = 1_712_100_000_000L
            viewModel.emitEvent(HomeEvent.SetDateRangeEvent(from = from, to = to))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.dateRangeFrom <= viewModel.state.value.dateRangeTo)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldPersistPresetFilter_whenSelectPresetEventIsReceived() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val presetIndex = 2
            viewModel.emitEvent(HomeEvent.SelectPresetEvent(presetIndex))
            advanceUntilIdle()

            assertEquals(presetIndex, dateFilterFlow.value.presetIndex)
            assertTrue(dateFilterFlow.value.to >= dateFilterFlow.value.from)
            collectJob.cancel()
        }

    @Test
    fun state_shouldRestoreSavedCustomHomeFilter_whenViewModelIsRecreated() =
        runViewModelTest {
            val from = 1_701_000_000_000L
            val to = 1_701_500_000_000L
            dateFilterFlow.value = SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = from, to = to)

            val restoredViewModel = buildViewModel()
            val collectJob = launch { restoredViewModel.state.collect {} }
            advanceUntilIdle()

            assertEquals(SavedDateFilter.CUSTOM_PRESET_INDEX, restoredViewModel.state.value.selectedPresetIndex)
            assertEquals(from, restoredViewModel.state.value.dateRangeFrom)
            assertEquals(to, restoredViewModel.state.value.dateRangeTo)
            collectJob.cancel()
            restoredViewModel.viewModelScope.cancel()
        }

    @Test
    fun init_shouldUseDynamicDateRangeTo_whenRestoringNonCustomPreset() =
        runViewModelTest {
            // Filtro salvato con preset non-custom e un "to" stantio (passato di 1 ora)
            val staleStoredTo = System.currentTimeMillis() - (60L * 60 * 1000)
            val staleStoredFrom = staleStoredTo - (7L * 24 * 60 * 60 * 1000)
            dateFilterFlow.value = SavedDateFilter(presetIndex = 1, from = staleStoredFrom, to = staleStoredTo)

            val restoredViewModel = buildViewModel()
            val collectJob = launch { restoredViewModel.state.collect {} }
            advanceUntilIdle()

            // dateRangeTo deve essere >= staleStoredTo (ricalcolato dinamicamente come "adesso")
            assertTrue(
                "dateRangeTo deve essere > staleStoredTo per i preset non-custom",
                restoredViewModel.state.value.dateRangeTo > staleStoredTo,
            )
            assertEquals(1, restoredViewModel.state.value.selectedPresetIndex)
            collectJob.cancel()
            restoredViewModel.viewModelScope.cancel()
        }
}
