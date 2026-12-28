package com.antcashmanager.android.ui.screen.transactions.addImport

import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import kotlin.math.abs

/**
 * Logica pura del form di aggiunta/modifica transazione.
 *
 * Nessuna dipendenza DI e nessun accesso ai dati: il ViewModel legge i dati tramite use case
 * e delega qui validazione, costruzione della transazione e mappatura verso [AddTransactionState].
 * Le funzioni sono testabili direttamente.
 */
internal object AddTransactionFormLogic {
    /**
     * Valida lo stato del form.
     *
     * @return messaggio di errore da mostrare, oppure null se lo stato è valido
     */
    fun validate(state: AddTransactionState): String? {
        // Categoria e tipo obbligatori
        if (state.selectedCategory == null || state.selectedType == null) {
            return AddTransactionConstant.ERROR_REQUIRED_CATEGORY_TYPE
        }

        // Titolo obbligatorio
        if (state.title.isBlank()) {
            return AddTransactionConstant.ERROR_REQUIRED_TITLE_AMOUNT
        }

        // Categoria deve essere disponibile nella lista
        if (!state.categories.any { it.id == state.selectedCategory.id }) {
            return "Categoria non più disponibile"
        }

        // Validazione differenziata per MEAL_VOUCHERS
        when (state.selectedPaymentType) {
            PaymentType.MEAL_VOUCHERS -> {
                val voucherCount = state.mealVoucherCount.toIntOrNull()
                if (voucherCount == null || voucherCount <= 0) {
                    return "Numero buoni pasto non valido"
                }
            }

            else -> {
                if (state.amount.isBlank()) {
                    return AddTransactionConstant.ERROR_REQUIRED_TITLE_AMOUNT
                }
                val amount = state.amount.toDoubleOrNull()
                if (amount == null || amount <= 0) {
                    return AddTransactionConstant.ERROR_INVALID_AMOUNT
                }
            }
        }

        return null
    }

    /**
     * Costruisce la [Transaction] da salvare a partire dallo stato del form.
     *
     * L'importo prende il segno del tipo: negativo per le spese, positivo per le entrate.
     *
     * @throws IllegalStateException se categoria o tipo non sono valorizzati
     */
    fun buildTransaction(
        state: AddTransactionState,
        transactionId: Long?,
    ): Transaction {
        val selectedCategory =
            state.selectedCategory
                ?: throw IllegalStateException("selectedCategory must not be null")
        val selectedType =
            state.selectedType
                ?: throw IllegalStateException("selectedType must not be null")

        val finalAmount =
            state.totalAmount.let { amount ->
                if (selectedType == TransactionType.EXPENSE) -amount else amount
            }

        return Transaction(
            id = if (state.isModifying) transactionId ?: 0 else 0,
            title = state.title,
            amount = finalAmount,
            category = selectedCategory.name,
            type = selectedType,
            timestamp = state.timestamp,
            notes = state.notes,
            payee = state.payee,
            location = state.location,
            tags = state.tags,
            isRecurring = state.isRecurring,
            recurrenceInterval = state.recurrenceInterval,
            paymentType = state.selectedPaymentType,
            mealVoucherCount = state.mealVoucherCount.toIntOrNull() ?: 0,
            mealVoucherDifference = state.mealVoucherDifference.toDoubleOrNull() ?: 0.0,
            // Metodo della differenza solo con buoni pasto e differenza > 0; altrimenti null
            mealVoucherDifferencePaymentType =
                state.mealVoucherDifferencePaymentType.takeIf {
                    state.selectedPaymentType == PaymentType.MEAL_VOUCHERS &&
                        (state.mealVoucherDifference.toDoubleOrNull() ?: 0.0) > 0.0
                },
            categoryIcon = selectedCategory.icon,
            categoryColor = selectedCategory.color,
        )
    }

    /**
     * Categorie mostrate nel picker: nascoste escluse, ordinate per [Category.sortOrder].
     */
    fun pickerCategories(categories: List<Category>): List<Category> =
        categories
            .filterNot { it.isHidden }
            .sortedBy { it.sortOrder }

    /**
     * Prepara lo stato del form per la modifica di una transazione esistente.
     *
     * - La categoria della transazione resta selezionabile anche se nel frattempo è stata nascosta.
     * - L'importo è mostrato in valore assoluto (il DB conserva il segno per tipo).
     * - Il valore unitario del buono non è persistito: si ricava dai dati salvati per preservare
     *   il totale storico anche se l'impostazione è cambiata.
     *
     * @param transactionId id della transazione richiesta
     * @param transaction transazione caricata dal DB
     * @param categoryList tutte le categorie, nascoste incluse
     * @param currentState stato corrente del form
     */
    fun buildEditState(
        transactionId: Long,
        transaction: Transaction,
        categoryList: List<Category>,
        currentState: AddTransactionState,
    ): AddTransactionState {
        val selectedCat =
            categoryList.find { it.name == transaction.category }
                ?: Category(
                    id = 0L,
                    name = transaction.category,
                    icon = transaction.categoryIcon.ifEmpty { "📁" },
                    color = transaction.categoryColor,
                    type = transaction.type.name,
                )

        val visibleCategories = categoryList.filterNot { it.isHidden }
        val categoriesForPicker =
            if (selectedCat.isHidden || categoryList.none { it.name == selectedCat.name }) {
                visibleCategories + selectedCat
            } else {
                visibleCategories
            }

        val derivedVoucherValue =
            if (transaction.paymentType == PaymentType.MEAL_VOUCHERS && transaction.mealVoucherCount > 0) {
                val raw =
                    (abs(transaction.amount) - transaction.mealVoucherDifference) / transaction.mealVoucherCount
                (Math.round(raw * 10_000.0) / 10_000.0).takeIf { it.isFinite() && it > 0 }
            } else {
                null
            }

        return currentState.copy(
            isModifying = true,
            transactionId = transactionId,
            selectedCategory = selectedCat,
            selectedType = transaction.type,
            title = transaction.title,
            amount = abs(transaction.amount).toString(),
            notes = transaction.notes,
            payee = transaction.payee,
            location = transaction.location,
            tags = transaction.tags,
            timestamp = transaction.timestamp,
            isRecurring = transaction.isRecurring,
            recurrenceInterval = transaction.recurrenceInterval,
            selectedPaymentType = transaction.paymentType,
            mealVoucherCount = transaction.mealVoucherCount.toString(),
            mealVoucherDifference = transaction.mealVoucherDifference.toString(),
            // Righe storiche senza metodo: contanti
            mealVoucherDifferencePaymentType = transaction.mealVoucherDifferencePaymentType ?: PaymentType.CASH,
            mealVoucherValue = derivedVoucherValue ?: currentState.mealVoucherValue,
            isLoading = false,
            categories = categoriesForPicker,
        )
    }
}
