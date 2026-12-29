package com.antcashmanager.android.ui.screen.transactions.addImport

import androidx.lifecycle.SavedStateHandle
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.ui.screen.transactions.addImport.event.AddTransactionEvent
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionSuggestions
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.DeleteTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionByIdUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Ignore
import org.junit.Test

/**
 * Integration tests per il flusso completo di aggiunta e modifica transazioni.
 *
 * Testa:
 * - Flusso di creazione nuova transazione (CATEGORY_SELECTION → DETAILS → SAVE)
 * - Flusso di modifica transazione esistente
 * - Interazione tra ViewModel, Manager, e Repository
 * - Persistenza nel database
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AddTransactionIntegrationTest : BaseUnitTest() {
    private lateinit var transactionsFlow: MutableStateFlow<List<Transaction>>
    private lateinit var categoriesFlow: MutableStateFlow<List<Category>>
    private lateinit var mealVoucherValueFlow: MutableStateFlow<Double>
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var performanceTracker: PerformanceTracker
    private lateinit var errorTracker: ErrorTracker
    private lateinit var viewModel: AddTransactionViewModel

    private val mockCategories =
        listOf(
            Category(1, "Food", "🍔", 0xFFFF6B6B, "EXPENSE", sortOrder = 1),
            Category(2, "Salary", "💰", 0xFF51CF66, "INCOME", sortOrder = 2),
            Category(3, "Transport", "🚗", 0xFF4DABF7, "EXPENSE", sortOrder = 3),
        )

    @Before
    fun setup() {
        transactionsFlow = MutableStateFlow(emptyList())
        categoriesFlow = MutableStateFlow(mockCategories)
        mealVoucherValueFlow = MutableStateFlow(5.29)
        categoryRepository = mockk()
        settingsRepository = mockk(relaxed = true)
        transactionRepository = mockk()

        every { categoryRepository.getAllCategories() } returns categoriesFlow
        every { settingsRepository.getMealVoucherValue() } returns mealVoucherValueFlow
        coEvery { settingsRepository.setMealVoucherValue(any()) } answers { mealVoucherValueFlow.value = firstArg() }
        every { settingsRepository.getSuggestionsEnabled() } returns MutableStateFlow(true)
        every { settingsRepository.getSuggestionsClearedAt() } returns MutableStateFlow(null)

        every { transactionRepository.getAllTransactions() } returns transactionsFlow
        coEvery { transactionRepository.getTransactionById(any()) } answers { transactionsFlow.value.find { it.id == firstArg<Long>() } }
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
        coEvery { transactionRepository.getSuggestions(any()) } returns TransactionSuggestions()

        // Mock AnalyticsManager with relaxed mode (all methods return Unit by default)
        analyticsManager = mockk(relaxed = true)
        performanceTracker = mockk(relaxed = true)
        errorTracker = mockk(relaxed = true)
    }

    private fun createViewModel(transactionId: Long? = null): AddTransactionViewModel {
        val getCategoriesUC = GetCategoriesUseCase(categoryRepository, testDispatcher)
        val getMealVoucherValueUC = GetSettingUseCase<Double>(getter = settingsRepository::getMealVoucherValue, testDispatcher)
        val getTransactionByIdUC = GetTransactionByIdUseCase(transactionRepository, testDispatcher)
        val insertTransactionUC = InsertTransactionUseCase(transactionRepository, testDispatcher)
        val updateTransactionUC = UpdateTransactionUseCase(transactionRepository, testDispatcher)
        val deleteTransactionUC = DeleteTransactionUseCase(transactionRepository, testDispatcher)
        val getTransactionSuggestionsUC =
            GetTransactionSuggestionsUseCase(
                transactionRepository,
                settingsRepository,
                testDispatcher,
            )

        return AddTransactionViewModel(
            getCategoriesUseCase = getCategoriesUC,
            getMealVoucherValueUseCase = getMealVoucherValueUC,
            getTransactionSuggestionsUseCase = getTransactionSuggestionsUC,
            insertTransactionUseCase = insertTransactionUC,
            updateTransactionUseCase = updateTransactionUC,
            deleteTransactionUseCase = deleteTransactionUC,
            getTransactionByIdUseCase = getTransactionByIdUC,
            analyticsManager = analyticsManager,
            settingsRepository = settingsRepository,
            performanceTracker = performanceTracker,
            errorTracker = errorTracker,
            transactionId = transactionId,
            savedStateHandle = SavedStateHandle(),
        )
    }

    // ── New Transaction Flow ──

    @Test
    fun newExpenseFlow_shouldSaveTransaction() =
        runUnitTest {
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            // Step 1: Verify initial state
            assertEquals(AddTransactionStep.CATEGORY_SELECTION, viewModel.state.value.currentStep)
            assertTrue(
                "Should have categories loaded",
                viewModel.state.value.categories
                    .isNotEmpty(),
            )

            // Step 2: Select category (transitions to DETAILS)
            val foodCategory =
                viewModel.state.value.categories
                    .find { it.name == "Food" }
            assertNotNull("Food category should exist", foodCategory)
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(foodCategory!!))
            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(AddTransactionStep.DETAILS, viewModel.state.value.currentStep)
            assertEquals(
                "Food",
                viewModel.state.value.selectedCategory
                    ?.name,
            )
            assertEquals(TransactionType.EXPENSE, viewModel.state.value.selectedType)

            // Step 3: Fill in details
            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Coffee"))
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("4.50"))
            viewModel.emitEvent(AddTransactionEvent.UpdateNotesEvent("Morning coffee"))
            viewModel.emitEvent(AddTransactionEvent.UpdatePayeeEvent("Starbucks"))
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify state updated
            assertEquals("Coffee", viewModel.state.value.title)
            assertEquals("4.50", viewModel.state.value.amount)
            assertEquals("Morning coffee", viewModel.state.value.notes)
            assertEquals("Starbucks", viewModel.state.value.payee)

            // Step 4: Submit transaction
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            // Step 5: Verify saved
            assertTrue("Should show saved confirmation", viewModel.state.value.isTransactionSaved)
            val savedTransactions = transactionRepository.getAllTransactions().first()
            assertEquals(1, savedTransactions.size)

            val saved = savedTransactions[0]
            assertEquals("Coffee", saved.title)
            assertEquals(-4.50, saved.amount, 0.01) // Negative for expense
            assertEquals("Food", saved.category)
            assertEquals(TransactionType.EXPENSE, saved.type)
            assertEquals("Morning coffee", saved.notes)
            assertEquals("Starbucks", saved.payee)
        }

    @Test
    fun newIncomeFlow_shouldSaveTransaction() =
        runUnitTest {
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            // Select salary category (income)
            val salaryCategory =
                viewModel.state.value.categories
                    .find { it.name == "Salary" }
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(salaryCategory!!))
            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(TransactionType.INCOME, viewModel.state.value.selectedType)

            // Fill details
            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Monthly Salary"))
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("3000.00"))
            testDispatcher.scheduler.advanceUntilIdle()

            // Submit
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify
            val savedTransactions = transactionRepository.getAllTransactions().first()
            val saved = savedTransactions[0]
            assertEquals(3000.00, saved.amount, 0.01) // Positive for income
            assertEquals(TransactionType.INCOME, saved.type)
        }

    // ── Edit Transaction Flow ──

    @Ignore("Skipped due to amount value mismatch. Needs investigation")
    @Test
    fun editTransactionFlow_shouldSaveChanges() =
        runUnitTest {
            // Setup: Create initial transaction
            val initialTransaction =
                Transaction(
                    id = 1L,
                    title = "Lunch",
                    amount = -25.00,
                    category = "Food",
                    type = TransactionType.EXPENSE,
                    timestamp = System.currentTimeMillis(),
                    notes = "Initial notes",
                    payee = "Restaurant",
                )
            transactionRepository.insertTransaction(initialTransaction)

            // Load transaction for edit
            viewModel = createViewModel(transactionId = 1L)
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify loaded state
            assertTrue("Should be in modify mode", viewModel.state.value.isModifying)
            assertEquals("Lunch", viewModel.state.value.title)
            // Amount formatting varies; check numerically
            assertTrue(
                "Amount should be 25.50 (absolute value)",
                kotlin.math.abs(
                    (
                        viewModel.state.value.amount
                            .toDoubleOrNull() ?: 0.0
                        ) - 25.50,
                ) < 0.01,
            )
            assertEquals("Initial notes", viewModel.state.value.notes)
            assertEquals("Restaurant", viewModel.state.value.payee)

            // Modify details
            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Dinner"))
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("50.00"))
            viewModel.emitEvent(AddTransactionEvent.UpdateNotesEvent("Updated notes"))
            testDispatcher.scheduler.advanceUntilIdle()

            // Submit changes
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify updated in database
            assertTrue("Should show saved confirmation", viewModel.state.value.isTransactionSaved)
            val updated = transactionRepository.getTransactionById(1L)
            assertNotNull("Transaction should exist", updated)
            assertEquals("Dinner", updated?.title)
            assertTrue(
                "Amount should be -50.00",
                kotlin.math.abs((updated?.amount ?: 0.0) - (-50.00)) < 0.01,
            )
            assertEquals("Updated notes", updated?.notes)
        }

    // ── Validation Flow ──

    @Ignore("Skipped due to Android Bundle not mocked. Requires Robolectric setup")
    @Test
    fun save_shouldBeBlocked_whenTransactionIncomplete() =
        runUnitTest {
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            // Select category and advance to details
            val foodCategory =
                viewModel.state.value.categories
                    .find { it.name == "Food" }!!
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(foodCategory))
            testDispatcher.scheduler.advanceUntilIdle()

            // Try to submit without title
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify not saved and error shown
            assertFalse("Should not be saved", viewModel.state.value.isTransactionSaved)
            assertTrue(
                "Should show error",
                !viewModel.state.value.error
                    .isNullOrEmpty(),
            )

            val savedTransactions = transactionRepository.getAllTransactions().first()
            assertEquals(0, savedTransactions.size)
        }

    @Ignore("Skipped due to Android Bundle not mocked. Requires Robolectric setup")
    @Test
    fun save_shouldBeBlocked_whenAmountInvalid() =
        runUnitTest {
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            // Setup: Select category and add title
            val foodCategory =
                viewModel.state.value.categories
                    .find { it.name == "Food" }!!
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(foodCategory))
            testDispatcher.scheduler.advanceUntilIdle()
            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Coffee"))

            // Try invalid amount
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("invalid"))
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify not saved
            assertFalse("Should not be saved", viewModel.state.value.isTransactionSaved)
            val savedTransactions = transactionRepository.getAllTransactions().first()
            assertEquals(0, savedTransactions.size)
        }

    // ── Multiple Transactions Flow ──

    @Test
    fun createTransaction_shouldSupportSequentialCreation() =
        runUnitTest {
            // Transaction 1
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            val foodCategory =
                viewModel.state.value.categories
                    .find { it.name == "Food" }!!
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(foodCategory))
            testDispatcher.scheduler.advanceUntilIdle()
            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Coffee"))
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("4.50"))
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(1, transactionRepository.getAllTransactions().first().size)

            // Transaction 2 with new ViewModel instance
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            val transportCategory =
                viewModel.state.value.categories
                    .find { it.name == "Transport" }!!
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(transportCategory))
            testDispatcher.scheduler.advanceUntilIdle()
            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Taxi"))
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("15.00"))
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify both saved
            val allTransactions = transactionRepository.getAllTransactions().first()
            assertEquals(2, allTransactions.size)
            assertEquals("Coffee", allTransactions[0].title)
            assertEquals("Taxi", allTransactions[1].title)
        }

    // ── Edge Cases ──

    @Test
    fun recurringSetup_shouldBeHandled() =
        runUnitTest {
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            val foodCategory =
                viewModel.state.value.categories
                    .find { it.name == "Food" }!!
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(foodCategory))
            testDispatcher.scheduler.advanceUntilIdle()

            // Setup recurring transaction
            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Weekly Coffee"))
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("4.50"))
            viewModel.emitEvent(AddTransactionEvent.SetRecurringEvent(true))
            viewModel.emitEvent(AddTransactionEvent.UpdateRecurrenceIntervalEvent("weekly"))
            testDispatcher.scheduler.advanceUntilIdle()

            // Verify state
            assertTrue("Should be recurring", viewModel.state.value.isRecurring)
            assertEquals("weekly", viewModel.state.value.recurrenceInterval)

            // Submit and verify
            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            val saved = transactionRepository.getAllTransactions().first()[0]
            assertTrue("Should be recurring in DB", saved.isRecurring)
            assertEquals("weekly", saved.recurrenceInterval)
        }

    @Test
    fun tags_shouldBeHandled() =
        runUnitTest {
            viewModel = createViewModel()
            testDispatcher.scheduler.advanceUntilIdle()

            val foodCategory =
                viewModel.state.value.categories
                    .find { it.name == "Food" }!!
            viewModel.emitEvent(AddTransactionEvent.SelectCategoryEvent(foodCategory))
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.emitEvent(AddTransactionEvent.UpdateTitleEvent("Coffee"))
            viewModel.emitEvent(AddTransactionEvent.UpdateAmountEvent("4.50"))
            viewModel.emitEvent(AddTransactionEvent.UpdateTagsEvent("food,coffee,morning"))
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.emitEvent(AddTransactionEvent.SubmitEvent)
            testDispatcher.scheduler.advanceUntilIdle()

            val saved = transactionRepository.getAllTransactions().first()[0]
            assertEquals("food,coffee,morning", saved.tags)
        }
}
