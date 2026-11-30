package com.antcashmanager.android.ui.screen.transactions

// ══════════════════════════════════════════════════════════════════════════════
// STATE
// ══════════════════════════════════════════════════════════════════════════════

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.tracker.EngagementTracker
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.android.ui.screen.transactions.event.TransactionsEvent
import com.antcashmanager.android.util.withCorrectAmounts
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionSuggestions
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.settings.GetTransactionsDateFilterStateUseCase
import com.antcashmanager.domain.usecase.settings.SetTransactionsDateFilterStateUseCase
import com.antcashmanager.domain.usecase.transaction.DeleteTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.InsertTransactionUseCase
import com.antcashmanager.domain.usecase.transaction.TransactionFilterParams
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.os.Bundle
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsConstants.Params
import com.antcashmanager.android.analytics.AnalyticsManager

// ══════════════════════════════════════════════════════════════════════════════
// VIEWMODEL
// ══════════════════════════════════════════════════════════════════════════════

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class TransactionsViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val insertTransactionUseCase: InsertTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val filterTransactionsUseCase: FilterTransactionsUseCase,
    private val getTransactionSuggestionsUseCase: GetTransactionSuggestionsUseCase,
    private val getTransactionsDateFilterStateUseCase: GetTransactionsDateFilterStateUseCase,
    private val setTransactionsDateFilterStateUseCase: SetTransactionsDateFilterStateUseCase,
    private val settingsRepository: SettingsRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val engagementTracker: EngagementTracker,
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<TransactionsEvent, TransactionsState>(TransactionsState(), dispatcher) {
    constructor(
        transactionRepository: TransactionRepository,
        categoryRepository: CategoryRepository,
        settingsRepository: SettingsRepository,
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        engagementTracker: EngagementTracker,
        analyticsManager: AnalyticsManager,
    ) : this(
        getTransactionsUseCase =
            GetTransactionsUseCase(
                transactionRepository = transactionRepository,
                dispatcher = dispatcher,
            ),
        insertTransactionUseCase =
            InsertTransactionUseCase(
                transactionRepository = transactionRepository,
                dispatcher = dispatcher,
            ),
        updateTransactionUseCase =
            UpdateTransactionUseCase(
                transactionRepository = transactionRepository,
                dispatcher = dispatcher,
            ),
        deleteTransactionUseCase =
            DeleteTransactionUseCase(
                transactionRepository = transactionRepository,
                dispatcher = dispatcher,
            ),
        getCategoriesUseCase =
            GetCategoriesUseCase(
                categoryRepository = categoryRepository,
                dispatcher = dispatcher,
            ),
        filterTransactionsUseCase =
            FilterTransactionsUseCase(
                dispatcher = dispatcher,
            ),
        getTransactionSuggestionsUseCase =
            GetTransactionSuggestionsUseCase(
                repository = transactionRepository,
                settingsRepository = settingsRepository,
                dispatcher = dispatcher,
            ),
        getTransactionsDateFilterStateUseCase =
            GetTransactionsDateFilterStateUseCase(
                settingsRepository = settingsRepository,
                dispatcher = dispatcher,
            ),
        setTransactionsDateFilterStateUseCase =
            SetTransactionsDateFilterStateUseCase(
                settingsRepository = settingsRepository,
                dispatcher = dispatcher,
            ),
        settingsRepository = settingsRepository,
        dispatcher = dispatcher,
        engagementTracker = engagementTracker,
        analyticsManager = analyticsManager,
    )

    // ── Internal filter state ──
    private val _filterState = MutableStateFlow(FilterState())

    // ── Loading gate: flips true on the first real Room emission ──
    private val _transactionsLoaded = MutableStateFlow(false)

    // Pre-warmed Eagerly so the saved filter is ready before the first transactionsFlow emission,
    // eliminating the default-filter → saved-filter double compute cycle on cold start.
    private val savedDateFilterFlow: StateFlow<SavedDateFilter?> =
        getTransactionsDateFilterStateUseCase()
            .map { it.getOrNull() }
            .filterNotNull()
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // ── Transactions & Categories flows ──
    private val transactionsFlow =
        getTransactionsUseCase()
            .map { it.getOrElse { emptyList() }.withCorrectAmounts() }
            .onEach { _transactionsLoaded.value = true }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(30_000), emptyList())

    private val categoriesFlow =
        getCategoriesUseCase()
            .map { it.getOrElse { emptyList() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val searchQueryFlow =
        _filterState
            .map { it.searchQuery }
            .distinctUntilChanged()

    // ── Filtered Transactions Flow (updates immediately on search and filter changes) ──
    // Per i preset relativi (non-custom), "from" e "to" vengono ricalcolati dinamicamente
    // ogni volta che il combine viene rieseguito (es. quando Room emette dopo un insert).
    // Questo garantisce che le transazioni appena inserite siano immediatamente visibili
    // senza bisogno di aggiornare manualmente il filtro.
    private val filteredTransactionsFlow =
        combine(
            transactionsFlow,
            searchQueryFlow,
            _filterState.map { it.selectedCategory }.distinctUntilChanged(),
            _filterState.map { it.selectedTransactionType }.distinctUntilChanged(),
            _filterState.map { it.selectedPaymentType }.distinctUntilChanged(),
            _filterState.map { it.dateRangeFrom }.distinctUntilChanged(),
            _filterState.map { it.dateRangeTo }.distinctUntilChanged(),
            _filterState.map { it.selectedPresetIndex }.distinctUntilChanged(),
        ) { args: Array<Any?> ->
            @Suppress("UNCHECKED_CAST")
            val transactions = (args[0] as? List<Transaction>) ?: emptyList()
            val query = (args[1] as? String) ?: ""
            val category = args[2] as? String
            val type = args[3] as? TransactionType
            val payment = args[4] as? PaymentType
            val storedFrom = (args[5] as? Long) ?: (System.currentTimeMillis() - TransactionsConstant.ONE_WEEK_MS)
            val storedTo = (args[6] as? Long) ?: System.currentTimeMillis()
            val presetIndex = (args[7] as? Int) ?: TransactionsConstant.DEFAULT_PRESET_INDEX

            // Per i preset relativi, ricalcola i bound dinamicamente al momento dell'esecuzione.
            // Il combine si riesegue ogni volta che transactionsFlow emette (Room insert/update),
            // garantendo che il range sia sempre corretto per i preset relativi.
            val from =
                if (presetIndex != SavedDateFilter.CUSTOM_PRESET_INDEX) {
                    TransactionsState.getDateFromForPreset(presetIndex)
                } else {
                    storedFrom
                }
            val to =
                if (presetIndex != SavedDateFilter.CUSTOM_PRESET_INDEX) {
                    // End of current day (23:59:59.999)
                    val calendar = java.util.Calendar.getInstance()
                    calendar.timeInMillis = System.currentTimeMillis()
                    calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
                    calendar.set(java.util.Calendar.MINUTE, 59)
                    calendar.set(java.util.Calendar.SECOND, 59)
                    calendar.set(java.util.Calendar.MILLISECOND, 999)
                    calendar.timeInMillis
                } else {
                    storedTo
                }

            val filterParams =
                TransactionFilterParams(
                    searchQuery = query,
                    categoryName = category,
                    transactionType = type,
                    paymentType = payment,
                    dateFrom = from,
                    dateTo = to,
                )
            filterTransactionsUseCase(
                FilterTransactionsUseCase.Params(transactions, filterParams),
            ).getOrElse { emptyList() }
        }

    // ── Search Suggestions Flow (updates immediately on typing) ──
    private val searchSuggestionsFlow =
        _filterState
            .map { it.searchQuery }
            .distinctUntilChanged()
            .debounce(300L)
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    flowOf(emptyList<String>())
                } else {
                    combine(
                        transactionsFlow,
                        getTransactionSuggestionsUseCase().map { it.getOrDefault(TransactionSuggestions()) },
                    ) { transactions, suggestions ->
                        val matchingFromHistory =
                            transactions
                                .asSequence()
                                .map { it.title }
                                .filter {
                                    it.contains(query, ignoreCase = true) &&
                                        !it.equals(
                                            query,
                                            ignoreCase = true,
                                        )
                                }.distinct()
                                .take(3)
                                .toList()

                        val matchingFromSuggestions =
                            suggestions.titles
                                .filter {
                                    it.contains(query, ignoreCase = true) &&
                                        !it.equals(query, ignoreCase = true) &&
                                        it !in matchingFromHistory
                                }.take(3)

                        (matchingFromHistory + matchingFromSuggestions).distinct()
                    }
                }
            }

    // ── DataStore preference flows — pre-warmed so the main combine does not
    // block on disk I/O before emitting its first value. ──
    private val transactionDisplayTypeFlow =
        settingsRepository.getTransactionDisplayType()
            .stateIn(viewModelScope, SharingStarted.Eagerly, TransactionDisplayType.TREND)

    private val dateFilterExpandedFlow =
        settingsRepository.getDateFilterExpanded()
            .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    // ── Combined UI State (2-layer combine to avoid type inference issues) ──
    // Layer 1: Combine data flows (transactions, categories, filtered)
    private val dataLayer =
        combine(
            transactionsFlow,
            categoriesFlow,
            filteredTransactionsFlow,
        ) { transactions, categories, filtered ->
            Triple(transactions, categories, filtered)
        }

    // Layer 2: Combine Layer1 + filter + suggestions + displayType + dateFilterExpanded + loadedFlag
    override val state: StateFlow<TransactionsState> =
        combine(
            dataLayer,
            searchSuggestionsFlow,
            _filterState,
            transactionDisplayTypeFlow,
            dateFilterExpandedFlow,
            _transactionsLoaded,
        ) { args: Array<Any?> ->
            @Suppress("UNCHECKED_CAST")
            val triple = args[0] as Triple<List<Transaction>, List<Category>, List<Transaction>>
            val transactions = triple.first
            val categories = triple.second
            val filtered = triple.third
            @Suppress("UNCHECKED_CAST")
            val suggestions = (args[1] as? List<String>) ?: emptyList()
            val filterState = (args[2] as? FilterState) ?: FilterState()
            val displayType = (args[3] as? TransactionDisplayType) ?: TransactionDisplayType.TREND
            val dateFilterExpanded = (args[4] as? Boolean) ?: true
            val transactionsLoaded = (args[5] as? Boolean) ?: false

            val categoryCache = categories.associateBy { it.name }

            // Enrich transactions with category icon and color from cache
            val enrichedFiltered =
                filtered.map { transaction ->
                    val category = categoryCache[transaction.category]
                    if (category != null &&
                        (transaction.categoryIcon.isEmpty() || transaction.categoryColor == 0xFF90A4AE)
                    ) {
                        // Update transaction with category data
                        transaction.copy(
                            categoryIcon = category.icon,
                            categoryColor = category.color,
                        )
                    } else {
                        transaction
                    }
                }

            TransactionsState(
                transactions = transactions,
                filteredTransactions = enrichedFiltered,
                categories = categories,
                isLoading = !transactionsLoaded,
                selectedPresetIndex = filterState.selectedPresetIndex,
                dateRangeFrom = filterState.dateRangeFrom,
                dateRangeTo = filterState.dateRangeTo,
                searchQuery = filterState.searchQuery,
                selectedCategory = filterState.selectedCategory,
                selectedTransactionType = filterState.selectedTransactionType,
                selectedPaymentType = filterState.selectedPaymentType,
                pendingSearchQuery = filterState.pendingSearchQuery,
                pendingCategory = filterState.pendingCategory,
                pendingTransactionType = filterState.pendingTransactionType,
                pendingPaymentType = filterState.pendingPaymentType,
                isSearchExpanded = filterState.isSearchExpanded,
                isFiltersExpanded = filterState.isFiltersExpanded,
                searchSuggestions = suggestions,
                transactionDisplayType = displayType,
                dateFilterExpanded = dateFilterExpanded,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(30_000),
            initialValue = TransactionsState(isLoading = true),
        )

    init {
        observeSavedDateFilter()
    }

    // ── Event Handling ──
    override fun handleEvent(event: TransactionsEvent) {
        logDebug("Event: $event")
        when (event) {
            // Date range events
            is TransactionsEvent.SelectPresetEvent -> selectPreset(event.index)
            is TransactionsEvent.SetDateRangeEvent -> setDateRange(event.from, event.to)

            // Search & Filter events
            is TransactionsEvent.UpdateSearchQueryEvent -> updateSearchQuery(event.query)
            is TransactionsEvent.UpdateCategoryFilterEvent -> updateCategoryFilter(event.category)
            is TransactionsEvent.UpdateTransactionTypeFilterEvent -> updateTransactionTypeFilter(event.type)
            is TransactionsEvent.UpdatePaymentTypeFilterEvent -> updatePaymentTypeFilter(event.paymentType)
            is TransactionsEvent.ToggleSearchExpandedEvent -> toggleSearchExpanded()
            is TransactionsEvent.ToggleFiltersExpandedEvent -> toggleFiltersExpanded()
            is TransactionsEvent.ApplyFiltersEvent -> applyFilters()
            is TransactionsEvent.CancelFilterChangesEvent -> cancelFilterChanges()
            is TransactionsEvent.ClearAllFiltersEvent -> clearAllFilters()
            is TransactionsEvent.SetDateFilterExpandedEvent -> setDateFilterExpanded(event.expanded)

            // Transaction CRUD events
            is TransactionsEvent.AddTransactionClickedEvent -> { // Navigation handled by Screen
            }

            is TransactionsEvent.AddTransactionEvent ->
                addTransaction(
                    title = event.title,
                    amount = event.amount,
                    category = event.category,
                    type = event.type,
                    timestamp = event.timestamp,
                    notes = event.notes,
                    payee = event.payee,
                    location = event.location,
                    tags = event.tags,
                    isRecurring = event.isRecurring,
                    recurrenceInterval = event.recurrenceInterval,
                )

            is TransactionsEvent.DeleteTransactionEvent -> deleteTransaction(event.transaction)
            is TransactionsEvent.UpdateTransactionEvent -> updateTransaction(event.transaction)

            // New UI state events (for split-pane & navigation)
            is TransactionsEvent.ShowTransactionDetailsEvent -> { /* Handled by Screen for foldable sync */
            }

            is TransactionsEvent.DismissTransactionDetailsEvent -> { /* Handled by Screen */
            }

            is TransactionsEvent.HelpOpenedEvent -> { /* Navigation handled by Screen */
            }

            is TransactionsEvent.ReceiptScanOpenedEvent -> analyticsManager.logEvent(Events.RECEIPT_SCAN_OPENED)

            is TransactionsEvent.AddTransactionOpenedEvent -> analyticsManager.logEvent(Events.TRANSACTION_ADD_OPENED)

            is TransactionsEvent.LogItemClickedEvent -> logTransactionItemClicked(event.transaction, event.index)
        }
    }

    // ── Private Methods - Date Range ──
    private fun observeSavedDateFilter() {
        viewModelScope.launch {
            savedDateFilterFlow
                .filterNotNull()
                .collect { savedFilter: SavedDateFilter ->
                    // Per i preset relativi (non-custom) ricalcola sempre i bound in modo
                    // dinamico: "to" deve essere "adesso" per includere le transazioni appena
                    // inserite, "from" deve retrocedere dal momento corrente.
                    // Per il range personalizzato si rispettano le date fisse salvate.
                    val (from, to) =
                        if (savedFilter.isCustom) {
                            savedFilter.from to savedFilter.to
                        } else {
                            TransactionsState.getDateFromForPreset(savedFilter.presetIndex) to
                                System.currentTimeMillis()
                        }
                    _filterState.update {
                        it.copy(
                            selectedPresetIndex = savedFilter.presetIndex,
                            dateRangeFrom = from,
                            dateRangeTo = to,
                        )
                    }
                }
        }
    }

    private fun selectPreset(index: Int) {
        val dateRangeTo = System.currentTimeMillis()
        val dateRangeFrom = TransactionsState.getDateFromForPreset(index)
        _filterState.update {
            it.copy(
                selectedPresetIndex = index,
                dateRangeFrom = dateRangeFrom,
                dateRangeTo = dateRangeTo,
            )
        }
        persistDateFilter(
            SavedDateFilter(
                presetIndex = index,
                from = dateRangeFrom,
                to = dateRangeTo,
            ),
        )
    }

    private fun setDateRange(
        from: Long,
        to: Long,
    ) {
        val normalizedFrom = minOf(from, to)
        val normalizedTo = maxOf(from, to)
        _filterState.update {
            it.copy(
                selectedPresetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX,
                dateRangeFrom = normalizedFrom,
                dateRangeTo = normalizedTo,
            )
        }
        persistDateFilter(
            SavedDateFilter(
                presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX,
                from = normalizedFrom,
                to = normalizedTo,
            ),
        )
    }

    private fun persistDateFilter(filter: SavedDateFilter) {
        viewModelScope.launch {
            val result = setTransactionsDateFilterStateUseCase(filter)
            result.onFailure { error ->
                if (error is kotlinx.coroutines.CancellationException) throw error
                logError(
                    message = "Failed to persist transactions date filter: ${error.message}",
                    throwable = error,
                )
            }
        }
    }

    // ── Private Methods - Search & Filters ──
    private fun updateSearchQuery(query: String) {
        _filterState.update {
            it.copy(
                pendingSearchQuery = query,
                // Search is applied immediately from the search bar
                searchQuery = query,
            )
        }

        // Track search effectiveness when query is entered
        if (query.isNotEmpty()) {
            val resultsCount = state.value.filteredTransactions.size
            engagementTracker.trackTransactionSearchEffectiveness(
                queryLength = query.length,
                resultsCount = resultsCount,
                resultClicked = false,
            )
        }
    }

    private fun updateCategoryFilter(category: String?) {
        _filterState.update { it.copy(pendingCategory = category) }
    }

    private fun updateTransactionTypeFilter(type: TransactionType?) {
        _filterState.update { it.copy(pendingTransactionType = type) }
    }

    private fun updatePaymentTypeFilter(paymentType: PaymentType?) {
        _filterState.update { it.copy(pendingPaymentType = paymentType) }
    }

    private fun toggleSearchExpanded() {
        _filterState.update { it.copy(isSearchExpanded = !it.isSearchExpanded) }
    }

    private fun toggleFiltersExpanded() {
        if (!_filterState.value.isFiltersExpanded) {
            analyticsManager.logEvent(Events.TRANSACTIONS_FILTER_OPENED)
        }
        _filterState.update { it.copy(isFiltersExpanded = !it.isFiltersExpanded) }
    }

    private fun logTransactionItemClicked(transaction: com.antcashmanager.domain.model.Transaction, index: Int) {
        analyticsManager.logEvent(
            Events.TRANSACTIONS_LIST_ITEM_CLICKED,
            Bundle().apply {
                putInt(Params.INDEX, index)
                putString(Params.TRANSACTION_TYPE, transaction.type.name)
                putString(Params.DATE, java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(transaction.timestamp)))
            },
        )
    }

    private fun applyFilters() {
        val pending = _filterState.value
        val filterParams = Bundle().apply {
            putString(Params.HAS_SEARCH_QUERY, if (pending.pendingSearchQuery.isNotBlank()) "yes" else "no")
            putString(Params.HAS_CATEGORY_FILTER, if (pending.pendingCategory != null) "yes" else "no")
            putString(Params.TRANSACTION_TYPE, pending.pendingTransactionType?.name ?: "all")
            putString(Params.PAYMENT_TYPE, pending.pendingPaymentType?.name ?: "all")
        }
        analyticsManager.logEvent(Events.TRANSACTIONS_FILTER_APPLIED, filterParams)
        val filterTypes = mutableListOf<String>()
        if (pending.pendingSearchQuery.isNotBlank()) filterTypes.add("search")
        if (pending.pendingCategory != null) filterTypes.add("category")
        if (pending.pendingTransactionType != null) filterTypes.add("type")
        if (pending.pendingPaymentType != null) filterTypes.add("payment_type")
        if (filterTypes.isNotEmpty()) {
            analyticsManager.logEvent(
                Events.FILTER_COMBINATION_APPLIED,
                Bundle().apply {
                    putInt(Params.FILTER_COUNT, filterTypes.size)
                    putString(Params.TYPES, filterTypes.joinToString("|"))
                },
            )
        }
        _filterState.update {
            it.copy(
                searchQuery = it.pendingSearchQuery,
                selectedCategory = it.pendingCategory,
                selectedTransactionType = it.pendingTransactionType,
                selectedPaymentType = it.pendingPaymentType,
            )
        }
    }

    private fun cancelFilterChanges() {
        _filterState.update {
            it.copy(
                pendingSearchQuery = it.searchQuery,
                pendingCategory = it.selectedCategory,
                pendingTransactionType = it.selectedTransactionType,
                pendingPaymentType = it.selectedPaymentType,
            )
        }
    }

    private fun clearAllFilters() {
        analyticsManager.logEvent(Events.TRANSACTIONS_FILTER_CLEARED)
        _filterState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = null,
                selectedTransactionType = null,
                selectedPaymentType = null,
                pendingSearchQuery = "",
                pendingCategory = null,
                pendingTransactionType = null,
                pendingPaymentType = null,
            )
        }
    }

    private fun setDateFilterExpanded(expanded: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDateFilterExpanded(expanded)
        }
    }

    // ── Private Methods - Transaction CRUD ──
    private fun addTransaction(
        title: String,
        amount: Double,
        category: String,
        type: TransactionType,
        timestamp: Long,
        notes: String = "",
        payee: String = "",
        location: String = "",
        tags: String = "",
        isRecurring: Boolean = false,
        recurrenceInterval: String = "",
    ) {
        logDebug("Adding transaction: $title")
        viewModelScope.launch {
            val result =
                insertTransactionUseCase(
                    Transaction(
                        title = title,
                        amount = amount,
                        category = category,
                        type = type,
                        timestamp = timestamp,
                        notes = notes,
                        payee = payee,
                        location = location,
                        tags = tags,
                        isRecurring = isRecurring,
                        recurrenceInterval = recurrenceInterval,
                    ),
                )
            result.onFailure { error ->
                if (error is kotlinx.coroutines.CancellationException) throw error
                logError(
                    message = "Failed to insert transaction: ${error.message}",
                    throwable = error,
                )
            }
        }
    }

    private fun updateTransaction(transaction: Transaction) {
        logDebug("Updating transaction: ${transaction.title}")
        viewModelScope.launch {
            val result = updateTransactionUseCase(transaction)
            result.onFailure { error ->
                if (error is kotlinx.coroutines.CancellationException) throw error
                logError(
                    message = "Failed to update transaction: ${error.message}",
                    throwable = error,
                )
            }
        }
    }

    private fun deleteTransaction(transaction: Transaction) {
        logDebug("Deleting transaction: ${transaction.title}")
        viewModelScope.launch {
            val result = deleteTransactionUseCase(transaction)
            result.onFailure { error ->
                if (error is kotlinx.coroutines.CancellationException) throw error
                logError(
                    message = "Failed to delete transaction: ${error.message}",
                    throwable = error,
                )
            }
        }
    }
}

/**
 * Internal filter state to track user filter selections.
 */
private data class FilterState(
    // Date range
    val selectedPresetIndex: Int = 1,
    val dateRangeFrom: Long = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000),
    val dateRangeTo: Long = System.currentTimeMillis(),
    // Search & Filters - Active (confirmed)
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedTransactionType: TransactionType? = null,
    val selectedPaymentType: PaymentType? = null,
    // Pending (temporary) filters - awaiting confirmation
    val pendingSearchQuery: String = "",
    val pendingCategory: String? = null,
    val pendingTransactionType: TransactionType? = null,
    val pendingPaymentType: PaymentType? = null,
    // UI state
    val isSearchExpanded: Boolean = false,
    val isFiltersExpanded: Boolean = false,
)
