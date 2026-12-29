package com.antcashmanager.android.ui.transactions

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.EngagementTracker
import com.antcashmanager.android.ui.screen.transactions.TransactionsViewModel
import com.antcashmanager.android.ui.screen.transactions.event.TransactionsEvent
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionSuggestions
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.settings.SetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.DeleteTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit test di integrazione per [TransactionsViewModel]: stato reattivo su
 * transazioni/categorie, filtri, ricerca e persistenza del filtro data.
 *
 * La verifica puntuale del wiring con le UseCase (insert/update/delete,
 * gestione errori) è in [TransactionsViewModelMockkTest].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelTest : BaseUnitTest() {
    private lateinit var transactionsFlow: MutableStateFlow<List<Transaction>>
    private lateinit var categoriesFlow: MutableStateFlow<List<Category>>
    private lateinit var dateFilterFlow: MutableStateFlow<SavedDateFilter>
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var settingsRepository: SettingsRepository
    private var extraSuggestionTitles: List<String> = emptyList()
    private lateinit var engagementTracker: EngagementTracker
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var viewModel: TransactionsViewModel

    @Before
    fun setup() {
        transactionsFlow = MutableStateFlow(emptyList())
        categoriesFlow = MutableStateFlow(emptyList())
        dateFilterFlow = MutableStateFlow(SavedDateFilter(presetIndex = 1, from = System.currentTimeMillis() - WEEK_IN_MILLIS, to = System.currentTimeMillis()))
        extraSuggestionTitles = emptyList()
        transactionRepository = mockk()
        categoryRepository = mockk()
        settingsRepository = mockk(relaxed = true)
        engagementTracker = mockk(relaxed = true)
        analyticsManager = mockk(relaxed = true)
        stubRepositories()
        viewModel = buildViewModel()
    }

    private fun stubRepositories() {
        every { transactionRepository.getAllTransactions() } returns transactionsFlow
        every { categoryRepository.getAllCategories() } returns categoriesFlow
        every { settingsRepository.getDateFilterState() } returns dateFilterFlow
        coEvery { settingsRepository.setDateFilterState(any()) } answers { dateFilterFlow.value = firstArg() }
        every { settingsRepository.getTransactionDisplayType() } returns MutableStateFlow(com.antcashmanager.domain.model.TransactionDisplayType.TREND)
        every { settingsRepository.getDateFilterExpanded() } returns MutableStateFlow(false)

        coEvery { transactionRepository.insertTransaction(any()) } answers {
            val transaction = firstArg<Transaction>()
            val id = if (transaction.id != 0L) transaction.id else (transactionsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1
            transactionsFlow.value = transactionsFlow.value + transaction.copy(id = id)
            id
        }
        coEvery { transactionRepository.updateTransaction(any()) } answers {
            val updated = firstArg<Transaction>()
            transactionsFlow.value = transactionsFlow.value.map { if (it.id == updated.id) updated else it }
        }
        coEvery { transactionRepository.deleteTransaction(any()) } answers {
            val toDelete = firstArg<Transaction>()
            transactionsFlow.value = transactionsFlow.value.filterNot { it.id == toDelete.id }
        }
        coEvery { transactionRepository.getSuggestions(any()) } answers {
            val since = firstArg<Long>()
            val filtered = transactionsFlow.value.filter { it.timestamp >= since }
            // Se il test ha impostato una sorgente di suggerimenti dedicata, sostituisce i titoli
            // derivati dalle transazioni (replica il comportamento del vecchio Fake dedicato).
            val titles = extraSuggestionTitles.ifEmpty { filtered.map { it.title }.filter { it.isNotBlank() } }
            TransactionSuggestions(
                titles = titles.distinct(),
                payees = filtered.map { it.payee }.filter { it.isNotBlank() }.distinct(),
                notes = filtered.map { it.notes }.filter { it.isNotBlank() }.distinct(),
                locations = filtered.map { it.location }.filter { it.isNotBlank() }.distinct(),
                tags = filtered.map { it.tags }.filter { it.isNotBlank() }.distinct(),
            )
        }
        every { settingsRepository.getSuggestionsEnabled() } returns MutableStateFlow(true)
        every { settingsRepository.getSuggestionsClearedAt() } returns MutableStateFlow(null)
    }

    private fun buildViewModel(): TransactionsViewModel =
        TransactionsViewModel(
            getTransactionsUseCase = GetTransactionsUseCase(transactionRepository, testDispatcher),
            insertTransactionUseCase = InsertTransactionUseCase(transactionRepository, testDispatcher),
            updateTransactionUseCase = UpdateTransactionUseCase(transactionRepository, testDispatcher),
            deleteTransactionUseCase = DeleteTransactionUseCase(transactionRepository, testDispatcher),
            getCategoriesUseCase = GetCategoriesUseCase(categoryRepository, testDispatcher),
            filterTransactionsUseCase = FilterTransactionsUseCase(testDispatcher),
            getTransactionSuggestionsUseCase = GetTransactionSuggestionsUseCase(transactionRepository, settingsRepository, testDispatcher),
            getDateFilterStateUseCase = GetSettingUseCase(getter = settingsRepository::getDateFilterState, dispatcher = testDispatcher),
            setDateFilterStateUseCase = SetSettingUseCase(setter = settingsRepository::setDateFilterState, dispatcher = testDispatcher),
            settingsRepository = settingsRepository,
            dispatcher = testDispatcher,
            engagementTracker = engagementTracker,
            analyticsManager = analyticsManager,
        )

    @Test
    fun init_shouldHaveEmptyTransactionsList_whenViewModelIsInitialized() =
        runViewModelTest {
            assertTrue(viewModel.state.value.isLoading)
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isLoading)
            assertTrue(viewModel.state.value.transactions.isEmpty())
            collectJob.cancel()
        }

    @Test
    fun init_shouldHaveEmptyCategoriesList_whenViewModelIsInitialized() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            assertTrue(viewModel.state.value.categories.isEmpty())
            collectJob.cancel()
        }

    @Test
    fun addTransaction_shouldAddNewTransaction_whenCalled() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            val now = System.currentTimeMillis()
            viewModel.emitEvent(TransactionsEvent.AddTransactionEvent(title = "Lunch", amount = 15.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now))
            advanceUntilIdle()

            assertEquals(1, viewModel.state.value.transactions.size)
            assertEquals("Lunch", viewModel.state.value.transactions.first().title)
            assertEquals(-15.0, viewModel.state.value.transactions.first().amount, 0.01)
            assertEquals(TransactionType.EXPENSE, viewModel.state.value.transactions.first().type)
            collectJob.cancel()
        }

    @Test
    fun deleteTransaction_shouldRemoveTransaction_whenCalled() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            val now = System.currentTimeMillis()
            val transaction = Transaction(id = 1, title = "Coffee", amount = 3.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now)
            transactionsFlow.value = listOf(transaction)
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.transactions.size)

            viewModel.emitEvent(TransactionsEvent.DeleteTransactionEvent(transaction))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.transactions.isEmpty())
            collectJob.cancel()
        }

    @Test
    fun updateTransaction_shouldUpdateExistingTransaction_whenCalled() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            val now = System.currentTimeMillis()
            val transaction = Transaction(id = 1, title = "Coffee", amount = 3.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now)
            transactionsFlow.value = listOf(transaction)
            advanceUntilIdle()

            val updated = transaction.copy(title = "Espresso", amount = 2.5)
            viewModel.emitEvent(TransactionsEvent.UpdateTransactionEvent(updated))
            advanceUntilIdle()

            assertEquals(1, viewModel.state.value.transactions.size)
            assertEquals("Espresso", viewModel.state.value.transactions.first().title)
            assertEquals(-2.5, viewModel.state.value.transactions.first().amount, 0.01)
            collectJob.cancel()
        }

    @Test
    fun categories_shouldReflectRepositoryData_whenRepositoryEmitsCategories() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            categoriesFlow.value =
                listOf(
                    Category(id = 1, name = "Food", icon = "restaurant", color = 0xFFE57373),
                    Category(id = 2, name = "Transport", icon = "directions_bus", color = 0xFF81C784),
                )
            advanceUntilIdle()

            assertEquals(2, viewModel.state.value.categories.size)
            assertEquals("Food", viewModel.state.value.categories[0].name)
            assertEquals("Transport", viewModel.state.value.categories[1].name)
            collectJob.cancel()
        }

    @Test
    fun addTransaction_shouldAddIncomeWithPositiveAmount_whenTypeIsIncome() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            val now = System.currentTimeMillis()
            viewModel.emitEvent(TransactionsEvent.AddTransactionEvent(title = "Salary", amount = 3000.0, category = "Work", type = TransactionType.INCOME, timestamp = now))
            advanceUntilIdle()

            assertEquals(1, viewModel.state.value.transactions.size)
            assertEquals(TransactionType.INCOME, viewModel.state.value.transactions.first().type)
            assertEquals(3000.0, viewModel.state.value.transactions.first().amount, 0.01)
            collectJob.cancel()
        }

    @Test
    fun searchQuery_shouldFilterTransactionsByTitle_whenQueryIsUpdated() =
        runViewModelTest {
            viewModel.viewModelScope.cancel()

            val now = System.currentTimeMillis()
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Salary April", amount = 2500.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2, title = "Groceries", amount = 85.50, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val testViewModel = buildViewModel()
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { testViewModel.state.collect {} }
            advanceUntilIdle()

            testViewModel.emitEvent(TransactionsEvent.SetDateRangeEvent(0L, Long.MAX_VALUE))
            advanceUntilIdle()

            testViewModel.emitEvent(TransactionsEvent.UpdateSearchQueryEvent("salary"))
            advanceUntilIdle()

            assertEquals("salary", testViewModel.state.value.searchQuery)
            assertEquals(1, testViewModel.state.value.filteredTransactions.size)
            assertEquals("Salary April", testViewModel.state.value.filteredTransactions.first().title)
            collectJob.cancel()
            testViewModel.viewModelScope.cancel()
        }

    @Test
    fun searchQuery_shouldMatchAmountWithCommaSeparator_whenSearchingForAmount() =
        runViewModelTest {
            val now = System.currentTimeMillis()
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Groceries", amount = 85.50, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 2, title = "Salary", amount = 2500.0, category = "Work", type = TransactionType.INCOME, timestamp = now),
                )

            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.SetDateRangeEvent(0L, Long.MAX_VALUE))
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.UpdateSearchQueryEvent("85,5"))
            advanceUntilIdle()

            assertFalse(viewModel.state.value.filteredTransactions.isEmpty())
            assertEquals("Groceries", viewModel.state.value.filteredTransactions.first().title)
            collectJob.cancel()
        }

    @Test
    fun emitEvent_shouldPersistCustomTransactionsFilter_whenSetDateRangeIsReceived() =
        runViewModelTest {
            val from = 1_710_000_000_000L
            val to = 1_710_900_000_000L

            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.SetDateRangeEvent(from = from, to = to))
            advanceUntilIdle()

            assertEquals(SavedDateFilter.CUSTOM_PRESET_INDEX, viewModel.state.value.selectedPresetIndex)
            assertEquals(from, dateFilterFlow.value.from)
            assertEquals(to, dateFilterFlow.value.to)
            collectJob.cancel()
        }

    @Test
    fun init_shouldRestoreSavedTransactionsDateFilter_whenViewModelIsRecreated() =
        runViewModelTest {
            val from = 1_711_000_000_000L
            val to = 1_711_900_000_000L
            dateFilterFlow.value = SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = from, to = to)

            val restoredViewModel = buildViewModel()
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { restoredViewModel.state.collect {} }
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
            val staleStoredFrom = staleStoredTo - WEEK_IN_MILLIS
            dateFilterFlow.value = SavedDateFilter(presetIndex = 1, from = staleStoredFrom, to = staleStoredTo)

            val restoredViewModel = buildViewModel()
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { restoredViewModel.state.collect {} }
            advanceUntilIdle()

            assertTrue(
                "dateRangeTo deve essere > staleStoredTo per i preset non-custom",
                restoredViewModel.state.value.dateRangeTo > staleStoredTo,
            )
            assertEquals(1, restoredViewModel.state.value.selectedPresetIndex)
            collectJob.cancel()
            restoredViewModel.viewModelScope.cancel()
        }

    @Test
    fun addTransaction_shouldAppearInFilteredTransactions_whenTimestampIsAfterStoredFilterTo() =
        runViewModelTest {
            viewModel.viewModelScope.cancel()

            val staleStoredTo = System.currentTimeMillis() - (60L * 60 * 1000)
            val staleStoredFrom = staleStoredTo - WEEK_IN_MILLIS
            dateFilterFlow.value = SavedDateFilter(presetIndex = 1, from = staleStoredFrom, to = staleStoredTo)

            val testViewModel = buildViewModel()
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { testViewModel.state.collect {} }
            advanceUntilIdle()

            val transactionTimestamp = System.currentTimeMillis()
            testViewModel.emitEvent(TransactionsEvent.AddTransactionEvent(title = "Caffè", amount = 2.0, category = "Food", type = TransactionType.EXPENSE, timestamp = transactionTimestamp))
            advanceUntilIdle()

            assertEquals(
                "La transazione deve comparire subito in filteredTransactions",
                1,
                testViewModel.state.value.filteredTransactions.size,
            )
            assertEquals("Caffè", testViewModel.state.value.filteredTransactions.first().title)
            collectJob.cancel()
            testViewModel.viewModelScope.cancel()
        }

    @Test
    fun emitEvent_shouldUpdatePendingFilters_whenFilterEventsAreReceived() =
        runViewModelTest {
            viewModel.viewModelScope.cancel()

            val testViewModel = buildViewModel()
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { testViewModel.state.collect {} }
            advanceUntilIdle()

            testViewModel.emitEvent(TransactionsEvent.UpdateCategoryFilterEvent("Work"))
            testViewModel.emitEvent(TransactionsEvent.UpdateTransactionTypeFilterEvent(TransactionType.INCOME))
            testViewModel.emitEvent(TransactionsEvent.UpdatePaymentTypeFilterEvent(PaymentType.CASH))
            advanceUntilIdle()

            assertEquals("Work", testViewModel.state.value.pendingCategory)
            assertEquals(TransactionType.INCOME, testViewModel.state.value.pendingTransactionType)
            assertEquals(PaymentType.CASH, testViewModel.state.value.pendingPaymentType)
            assertNull(testViewModel.state.value.selectedCategory)
            assertNull(testViewModel.state.value.selectedTransactionType)
            assertNull(testViewModel.state.value.selectedPaymentType)

            collectJob.cancel()
            testViewModel.viewModelScope.cancel()
        }

    @Test
    fun applyFilters_shouldMakePendingFiltersActive_whenCalled() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.UpdateCategoryFilterEvent("Work"))
            viewModel.emitEvent(TransactionsEvent.ApplyFiltersEvent)
            advanceUntilIdle()

            assertEquals("Work", viewModel.state.value.selectedCategory)
            collectJob.cancel()
        }

    @Test
    fun cancelFilterChanges_shouldResetPendingToActive_whenCalled() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.UpdateCategoryFilterEvent("Work"))
            advanceUntilIdle()
            assertEquals("Work", viewModel.state.value.pendingCategory)
            assertNull(viewModel.state.value.selectedCategory)

            viewModel.emitEvent(TransactionsEvent.CancelFilterChangesEvent)
            advanceUntilIdle()

            assertNull(viewModel.state.value.pendingCategory)
            collectJob.cancel()
        }

    @Test
    fun clearAllFilters_shouldResetAllFilters_whenCalled() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.UpdateCategoryFilterEvent("Work"))
            viewModel.emitEvent(TransactionsEvent.ApplyFiltersEvent)
            viewModel.emitEvent(TransactionsEvent.UpdateSearchQueryEvent("Salary"))
            advanceUntilIdle()

            assertEquals("Work", viewModel.state.value.selectedCategory)
            assertEquals("Salary", viewModel.state.value.searchQuery)

            viewModel.emitEvent(TransactionsEvent.ClearAllFiltersEvent)
            advanceUntilIdle()

            assertNull(viewModel.state.value.selectedCategory)
            assertEquals("", viewModel.state.value.searchQuery)
            assertNull(viewModel.state.value.pendingCategory)
            assertEquals("", viewModel.state.value.pendingSearchQuery)

            collectJob.cancel()
        }

    @Test
    fun toggleEvents_shouldUpdateExpansionState_whenReceived() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isSearchExpanded)
            viewModel.emitEvent(TransactionsEvent.ToggleSearchExpandedEvent)
            advanceUntilIdle()
            assertTrue(viewModel.state.value.isSearchExpanded)

            assertFalse(viewModel.state.value.isFiltersExpanded)
            viewModel.emitEvent(TransactionsEvent.ToggleFiltersExpandedEvent)
            advanceUntilIdle()
            assertTrue(viewModel.state.value.isFiltersExpanded)

            collectJob.cancel()
        }

    @Test
    fun selectPreset_shouldUpdateDateRange_whenCalled() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.SelectPresetEvent(0))
            advanceUntilIdle()

            assertEquals(0, viewModel.state.value.selectedPresetIndex)
            assertEquals(0, dateFilterFlow.value.presetIndex)

            collectJob.cancel()
        }

    @Test
    fun setDateRange_shouldNormalizeDates_whenFromIsGreaterThanTo() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            val from = 2000L
            val to = 1000L
            viewModel.emitEvent(TransactionsEvent.SetDateRangeEvent(from, to))
            advanceUntilIdle()

            assertEquals(1000L, viewModel.state.value.dateRangeFrom)
            assertEquals(2000L, viewModel.state.value.dateRangeTo)

            collectJob.cancel()
        }

    @Test
    fun filteredTransactions_shouldEnrichWithCategoryData_whenCategoryExistsInRepo() =
        runViewModelTest {
            val now = System.currentTimeMillis()
            val category = Category(id = 1, name = "Food", icon = "restaurant", color = 0xFFFF0000)
            categoriesFlow.value = listOf(category)

            val transaction =
                Transaction(
                    id = 1,
                    title = "Lunch",
                    amount = 10.0,
                    category = "Food",
                    type = TransactionType.EXPENSE,
                    timestamp = now,
                    categoryIcon = "", // Dato mancante
                    categoryColor = 0xFF90A4AE, // Colore di default
                )
            transactionsFlow.value = listOf(transaction)

            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            val enriched = viewModel.state.value.filteredTransactions.first()
            assertEquals("restaurant", enriched.categoryIcon)
            assertEquals(0xFFFF0000, enriched.categoryColor)

            collectJob.cancel()
        }

    @Test
    fun searchSuggestions_shouldProvideSuggestions_whenQueryIsNotEmpty() =
        runViewModelTest {
            val now = System.currentTimeMillis()
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Groceries", amount = 10.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 2, title = "Green Tea", amount = 5.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                )

            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.UpdateSearchQueryEvent("Gr"))
            advanceUntilIdle()

            val suggestions = viewModel.state.value.searchSuggestions
            assertTrue(suggestions.contains("Groceries"))
            assertTrue(suggestions.contains("Green Tea"))
            assertFalse(suggestions.contains("Gr"))

            collectJob.cancel()
        }

    @Test
    fun searchSuggestions_shouldBeEmpty_whenQueryIsBlank() =
        runViewModelTest {
            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.UpdateSearchQueryEvent("   "))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.searchSuggestions.isEmpty())
            collectJob.cancel()
        }

    @Test
    fun searchSuggestions_shouldLimitHistoryTo3AndCombineWithSuggestions() =
        runViewModelTest {
            val now = System.currentTimeMillis()
            // Cronologia: 4 titoli corrispondenti
            transactionsFlow.value =
                listOf(
                    Transaction(id = 1, title = "Apple", amount = 1.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 2, title = "Apricot", amount = 1.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 3, title = "Application", amount = 1.0, category = "Tech", type = TransactionType.EXPENSE, timestamp = now),
                    Transaction(id = 4, title = "Apartment", amount = 1.0, category = "Rent", type = TransactionType.EXPENSE, timestamp = now),
                )
            // Suggerimenti: 2 titoli corrispondenti (uno duplicato con la cronologia)
            extraSuggestionTitles = listOf("Apple", "Appendix")

            val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
            advanceUntilIdle()

            viewModel.emitEvent(TransactionsEvent.UpdateSearchQueryEvent("Ap"))
            advanceUntilIdle()

            val suggestions = viewModel.state.value.searchSuggestions
            // 3 dalla cronologia + 1 dai suggerimenti (Appendix) = 4 totali
            // "Apartment" è il 4° in cronologia, va escluso se la cronologia è limitata a 3
            assertEquals(4, suggestions.size)
            assertTrue(suggestions.contains("Apple"))
            assertTrue(suggestions.contains("Apricot"))
            assertTrue(suggestions.contains("Application"))
            assertTrue(suggestions.contains("Appendix"))
            assertFalse(suggestions.contains("Apartment"))

            collectJob.cancel()
        }

    private companion object {
        const val WEEK_IN_MILLIS = 7L * 24 * 60 * 60 * 1000
    }
}
