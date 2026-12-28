package com.antcashmanager.android.ui.screen.transactions.addImport

import com.antcashmanager.android.ui.screen.transactions.addImport.AddTransactionConstant
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Test unitari per [AddTransactionFormLogic]: validazione, costruzione della transazione,
 * categorie del picker e stato di modifica.
 */
class AddTransactionFormLogicTest {
    private val mockCategory =
        Category(
            id = 1,
            name = "Food",
            icon = "🍔",
            color = 0xFFFF6B6B,
            type = "EXPENSE",
        )

    private val validState =
        AddTransactionState(
            selectedCategory = mockCategory,
            selectedType = TransactionType.EXPENSE,
            title = "Lunch",
            amount = "25.50",
            notes = "Test notes",
            payee = "Restaurant",
            location = "Downtown",
            tags = "food,lunch",
            timestamp = System.currentTimeMillis(),
            isRecurring = false,
            recurrenceInterval = "",
            selectedPaymentType = PaymentType.CASH,
            mealVoucherCount = "0",
            isModifying = false,
            categories = listOf(mockCategory),
        )

    // ── Validation Tests ──

    @Test
    fun validateTransactionState_shouldReturnNull_whenValid() {
        val error = AddTransactionFormLogic.validate(validState)
        assertNull("Validation should pass for valid state", error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenCategoryNull() {
        val state = validState.copy(selectedCategory = null)
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_REQUIRED_CATEGORY_TYPE, error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenTypeNull() {
        val state = validState.copy(selectedType = null)
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_REQUIRED_CATEGORY_TYPE, error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenTitleBlank() {
        val state = validState.copy(title = "")
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_REQUIRED_TITLE_AMOUNT, error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenTitleWhitespace() {
        val state = validState.copy(title = "   ")
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_REQUIRED_TITLE_AMOUNT, error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenCategoryNotInList() {
        val state = validState.copy(categories = emptyList())
        val error = AddTransactionFormLogic.validate(state)
        assertEquals("Categoria non più disponibile", error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenMealVouchersCountInvalid() {
        val state =
            validState.copy(
                selectedPaymentType = PaymentType.MEAL_VOUCHERS,
                mealVoucherCount = "0",
            )
        val error = AddTransactionFormLogic.validate(state)
        assertEquals("Numero buoni pasto non valido", error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenMealVouchersCountNonNumeric() {
        val state =
            validState.copy(
                selectedPaymentType = PaymentType.MEAL_VOUCHERS,
                mealVoucherCount = "abc",
            )
        val error = AddTransactionFormLogic.validate(state)
        assertEquals("Numero buoni pasto non valido", error)
    }

    @Test
    fun validateTransactionState_shouldPass_whenMealVouchersCountValid() {
        val state =
            validState.copy(
                selectedPaymentType = PaymentType.MEAL_VOUCHERS,
                mealVoucherCount = "5",
            )
        val error = AddTransactionFormLogic.validate(state)
        assertNull("Validation should pass for valid MEAL_VOUCHERS state", error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenAmountBlank() {
        val state =
            validState.copy(
                selectedPaymentType = PaymentType.CASH,
                amount = "",
            )
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_REQUIRED_TITLE_AMOUNT, error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenAmountInvalid() {
        val state = validState.copy(amount = "abc")
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_INVALID_AMOUNT, error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenAmountZero() {
        val state = validState.copy(amount = "0")
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_INVALID_AMOUNT, error)
    }

    @Test
    fun validateTransactionState_shouldReturnError_whenAmountNegative() {
        val state = validState.copy(amount = "-10.50")
        val error = AddTransactionFormLogic.validate(state)
        assertEquals(AddTransactionConstant.ERROR_INVALID_AMOUNT, error)
    }

    // ── Build Transaction Tests ──

    @Test
    fun buildTransaction_shouldCreateExpense_whenExpense() {
        val transaction = AddTransactionFormLogic.buildTransaction(validState, transactionId = null)

        assertEquals("Lunch", transaction.title)
        assertEquals("Food", transaction.category)
        assertEquals(TransactionType.EXPENSE, transaction.type)
        assertEquals(-25.50, transaction.amount, 0.01) // Negativo per le spese
        assertEquals(validState.timestamp, transaction.timestamp)
        assertEquals("Test notes", transaction.notes)
        assertEquals("Restaurant", transaction.payee)
        assertEquals("Downtown", transaction.location)
        assertEquals("food,lunch", transaction.tags)
        assertEquals(false, transaction.isRecurring)
        assertEquals(PaymentType.CASH, transaction.paymentType)
    }

    @Test
    fun buildTransaction_shouldCreateIncome_whenIncome() {
        val incomeState =
            validState.copy(
                selectedType = TransactionType.INCOME,
                selectedCategory = mockCategory.copy(type = "INCOME"),
                amount = "1500.00",
            )
        val transaction = AddTransactionFormLogic.buildTransaction(incomeState, transactionId = null)

        assertEquals("Lunch", transaction.title)
        assertEquals(TransactionType.INCOME, transaction.type)
        assertEquals(1500.00, transaction.amount, 0.01) // Positivo per le entrate
    }

    @Test
    fun buildTransaction_shouldHandleMealVouchers_whenPaymentMealVouchers() {
        val mealVoucherState =
            validState.copy(
                selectedPaymentType = PaymentType.MEAL_VOUCHERS,
                mealVoucherCount = "5",
                amount = "50.00",
            )
        val transaction = AddTransactionFormLogic.buildTransaction(mealVoucherState, transactionId = null)

        assertEquals(PaymentType.MEAL_VOUCHERS, transaction.paymentType)
        assertEquals(5, transaction.mealVoucherCount)
        assertEquals(-50.00, transaction.amount, 0.01)
    }

    @Test
    fun buildTransaction_shouldUseTransactionId_whenModifying() {
        val modifyingState = validState.copy(isModifying = true)
        val transaction = AddTransactionFormLogic.buildTransaction(modifyingState, transactionId = 123L)

        assertEquals(123L, transaction.id)
    }

    @Test
    fun buildTransaction_shouldUseZeroId_whenCreatingNew() {
        val transaction = AddTransactionFormLogic.buildTransaction(validState, transactionId = null)

        assertEquals(0L, transaction.id)
    }

    @Test
    fun buildTransaction_shouldThrow_whenCategoryNull() {
        val state = validState.copy(selectedCategory = null)

        try {
            AddTransactionFormLogic.buildTransaction(state, transactionId = null)
            assertTrue("Expected IllegalStateException", false)
        } catch (e: IllegalStateException) {
            assertEquals("selectedCategory must not be null", e.message)
        }
    }

    @Test
    fun buildTransaction_shouldThrow_whenTypeNull() {
        val state = validState.copy(selectedType = null)

        try {
            AddTransactionFormLogic.buildTransaction(state, transactionId = null)
            assertTrue("Expected IllegalStateException", false)
        } catch (e: IllegalStateException) {
            assertEquals("selectedType must not be null", e.message)
        }
    }

    // ── Picker Categories Tests ──

    @Test
    fun pickerCategories_shouldExcludeHiddenAndSortBySortOrder() {
        val categories =
            listOf(
                Category(id = 1, name = "B", icon = "🅱", color = 0L, type = "EXPENSE", sortOrder = 2),
                Category(id = 2, name = "Hidden", icon = "❌", color = 0L, type = "EXPENSE", sortOrder = 1, isHidden = true),
                Category(id = 3, name = "A", icon = "🅰", color = 0L, type = "EXPENSE", sortOrder = 1),
            )

        val picker = AddTransactionFormLogic.pickerCategories(categories)

        assertEquals(listOf("A", "B"), picker.map { it.name })
    }

    // ── Edit State Tests ──

    @Test
    fun buildEditState_shouldKeepHiddenSelectedCategory_whenInPicker() {
        val hidden = Category(id = 9, name = "Old", icon = "📦", color = 0L, type = "EXPENSE", isHidden = true)
        val transaction =
            Transaction(
                id = 5L,
                title = "Pen",
                amount = -3.0,
                category = "Old",
                type = TransactionType.EXPENSE,
                timestamp = 0L,
            )

        val state =
            AddTransactionFormLogic.buildEditState(
                transactionId = 5L,
                transaction = transaction,
                categoryList = listOf(hidden, mockCategory),
                currentState = AddTransactionState(),
            )

        assertTrue(state.isModifying)
        assertEquals(5L, state.transactionId)
        assertEquals("3.0", state.amount)
        assertEquals("Old", state.selectedCategory?.name)
        assertTrue(state.categories.any { it.name == "Old" })
    }
}
