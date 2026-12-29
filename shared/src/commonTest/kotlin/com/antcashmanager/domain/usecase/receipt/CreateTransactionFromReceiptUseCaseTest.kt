package com.antcashmanager.domain.usecase.receipt

import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.ReceiptData
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.TransactionRepository
import io.mockk.CapturingSlot
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreateTransactionFromReceiptUseCaseTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var insertedTransaction: CapturingSlot<Transaction>
    private lateinit var useCase: CreateTransactionFromReceiptUseCase

    private val sampleReceipt =
        ReceiptData(
            totalAmount = 68.90,
            vatRate = 22.0,
            vatAmount = 12.40,
            payee = "Esselunga S.p.A.",
            location = "Via Roma 1, Milano",
            paymentType = PaymentType.ELECTRONIC,
            rawText = "...",
        )

    private val sampleParams =
        CreateTransactionFromReceiptParams(
            receiptData = sampleReceipt,
            title = "Esselunga",
            categoryName = "Alimentari",
            categoryIcon = "🛒",
            categoryColor = 0xFF4CAF50,
            timestamp = 1000L,
        )

    @BeforeTest
    fun setup() {
        insertedTransaction = slot()
        transactionRepository = mockk()
        coEvery { transactionRepository.insertTransaction(capture(insertedTransaction)) } returns 1L
        useCase =
            CreateTransactionFromReceiptUseCase(
                transactionRepository,
                UnconfinedTestDispatcher(testDispatcher.scheduler),
            )
    }

    // ── Happy Path ───────────────────────────────────────────────────────────

    @Test
    fun invoke_shouldInsertTransactionAndReturnId_whenValidParams() =
        runTest(testDispatcher) {
            val result = useCase(sampleParams)

            assertTrue(result.isSuccess)
            assertEquals(1L, result.getOrThrow())
        }

    @Test
    fun invoke_shouldCreateExpenseTransaction_always() =
        runTest(testDispatcher) {
            useCase(sampleParams)

            assertEquals(TransactionType.EXPENSE, insertedTransaction.captured.type)
        }

    @Test
    fun invoke_shouldSetAmountFromReceipt() =
        runTest(testDispatcher) {
            useCase(sampleParams)

            assertEquals(68.90, insertedTransaction.captured.amount, 0.001)
        }

    @Test
    fun invoke_shouldSetCategoryName() =
        runTest(testDispatcher) {
            useCase(sampleParams)

            assertEquals("Alimentari", insertedTransaction.captured.category)
        }

    // ── Tipo pagamento ───────────────────────────────────────────────────────

    @Test
    fun invoke_shouldUseReceiptPaymentType_whenNoOverride() =
        runTest(testDispatcher) {
            val receiptWithCash = sampleReceipt.copy(paymentType = PaymentType.CASH)
            val params = sampleParams.copy(receiptData = receiptWithCash, paymentType = null)

            useCase(params)

            assertEquals(PaymentType.CASH, insertedTransaction.captured.paymentType)
        }

    @Test
    fun invoke_shouldUseUserOverride_whenPaymentTypeExplicitlySet() =
        runTest(testDispatcher) {
            // L'OCR ha rilevato ELECTRONIC, ma l'utente ha scelto MEAL_VOUCHERS
            val params = sampleParams.copy(paymentType = PaymentType.MEAL_VOUCHERS)

            useCase(params)

            assertEquals(PaymentType.MEAL_VOUCHERS, insertedTransaction.captured.paymentType)
        }

    @Test
    fun invoke_shouldAlwaysBeExpense_regardlessOfPaymentType() =
        runTest(testDispatcher) {
            for (pt in PaymentType.entries) {
                useCase(sampleParams.copy(paymentType = pt))
                assertEquals(TransactionType.EXPENSE, insertedTransaction.captured.type)
            }
        }

    // ── IVA nel campo notes ──────────────────────────────────────────────────

    @Test
    fun invoke_shouldEncodeVatInNotes_whenVatPresent() =
        runTest(testDispatcher) {
            useCase(sampleParams)

            val notes = insertedTransaction.captured.notes
            assertTrue(notes.contains("IVA"))
            assertTrue(notes.contains("22%"))
            assertTrue(notes.contains("12"))
        }

    @Test
    fun invoke_shouldLeaveNotesEmpty_whenNoVat() =
        runTest(testDispatcher) {
            val noVatReceipt = sampleReceipt.copy(vatRate = 0.0, vatAmount = 0.0)
            val params = sampleParams.copy(receiptData = noVatReceipt)

            useCase(params)

            assertTrue(insertedTransaction.captured.notes.isBlank())
        }

    // ── Titolo fallback ──────────────────────────────────────────────────────

    @Test
    fun invoke_shouldUseReceiptPayeeAsTitle_whenTitleIsBlank() =
        runTest(testDispatcher) {
            val params = sampleParams.copy(title = "")

            useCase(params)

            assertEquals("Esselunga S.p.A.", insertedTransaction.captured.title)
        }

    @Test
    fun invoke_shouldUseDefaultTitle_whenBothTitleAndPayeeAreBlank() =
        runTest(testDispatcher) {
            val receipt = sampleReceipt.copy(payee = "")
            val params = sampleParams.copy(title = "", receiptData = receipt)

            useCase(params)

            assertEquals("Scontrino", insertedTransaction.captured.title)
        }

    // ── Error Handling ───────────────────────────────────────────────────────

    @Test
    fun invoke_shouldReturnFailure_whenRepositoryThrows() =
        runTest(testDispatcher) {
            coEvery { transactionRepository.insertTransaction(any()) } throws RuntimeException("DB error")

            val result = useCase(sampleParams)

            assertTrue(result.isFailure)
        }

    // ── Cancellation ─────────────────────────────────────────────────────────

    @Test
    fun invoke_shouldBeCancellable_beforeCompletion() =
        runTest(testDispatcher) {
            coEvery { transactionRepository.insertTransaction(any()) } coAnswers {
                delay(10_000L)
                1L
            }
            val cancellableUseCase = CreateTransactionFromReceiptUseCase(transactionRepository, testDispatcher)

            val job: Job = launch { cancellableUseCase(sampleParams) }
            job.cancel()
            advanceUntilIdle()

            assertTrue(job.isCancelled)
        }
}
