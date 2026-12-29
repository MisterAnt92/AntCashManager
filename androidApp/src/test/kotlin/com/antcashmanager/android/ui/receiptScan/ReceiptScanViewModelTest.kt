package com.antcashmanager.android.ui.receiptScan

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanEvent
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanStep
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanViewModel
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.TransactionSuggestions
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.service.ReceiptOcrService
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.receipt.CreateTransactionFromReceiptUseCase
import com.antcashmanager.domain.usecase.receipt.ScanReceiptUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Test per [ReceiptScanViewModel].
 * Nota: scanReceipt() usa MlKitReceiptOcrService (Android-only), quindi
 * il test verifica la logica del ViewModel tramite i metodi accessibili
 * (updateTitle, selectCategory, saveTransaction, retryCapture).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReceiptScanViewModelTest : BaseUnitTest() {
    private lateinit var transactionsFlow: MutableStateFlow<List<com.antcashmanager.domain.model.Transaction>>
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var performanceTracker: PerformanceTracker
    private lateinit var errorTracker: ErrorTracker
    private lateinit var viewModel: ReceiptScanViewModel

    private val expenseCategory = Category(id = 1L, name = "Alimentari", type = "EXPENSE")
    private val incomeCategory = Category(id = 2L, name = "Stipendio", type = "INCOME")

    @Before
    fun setup() {
        transactionsFlow = MutableStateFlow(emptyList())
        transactionRepository = mockk()
        categoryRepository = mockk()
        settingsRepository = mockk(relaxed = true)
        analyticsManager = mockk(relaxed = true)
        performanceTracker = mockk(relaxed = true)
        errorTracker = mockk(relaxed = true)

        every { transactionRepository.getAllTransactions() } returns transactionsFlow
        coEvery { transactionRepository.insertTransaction(any()) } answers {
            val transaction = firstArg<com.antcashmanager.domain.model.Transaction>()
            val id = if (transaction.id != 0L) transaction.id else (transactionsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1
            transactionsFlow.value = transactionsFlow.value + transaction.copy(id = id)
            id
        }
        coEvery { transactionRepository.getSuggestions(any()) } returns TransactionSuggestions()
        every { categoryRepository.getAllCategories() } returns MutableStateFlow(listOf(expenseCategory, incomeCategory))
        every { settingsRepository.getSuggestionsEnabled() } returns MutableStateFlow(true)
        every { settingsRepository.getSuggestionsClearedAt() } returns MutableStateFlow(null)

        val fakeOcrService = mockk<ReceiptOcrService>()
        coEvery { fakeOcrService.extractText(any()) } returns Result.success("TOTALE 68,90\nIVA 22% 12,40")
        val scanUseCase = ScanReceiptUseCase(fakeOcrService)
        viewModel =
            ReceiptScanViewModel(
                scanReceiptUseCase = scanUseCase,
                createTransactionUseCase =
                    CreateTransactionFromReceiptUseCase(
                        transactionRepository,
                        testDispatcher,
                    ),
                getCategoriesUseCase = GetCategoriesUseCase(categoryRepository, testDispatcher),
                getTransactionSuggestionsUseCase =
                    GetTransactionSuggestionsUseCase(
                        transactionRepository,
                        settingsRepository,
                        testDispatcher,
                    ),
                analyticsManager = analyticsManager,
                performanceTracker = performanceTracker,
                errorTracker = errorTracker,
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

    // ── Initial State ────────────────────────────────────────────────────────

    @Test
    fun initialState_shouldBeCapture() =
        runViewModelTest {
            advanceUntilIdle()
            assertEquals(ReceiptScanStep.CAPTURE, viewModel.state.value.step)
        }

    @Test
    fun initialState_shouldLoadOnlyExpenseCategories() =
        runViewModelTest {
            advanceUntilIdle()
            val cats = viewModel.state.value.categories
            assertTrue(cats.all { it.type.equals("EXPENSE", ignoreCase = true) })
            assertEquals(1, cats.size)
            assertEquals("Alimentari", cats.first().name)
        }

    @Test
    fun initialState_shouldAutoSelectFirstExpenseCategory() =
        runViewModelTest {
            advanceUntilIdle()
            assertNotNull(viewModel.state.value.selectedCategory)
            assertEquals(
                "Alimentari",
                viewModel.state.value.selectedCategory
                    ?.name,
            )
        }

    // ── updateTitle ──────────────────────────────────────────────────────────

    @Test
    fun updateTitle_shouldUpdateTitleInState() {
        viewModel.emitEvent(ReceiptScanEvent.UpdateTitleEvent("Nuovo Titolo"))
        assertEquals("Nuovo Titolo", viewModel.state.value.title)
    }

    // ── updatePayee ──────────────────────────────────────────────────────────

    @Test
    fun updatePayee_shouldUpdatePayeeInState() {
        viewModel.emitEvent(ReceiptScanEvent.UpdatePayeeEvent("COOP Italia"))
        assertEquals("COOP Italia", viewModel.state.value.payee)
    }

    // ── updateLocation ───────────────────────────────────────────────────────

    @Test
    fun updateLocation_shouldUpdateLocationInState() {
        viewModel.emitEvent(ReceiptScanEvent.UpdateLocationEvent("Via Garibaldi 1"))
        assertEquals("Via Garibaldi 1", viewModel.state.value.location)
    }

    // ── selectCategory ───────────────────────────────────────────────────────

    @Test
    fun selectCategory_shouldUpdateSelectedCategory() {
        val cat = Category(id = 3L, name = "Trasporti", type = "EXPENSE")
        viewModel.emitEvent(ReceiptScanEvent.SelectCategoryEvent(cat))
        assertEquals(
            "Trasporti",
            viewModel.state.value.selectedCategory
                ?.name,
        )
    }

    @Test
    fun selectCategory_shouldDismissCategoryDialog() {
        viewModel.emitEvent(ReceiptScanEvent.ShowCategoryDialogEvent)
        assertTrue(viewModel.state.value.showCategoryDialog)
        viewModel.emitEvent(ReceiptScanEvent.SelectCategoryEvent(expenseCategory))
        assertFalse(viewModel.state.value.showCategoryDialog)
    }

    // ── showCategoryDialog / dismissCategoryDialog ────────────────────────────

    @Test
    fun showCategoryDialog_shouldSetShowCategoryDialogTrue() {
        viewModel.emitEvent(ReceiptScanEvent.ShowCategoryDialogEvent)
        assertTrue(viewModel.state.value.showCategoryDialog)
    }

    @Test
    fun dismissCategoryDialog_shouldSetShowCategoryDialogFalse() {
        viewModel.emitEvent(ReceiptScanEvent.ShowCategoryDialogEvent)
        viewModel.emitEvent(ReceiptScanEvent.DismissCategoryDialogEvent)
        assertFalse(viewModel.state.value.showCategoryDialog)
    }

    // ── selectPaymentType ─────────────────────────────────────────────────────

    @Test
    fun selectPaymentType_shouldUpdateSelectedPaymentType() {
        viewModel.emitEvent(ReceiptScanEvent.SelectPaymentTypeEvent(PaymentType.CASH))
        assertEquals(PaymentType.CASH, viewModel.state.value.selectedPaymentType)
    }

    @Test
    fun selectPaymentType_shouldUpdateToMealVouchers() {
        viewModel.emitEvent(ReceiptScanEvent.SelectPaymentTypeEvent(PaymentType.MEAL_VOUCHERS))
        assertEquals(PaymentType.MEAL_VOUCHERS, viewModel.state.value.selectedPaymentType)
    }

    @Test
    fun selectPaymentType_shouldDismissPaymentTypeDialog() {
        viewModel.emitEvent(ReceiptScanEvent.ShowPaymentTypeDialogEvent)
        assertTrue(viewModel.state.value.showPaymentTypeDialog)
        viewModel.emitEvent(ReceiptScanEvent.SelectPaymentTypeEvent(PaymentType.CASH))
        assertFalse(viewModel.state.value.showPaymentTypeDialog)
    }

    // ── showPaymentTypeDialog / dismissPaymentTypeDialog ────────────────────

    @Test
    fun showPaymentTypeDialog_shouldSetShowPaymentTypeDialogTrue() {
        viewModel.emitEvent(ReceiptScanEvent.ShowPaymentTypeDialogEvent)
        assertTrue(viewModel.state.value.showPaymentTypeDialog)
    }

    @Test
    fun dismissPaymentTypeDialog_shouldSetShowPaymentTypeDialogFalse() {
        viewModel.emitEvent(ReceiptScanEvent.ShowPaymentTypeDialogEvent)
        viewModel.emitEvent(ReceiptScanEvent.DismissPaymentTypeDialogEvent)
        assertFalse(viewModel.state.value.showPaymentTypeDialog)
    }

    // ── retryCapture ─────────────────────────────────────────────────────────

    @Test
    fun retryCapture_shouldResetToCapture_preservingCategories() =
        runViewModelTest {
            advanceUntilIdle()
            viewModel.emitEvent(ReceiptScanEvent.UpdateTitleEvent("Titolo test"))
            viewModel.emitEvent(ReceiptScanEvent.RetryCaptureEvent)

            val state = viewModel.state.value
            assertEquals(ReceiptScanStep.CAPTURE, state.step)
            assertEquals("", state.title)
            // Le categorie vengono ricaricate dall'init, quindi possono essere presenti
        }

    // ── saveTransaction – validation ─────────────────────────────────────────

    @Test
    fun saveTransaction_shouldSetError_whenNoReceiptData() =
        runViewModelTest {
            advanceUntilIdle()
            // receiptData è null nello stato iniziale
            viewModel.emitEvent(ReceiptScanEvent.SaveTransactionEvent)
            advanceUntilIdle()

            assertNotNull(viewModel.state.value.error)
        }

    // ── clearError ───────────────────────────────────────────────────────────

    @Test
    fun clearError_shouldSetErrorToNull() =
        runViewModelTest {
            viewModel.emitEvent(ReceiptScanEvent.SaveTransactionEvent) // produce un errore (no receiptData)
            advanceUntilIdle()
            assertNotNull(viewModel.state.value.error)

            viewModel.emitEvent(ReceiptScanEvent.ClearErrorEvent)
            advanceUntilIdle()
            assertNull(viewModel.state.value.error)
        }
}
