package com.antcashmanager.android.ui.screen.transactions.addImport

import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
import kotlinx.coroutines.flow.first
import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayConstant
import com.antcashmanager.android.ui.screen.transactions.addImport.event.AddTransactionEvent
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.transaction.DeleteTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionByIdUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

// ══════════════════════════════════════════════════════════════════════════════
// VIEWMODEL
// ══════════════════════════════════════════════════════════════════════════════

class AddTransactionViewModel(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getMealVoucherValueUseCase: GetSettingUseCase<Double>,
    private val getTransactionSuggestionsUseCase: GetTransactionSuggestionsUseCase,
    private val insertTransactionUseCase: InsertTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getTransactionByIdUseCase: GetTransactionByIdUseCase,
    private val analyticsManager: AnalyticsManager,
    private val settingsRepository: SettingsRepository,
    private val performanceTracker: PerformanceTracker,
    private val errorTracker: ErrorTracker,
    private val transactionId: Long? = null,
    private val savedStateHandle: SavedStateHandle, // NEW: Preserva form state su rotation
) : AndroidBaseViewModel<AddTransactionEvent, AddTransactionState>(
    initialState = AddTransactionState(
        isLoading = transactionId != null,
        isModifying = transactionId != null,
        currentStep = if (transactionId != null) AddTransactionStep.DETAILS else AddTransactionStep.CATEGORY_SELECTION,
        transactionId = transactionId,
    ),
) {
    // Track first form field interaction for analytics
    private var firstFormFieldTracked = false

    // Valore unitario del buono da impostazioni (usato per nuovi voucher, non override quello derivato)
    private var settingsMealVoucherValue = DisplayConstant.DEFAULT_MEAL_VOUCHER_VALUE

    init {
        analyticsManager.logEvent(
            "transaction_form_opened",
            Bundle().apply { putString("mode", if (transactionId != null) "update" else "create") },
        )
        loadCategories()
        loadTransactionSuggestions()
        loadMealVoucherValue()
        loadAvailableMealVouchers()
        if (transactionId != null) {
            loadTransactionForEdit(transactionId)
        } else {
            loadDefaultPaymentType()
        }
    }

    private fun loadMealVoucherValue() {
        viewModelScope.launch {
            runCatching {
                getMealVoucherValueUseCase().first().getOrDefault(DisplayConstant.DEFAULT_MEAL_VOUCHER_VALUE)
            }.onSuccess { mealVoucherValue ->
                    settingsMealVoucherValue = mealVoucherValue
                    // Non aggiornare lo state se stiamo editando una tx MEAL_VOUCHERS
                    // (il valore derivato da prepareEditState ha la priorità)
                    if (!_state.value.isModifying || _state.value.selectedPaymentType != PaymentType.MEAL_VOUCHERS) {
                        _state.update { it.copy(mealVoucherValue = mealVoucherValue) }
                    }
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                    logError("Error loading meal voucher value: ${error.message}", error)
                }
        }
    }

    private fun loadAvailableMealVouchers() {
        viewModelScope.launch {
            try {
                // TODO: compute from sum(INCOME MEAL_VOUCHERS) - sum(EXPENSE MEAL_VOUCHERS)
                _state.update { it.copy(availableMealVouchers = 999) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                logError("Error loading available meal vouchers: ${e.message}", e)
                _state.update { it.copy(availableMealVouchers = 999) }
            }
        }
    }

    private fun loadDefaultPaymentType() {
        viewModelScope.launch {
            try {
                settingsRepository.getDefaultPaymentType().collect { defaultPaymentTypeStr ->
                    if (_state.value.isModifying) {
                        return@collect
                    }
                    val paymentType =
                        try {
                            PaymentType.valueOf(defaultPaymentTypeStr ?: "ELECTRONIC")
                        } catch (e: IllegalArgumentException) {
                            PaymentType.ELECTRONIC
                        }
                    _state.update { it.copy(selectedPaymentType = paymentType) }
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                logError("Error loading default payment type: ${error.message}", error)
                // Fallback a ELECTRONIC (già il default in AddTransactionState)
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            runCatching {
                AddTransactionFormLogic.pickerCategories(getCategoriesUseCase().first().getOrThrow())
            }.onSuccess { categories ->
                    _state.update { it.copy(categories = categories) }
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                    logError("Error loading categories: ${error.message}", error)
                    _state.update { it.copy(error = AddTransactionConstant.ERROR_LOAD_CATEGORIES) }
                }
        }
    }

    private fun loadTransactionSuggestions() {
        logDebug("Loading transaction suggestions")
        viewModelScope.launch {
            getTransactionSuggestionsUseCase().collect { result ->
                result
                    .onSuccess { suggestions ->
                        logDebug(
                            "Suggestions loaded - titles: ${suggestions.titles.size}, " +
                                "payees: ${suggestions.payees.size}, " +
                                "notes: ${suggestions.notes.size}, " +
                                "locations: ${suggestions.locations.size}, " +
                                "tags: ${suggestions.tags.size}",
                        )
                        _state.update {
                            it.copy(
                                titleSuggestions = suggestions.titles,
                                payeeSuggestions = suggestions.payees,
                                notesSuggestions = suggestions.notes,
                                locationSuggestions = suggestions.locations,
                                tagsSuggestions = suggestions.tags,
                            )
                        }
                    }.onFailure { error ->
                        // FASE 5: Log error (will surface to ErrorState in future)
                        logError("Failed to load suggestions: ${error.message}")
                    }
            }
        }
    }

    /** Legge transazione e categorie tramite use case, poi costruisce lo stato di modifica. */
    private suspend fun loadEditState(transactionId: Long): Result<AddTransactionState> =
        runCatching {
            val transaction =
                getTransactionByIdUseCase(transactionId).getOrThrow()
                    ?: throw IllegalArgumentException("Transaction with id $transactionId not found")
            val categoryList = getCategoriesUseCase().first().getOrThrow()
            AddTransactionFormLogic.buildEditState(transactionId, transaction, categoryList, _state.value)
        }

    /** Inserisce o aggiorna la transazione tramite use case. */
    private suspend fun saveTransaction(
        transaction: Transaction,
        isModifying: Boolean,
    ): Result<Unit> =
        runCatching {
            if (isModifying) {
                updateTransactionUseCase(transaction).getOrThrow()
            } else {
                insertTransactionUseCase(transaction).getOrThrow()
            }
        }

    private fun loadTransactionForEdit(id: Long) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }
                logDebug("Loading transaction with id: $id")

                loadEditState(id)
                    .onSuccess { newState ->
                        _state.update {
                            newState.copy(
                                currentStep = AddTransactionStep.DETAILS,
                            )
                        }
                        logDebug("Transaction loaded: ${newState.title}, category: ${newState.selectedCategory?.name}")
                    }.onFailure { error ->
                        if (error is CancellationException) throw error
                        logError("Error loading transaction: ${error.message}")
                        val errorMessage =
                            when (error) {
                                is IllegalArgumentException ->
                                    error.message
                                        ?: AddTransactionConstant.ERROR_LOAD_TRANSACTION

                                else -> AddTransactionConstant.ERROR_LOAD_TRANSACTION
                            }
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = errorMessage,
                            )
                        }
                    }
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                logError("Error loading transaction: ${ex.message}")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = AddTransactionConstant.ERROR_LOAD_TRANSACTION,
                    )
                }
            }
        }
    }

    /**
     * Gestisce gli eventi della UI.
     */
    override fun handleEvent(event: AddTransactionEvent) {
        logDebug("Event: $event")
        when (event) {
            is AddTransactionEvent.SelectCategoryEvent -> selectCategory(event.category)
            is AddTransactionEvent.SelectTypeEvent -> selectType(event.type)
            is AddTransactionEvent.SelectPaymentTypeEvent -> selectPaymentType(event.paymentType)
            is AddTransactionEvent.UpdateTitleEvent -> {
                // Track first form field interaction
                if (!firstFormFieldTracked && event.title.isNotEmpty()) {
                    analyticsManager.logEvent(
                        "form_field_first_interaction",
                        Bundle().apply {
                            putString("field", "title")
                        },
                    )
                    firstFormFieldTracked = true
                }
                _state.update { it.copy(title = event.title) }
            }

            is AddTransactionEvent.UpdateAmountEvent -> {
                // Permetti input libero durante la digitazione, validazione al salvataggio
                _state.update { it.copy(amount = event.amount) }
            }

            is AddTransactionEvent.UpdateNotesEvent -> _state.update { it.copy(notes = event.notes) }
            is AddTransactionEvent.UpdatePayeeEvent -> _state.update { it.copy(payee = event.payee) }
            is AddTransactionEvent.UpdateLocationEvent -> _state.update { it.copy(location = event.location) }
            is AddTransactionEvent.UpdateTagsEvent -> _state.update { it.copy(tags = event.tags) }
            is AddTransactionEvent.UpdateMealVoucherCountEvent -> {
                _state.update { currentState ->
                    val newCount = event.count
                    // Auto-calculate amount when count changes (if in MEAL_VOUCHERS mode)
                    val newAmount =
                        if (currentState.isMealVouchersPayment) {
                            val count = newCount.toIntOrNull() ?: 0
                            val subtotal = count * currentState.mealVoucherValue
                            val difference = currentState.mealVoucherDifference.toDoubleOrNull() ?: 0.0
                            val total = subtotal + difference
                            String.format(Locale.US, "%.2f", total)
                        } else {
                            currentState.amount
                        }
                    currentState.copy(mealVoucherCount = newCount, amount = newAmount)
                }
            }

            is AddTransactionEvent.UpdateMealVoucherDifferenceEvent -> {
                _state.update { currentState ->
                    val newDifference = event.difference
                    // Auto-calculate amount when difference changes (if in MEAL_VOUCHERS mode)
                    val newAmount =
                        if (currentState.isMealVouchersPayment) {
                            val count = currentState.mealVoucherCount.toIntOrNull() ?: 0
                            val subtotal = count * currentState.mealVoucherValue
                            val difference = newDifference.toDoubleOrNull() ?: 0.0
                            val total = subtotal + difference
                            String.format(Locale.US, "%.2f", total)
                        } else {
                            currentState.amount
                        }
                    currentState.copy(mealVoucherDifference = newDifference, amount = newAmount)
                }
            }

            is AddTransactionEvent.UpdateMealVoucherDifferencePaymentTypeEvent ->
                _state.update { it.copy(mealVoucherDifferencePaymentType = event.paymentType) }

            is AddTransactionEvent.UpdateTimestampEvent -> _state.update { it.copy(timestamp = event.timestamp) }
            is AddTransactionEvent.SetRecurringEvent -> {
                analyticsManager.logEvent("transaction_recurring_toggled")
                _state.update { it.copy(isRecurring = event.isRecurring) }
            }
            is AddTransactionEvent.UpdateRecurrenceIntervalEvent -> {
                // Track recurring interval selection
                analyticsManager.logEvent(
                    "recurring_interval_selected",
                    Bundle().apply {
                        putString("interval", event.interval)
                    },
                )
                _state.update {
                    it.copy(
                        recurrenceInterval = event.interval,
                    )
                }
            }

            is AddTransactionEvent.NextStepEvent -> nextStep()
            is AddTransactionEvent.PreviousStepEvent -> previousStep()
            is AddTransactionEvent.EditCategoryEvent -> _state.update { it.copy(showCategoryDialog = true) }
            is AddTransactionEvent.EditTypeEvent -> _state.update { it.copy(showTypeDialog = true) }
            is AddTransactionEvent.EditDateEvent -> _state.update { it.copy(showDatePicker = true) }
            is AddTransactionEvent.EditPaymentTypeEvent -> _state.update { it.copy(showPaymentTypeDialog = true) }
            is AddTransactionEvent.ShowCategoryDialogEvent -> _state.update { it.copy(showCategoryDialog = true) }
            is AddTransactionEvent.ShowTypeDialogEvent -> _state.update { it.copy(showTypeDialog = true) }
            is AddTransactionEvent.ShowPaymentTypeDialogEvent ->
                _state.update {
                    it.copy(
                        showPaymentTypeDialog = true,
                    )
                }

            is AddTransactionEvent.DismissCategoryDialogEvent ->
                _state.update {
                    it.copy(
                        showCategoryDialog = false,
                    )
                }

            is AddTransactionEvent.DismissTypeDialogEvent -> _state.update { it.copy(showTypeDialog = false) }
            is AddTransactionEvent.DismissPaymentTypeDialogEvent ->
                _state.update {
                    it.copy(
                        showPaymentTypeDialog = false,
                    )
                }

            is AddTransactionEvent.DismissDatePickerEvent -> _state.update { it.copy(showDatePicker = false) }
            is AddTransactionEvent.SubmitEvent -> submitTransaction()
            is AddTransactionEvent.CancelEvent -> _state.update { AddTransactionState() }
            is AddTransactionEvent.FormCancelledEvent -> analyticsManager.logEvent("transaction_form_cancelled")
            is AddTransactionEvent.TitleSuggestionAcceptedEvent -> analyticsManager.logEvent(
                "transaction_duplicate_suggestion_accepted",
                Bundle().apply {
                    putString("suggestion_type", "title")
                    putInt("suggestion_length", event.suggestionLength)
                },
            )
            is AddTransactionEvent.ShowDeleteConfirmDialogEvent ->
                _state.update {
                    it.copy(
                        showDeleteConfirmDialog = true,
                    )
                }

            is AddTransactionEvent.DismissDeleteConfirmDialogEvent ->
                _state.update {
                    it.copy(
                        showDeleteConfirmDialog = false,
                    )
                }

            is AddTransactionEvent.ConfirmDeleteEvent -> {
                analyticsManager.logEvent("transaction_deleted")
                deleteTransaction()
            }

            is AddTransactionEvent.ShowDiscardConfirmDialogEvent ->
                _state.update { it.copy(showDiscardConfirmDialog = true) }

            is AddTransactionEvent.DismissDiscardConfirmDialogEvent ->
                _state.update { it.copy(showDiscardConfirmDialog = false) }
        }
    }

    // ── Event Handlers ──

    private fun selectCategory(category: Category) {
        logDebug("Category selected: ${category.name}, type: ${category.type}")

        val transactionType =
            if (category.type.uppercase() == "INCOME") {
                TransactionType.INCOME
            } else {
                TransactionType.EXPENSE
            }

        val currentStep = _state.value.currentStep
        val isModifying = _state.value.isModifying

        // Auto-select payment type per categoria "Buoni pasto"
        val selectedPaymentType =
            if (category.name == "Buoni pasto") {
                logDebug("Auto-selecting MEAL_VOUCHERS payment type for Buoni pasto category")
                PaymentType.MEAL_VOUCHERS
            } else {
                _state.value.selectedPaymentType // Mantieni il precedente per altre categorie
            }

        _state.update {
            it.copy(
                selectedCategory = category,
                selectedType = transactionType,
                selectedPaymentType = selectedPaymentType,
                showCategoryDialog = false,
            )
        }

        // In creazione, al passo CATEGORY_SELECTION → avanza direttamente a DETAILS
        if (!isModifying && currentStep == AddTransactionStep.CATEGORY_SELECTION) {
            logDebug("Auto-advancing to DETAILS after category selection")
            _state.update { it.copy(currentStep = AddTransactionStep.DETAILS) }
        }
    }

    private fun selectType(type: TransactionType) {
        logDebug("Type selected: $type")
        _state.update {
            it.copy(selectedType = type, showTypeDialog = false)
        }
    }

    private fun selectPaymentType(paymentType: PaymentType) {
        logDebug("Payment type selected: $paymentType")
        // Track payment type selection
        analyticsManager.logEvent(
            "payment_type_selected",
            Bundle().apply {
                putString("payment_type", paymentType.name)
            },
        )
        _state.update { currentState ->
            // Reset campi quando si entra o si esce dal flusso MEAL_VOUCHERS.
            val isSwitchingMealVoucherMode =
                (currentState.selectedPaymentType == PaymentType.MEAL_VOUCHERS && paymentType != PaymentType.MEAL_VOUCHERS) ||
                    (currentState.selectedPaymentType != PaymentType.MEAL_VOUCHERS && paymentType == PaymentType.MEAL_VOUCHERS)

            val newMealVoucherValue =
                if (currentState.selectedPaymentType != PaymentType.MEAL_VOUCHERS && paymentType == PaymentType.MEAL_VOUCHERS) {
                    // Entrando in MEAL_VOUCHERS: usa il valore corrente delle impostazioni
                    // (non il derivato della tx precedente, se era anch'essa MEAL_VOUCHERS)
                    settingsMealVoucherValue
                } else {
                    // Diversamente, mantieni il valore attuale
                    currentState.mealVoucherValue
                }

            currentState.copy(
                selectedPaymentType = paymentType,
                showPaymentTypeDialog = false,
                mealVoucherCount = if (isSwitchingMealVoucherMode) "0" else currentState.mealVoucherCount,
                mealVoucherDifference = if (isSwitchingMealVoucherMode) "0" else currentState.mealVoucherDifference,
                mealVoucherDifferencePaymentType =
                    if (isSwitchingMealVoucherMode) PaymentType.CASH else currentState.mealVoucherDifferencePaymentType,
                amount = if (isSwitchingMealVoucherMode) "" else currentState.amount,
                mealVoucherValue = newMealVoucherValue,
            )
        }
    }

    private fun nextStep() {
        val nextStep =
            when (_state.value.currentStep) {
                AddTransactionStep.CATEGORY_SELECTION -> AddTransactionStep.DETAILS
                AddTransactionStep.DETAILS -> return // Salvataggio diretto dal form
            }
        logDebug("Moving to next step: $nextStep")
        _state.update { it.copy(currentStep = nextStep) }
    }

    private fun previousStep() {
        val prev =
            when (_state.value.currentStep) {
                AddTransactionStep.CATEGORY_SELECTION -> return
                AddTransactionStep.DETAILS ->
                    if (_state.value.isModifying) {
                        return
                    } else {
                        AddTransactionStep.CATEGORY_SELECTION
                    }
            }
        logDebug("Moving to previous step: $prev")
        _state.update { it.copy(currentStep = prev) }
    }

    private fun submitTransaction() {
        val currentState = _state.value
        val submitStartTime = System.currentTimeMillis()

        // Valida lo stato
        val validationError = AddTransactionFormLogic.validate(currentState)
        if (validationError != null) {
            _state.update { it.copy(error = validationError) }
            val errorType =
                when (validationError) {
                    AddTransactionConstant.ERROR_REQUIRED_CATEGORY_TYPE -> "missing_category_or_type"
                    AddTransactionConstant.ERROR_REQUIRED_TITLE_AMOUNT -> "missing_title_or_amount"
                    AddTransactionConstant.ERROR_INVALID_AMOUNT -> "invalid_amount"
                    "Categoria non più disponibile" -> "category_not_found"
                    "Numero buoni pasto non valido" -> "invalid_meal_voucher_count"
                    else -> "unknown"
                }
            analyticsManager.logEvent(
                "transaction_form_validation_failed",
                Bundle().apply {
                    putString("error_type", errorType)
                },
            )
            // Track validation error with ErrorTracker
            val fieldName =
                when (errorType) {
                    "missing_category_or_type" -> "category"
                    "missing_title_or_amount" -> "title"
                    "invalid_amount" -> "amount"
                    "category_not_found" -> "category"
                    "invalid_meal_voucher_count" -> "meal_voucher_count"
                    else -> "unknown"
                }
            errorTracker.trackTransactionValidationError(fieldName, errorType)
            return
        }

        launchCancelling {
            try {
                _state.update { it.copy(isLoading = true) }

                // Costruisce il Transaction
                val transaction = AddTransactionFormLogic.buildTransaction(currentState, transactionId)

                // Salva il Transaction
                saveTransaction(transaction, currentState.isModifying)
                    .onSuccess {
                        logDebug("Transaction ${if (currentState.isModifying) "updated" else "inserted"} successfully")
                        val duration = System.currentTimeMillis() - submitStartTime
                        performanceTracker.trackTransactionFormSubmitLatency(duration, hasReceipt = false)
                        trackSubmitSuccess()
                        _state.update { it.copy(isTransactionSaved = true, isLoading = false) }
                    }.onFailure { error ->
                        if (error is CancellationException) throw error
                        logError("Error saving transaction", error)
                        _state.update {
                            it.copy(
                                error = AddTransactionConstant.ERROR_SAVE,
                                isLoading = false,
                            )
                        }
                    }
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                logError("Error submitting transaction: ${ex.message}")
                _state.update {
                    it.copy(
                        error = AddTransactionConstant.ERROR_SAVE,
                        isLoading = false,
                    )
                }
            }
        }
    }

    /** Traccia il salvataggio riuscito con la modalità e il tipo correnti dello stato. */
    private fun trackSubmitSuccess() {
        val current = _state.value
        analyticsManager.logEvent(
            "transaction_submit_success",
            Bundle().apply {
                putString("mode", if (current.isModifying) "update" else "create")
                putString("transaction_type", current.selectedType?.name ?: "unknown")
            },
        )
    }

    private fun deleteTransaction() {
        launchCancelling {
            try {
                _state.update { it.copy(isLoading = true) }
                logDebug("Deleting transaction with id: $transactionId")

                val transaction = getTransactionByIdUseCase(transactionId!!).getOrThrow()
                if (transaction != null) {
                    val result = deleteTransactionUseCase(transaction)
                    result
                        .onSuccess {
                            logDebug("Transaction deleted successfully")
                            trackSubmitSuccess()
                            _state.update {
                                it.copy(
                                    isTransactionSaved = true,
                                    isLoading = false,
                                    showDeleteConfirmDialog = false,
                                )
                            }
                        }.onFailure { error ->
                            if (error is CancellationException) throw error
                            logError("Error deleting transaction", error)
                            _state.update {
                                it.copy(
                                    error = AddTransactionConstant.ERROR_DELETE,
                                    isLoading = false,
                                    showDeleteConfirmDialog = false,
                                )
                            }
                        }
                } else {
                    _state.update {
                        it.copy(
                            error = AddTransactionConstant.ERROR_TRANSACTION_NOT_FOUND,
                            isLoading = false,
                            showDeleteConfirmDialog = false,
                        )
                    }
                }
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                logError("Error deleting transaction: ${ex.message}")
                _state.update {
                    it.copy(
                        error = AddTransactionConstant.ERROR_DELETE,
                        isLoading = false,
                        showDeleteConfirmDialog = false,
                    )
                }
            }
        }
    }
}
