package com.antcashmanager.android.ui.screen.home

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.ui.screen.home.event.HomeEvent
import com.antcashmanager.domain.model.Category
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
 * Unit test per la funzionalità di ricerca di [HomeViewModel]:
 * - Filtro per query (titolo e importo, case-insensitive)
 * - Espansione della search bar
 * - Suggerimenti di ricerca
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelSearchTest : BaseUnitTest() {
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
        dateFilterFlow = MutableStateFlow(SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = 0L, to = Long.MAX_VALUE))
        transactionRepository = mockk()
        settingsRepository = mockk(relaxed = true)
        categoryRepository = mockk()
        realBalanceRepository = mockk()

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

        viewModel =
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
                searchDebounceMs = 0L, // Debounce disabilitato per i test
                segmentationTracker = mockk(relaxed = true),
                analyticsManager = mockk<AnalyticsManager>(relaxed = true),
            )
    }

    @After
    override fun tearDownDispatchers() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
            testDispatcher.scheduler.advanceUntilIdle()
        }
        super.tearDownDispatchers()
    }

    @Test
    fun updateSearchQuery_shouldFilterTransactions_whenQueryIsTyped() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2, title = "Groceries", amount = 50.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 3, title = "Grocery Store", amount = 75.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            assertEquals(3, viewModel.state.value.filteredTransactions.size)

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("gro"))
            advanceUntilIdle()

            assertEquals(2, viewModel.state.value.filteredTransactions.size)
            assertTrue(viewModel.state.value.filteredTransactions.all { it.title.contains("gro", ignoreCase = true) })
            collectJob.cancel()
        }

    @Test
    fun updateSearchQuery_shouldHandleEmptyQuery_whenCleared() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now))

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("Salary"))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.filteredTransactions.size)
            assertEquals("Salary", viewModel.state.value.searchQuery)

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent(""))
            advanceUntilIdle()

            assertEquals(1, viewModel.state.value.filteredTransactions.size)
            assertEquals("", viewModel.state.value.searchQuery)
            collectJob.cancel()
        }

    @Test
    fun updateSearchQuery_shouldBeCaseInsensitive_whenSearching() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now))

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("salary"))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.filteredTransactions.size)

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("SALARY"))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.filteredTransactions.size)

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("SaLaRy"))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.filteredTransactions.size)

            collectJob.cancel()
        }

    @Test
    fun updateSearchQuery_shouldMatchAmount_withDecimalSeparator() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Groceries", amount = 85.50, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 2, title = "Restaurant", amount = 45.75, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("85.50"))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.filteredTransactions.size)
            assertEquals("Groceries", viewModel.state.value.filteredTransactions.first().title)

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("45,75"))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.filteredTransactions.size)
            assertEquals("Restaurant", viewModel.state.value.filteredTransactions.first().title)

            collectJob.cancel()
        }

    @Test
    fun toggleSearchExpanded_shouldToggleState_whenEventIsReceived() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isSearchExpanded)

            viewModel.emitEvent(HomeEvent.ToggleSearchExpandedEvent)
            advanceUntilIdle()
            assertTrue(viewModel.state.value.isSearchExpanded)

            viewModel.emitEvent(HomeEvent.ToggleSearchExpandedEvent)
            advanceUntilIdle()
            assertFalse(viewModel.state.value.isSearchExpanded)

            collectJob.cancel()
        }

    @Test
    fun toggleSearchExpanded_shouldNotClearQuery_whenTogglingState() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now))

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("Salary"))
            advanceUntilIdle()
            assertEquals("Salary", viewModel.state.value.searchQuery)

            viewModel.emitEvent(HomeEvent.ToggleSearchExpandedEvent)
            advanceUntilIdle()

            assertEquals("Salary", viewModel.state.value.searchQuery)
            assertTrue(viewModel.state.value.isSearchExpanded)

            collectJob.cancel()
        }

    @Test
    fun searchSuggestions_shouldAppear_whenQueryIsNotEmpty() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2, title = "Salary Bonus", amount = 500.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            assertEquals("", viewModel.state.value.searchQuery)
            assertTrue(viewModel.state.value.searchSuggestions.isEmpty())

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("Sal"))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.searchSuggestions.isNotEmpty())
            assertTrue(viewModel.state.value.searchSuggestions.any { it.contains("Sal", ignoreCase = true) })

            collectJob.cancel()
        }

    @Test
    fun searchSuggestions_shouldBeEmpty_whenQueryIsEmpty() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now))

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("Sal"))
            advanceUntilIdle()
            assertTrue(viewModel.state.value.searchSuggestions.isNotEmpty())

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent(""))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.searchSuggestions.isEmpty())

            collectJob.cancel()
        }

    @Test
    fun searchQuery_shouldNotMatchPartially_whenQueryDoesNotExist() =
        runViewModelTest {
            val now = 1_700_000_000_000L
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary", amount = 2000.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2, title = "Groceries", amount = 50.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(HomeEvent.UpdateSearchQueryEvent("xyz"))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.filteredTransactions.isEmpty())

            collectJob.cancel()
        }
}
