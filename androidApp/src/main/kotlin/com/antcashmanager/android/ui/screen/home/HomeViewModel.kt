package com.antcashmanager.android.ui.screen.home

import android.os.Bundle
import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsConstants.Params
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.SegmentationTracker
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.android.ui.mapper.toUi
import com.antcashmanager.android.ui.screen.home.event.HomeEvent
import com.antcashmanager.android.ui.screen.home.model.HomeTopCardType
import com.antcashmanager.android.util.calculateBalance
import com.antcashmanager.android.util.calculateTotalExpense
import com.antcashmanager.android.util.calculateTotalIncome
import com.antcashmanager.android.util.moved
import com.antcashmanager.android.util.withCorrectAmounts
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.TransactionDisplayType
import com.antcashmanager.domain.model.TransactionSuggestions
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.category.GetCategoriesUseCase
import com.antcashmanager.domain.usecase.settings.GetHomeDateFilterStateUseCase
import com.antcashmanager.domain.usecase.settings.SetHomeDateFilterStateUseCase
import com.antcashmanager.domain.usecase.transaction.FilterTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionSuggestionsUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.TransactionFilterParams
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
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import com.antcashmanager.architecture.ErrorState
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayConstant
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.MealVoucherSummary
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType

// ══════════════════════════════════════════════════════════════════════════════
// VIEWMODEL
// ══════════════════════════════════════════════════════════════════════════════

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val filterTransactionsUseCase: FilterTransactionsUseCase,
    private val getTransactionSuggestionsUseCase: GetTransactionSuggestionsUseCase,
    private val getHomeDateFilterStateUseCase: GetHomeDateFilterStateUseCase,
    private val setHomeDateFilterStateUseCase: SetHomeDateFilterStateUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val settingsRepository: SettingsRepository,
    searchDebounceMs: Long = 300L,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val segmentationTracker: SegmentationTracker,
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<HomeEvent, HomeState>(HomeState(), dispatcher) {
    constructor(
        transactionRepository: TransactionRepository,
        settingsRepository: SettingsRepository,
        categoryRepository: CategoryRepository,
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        searchDebounceMs: Long = 300L,
        segmentationTracker: SegmentationTracker,
        analyticsManager: AnalyticsManager,
    ) : this(
        getTransactionsUseCase =
            GetTransactionsUseCase(
                transactionRepository = transactionRepository,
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
        getHomeDateFilterStateUseCase =
            GetHomeDateFilterStateUseCase(
                settingsRepository = settingsRepository,
                dispatcher = dispatcher,
            ),
        setHomeDateFilterStateUseCase =
            SetHomeDateFilterStateUseCase(
                settingsRepository = settingsRepository,
                dispatcher = dispatcher,
            ),
        getCategoriesUseCase =
            GetCategoriesUseCase(
                categoryRepository = categoryRepository,
                dispatcher = dispatcher,
            ),
        settingsRepository = settingsRepository,
        searchDebounceMs = searchDebounceMs,
        dispatcher = dispatcher,
        segmentationTracker = segmentationTracker,
        analyticsManager = analyticsManager,
    )

    // ── Categories cache for enriching transactions ──
    private val categoriesCache: StateFlow<Map<String, Category>> =
        getCategoriesUseCase()
            .map { result -> result.getOrElse { emptyList() }.associateBy { it.name } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyMap(),
            )

    // ── Internal filter state ──
    private val _filterState = MutableStateFlow(FilterState())

    // ── Internal transaction selection state ──
    private val _selectedTransactionState =
        MutableStateFlow<Transaction?>(null)

    // ── Top cards order being edited in the reorder dialog (null = dialog closed) ──
    private val _editingTopCardsOrder = MutableStateFlow<List<HomeTopCardType>?>(null)

    // ── Loading gate: flips true on the first real Room emission ──
    private val _transactionsLoaded = MutableStateFlow(false)

    // Pre-warmed Eagerly so the saved filter is ready before the first transactionsFlow emission,
    // eliminating the default-filter → saved-filter double compute cycle on cold start.
    private val savedDateFilterFlow: StateFlow<SavedDateFilter?> =
        getHomeDateFilterStateUseCase()
            .map { it.getOrNull() }
            .filterNotNull()
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // ── Transactions Flow ──
    private val transactionsFlow =
        getTransactionsUseCase()
            .map { it.getOrElse { emptyList() }.withCorrectAmounts() }
            .onEach { _transactionsLoaded.value = true }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(30_000), emptyList())

    // ── Search query with debounce for performance ──
    private val debouncedSearchQuery =
        _filterState
            .map { it.searchQuery }
            .distinctUntilChanged()
            .debounce(searchDebounceMs)

    // ── Filtered Transactions Flow ──
    // Per i preset relativi (non-custom), "from" e "to" vengono ricalcolati dinamicamente
    // ogni volta che il combine viene rieseguito (es. quando Room emette dopo un insert).
    // Questo garantisce che le transazioni appena inserite siano immediatamente visibili
    // senza bisogno di aggiornare manualmente il filtro.
    private val filteredTransactionsFlow =
        combine(
            transactionsFlow,
            debouncedSearchQuery,
            _filterState.map { it.dateRangeFrom }.distinctUntilChanged(),
            _filterState.map { it.dateRangeTo }.distinctUntilChanged(),
            _filterState.map { it.selectedPresetIndex }.distinctUntilChanged(),
        ) { transactions, query, storedFrom, storedTo, presetIndex ->
            // Per i preset relativi, ricalcola i bound dinamicamente al momento dell'esecuzione.
            val from =
                if (presetIndex != SavedDateFilter.CUSTOM_PRESET_INDEX) {
                    HomeState.getDateFromForPreset(presetIndex)
                } else {
                    storedFrom
                }
            val to =
                if (presetIndex != SavedDateFilter.CUSTOM_PRESET_INDEX) {
                    // End of current day (start of next day at 00:00:00)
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
                    dateFrom = from,
                    dateTo = to,
                )
            filterTransactionsUseCase(
                FilterTransactionsUseCase.Params(transactions, filterParams),
            ).getOrElse { emptyList() }
        }

    // ── Search Suggestions Flow ──
    private val searchSuggestionsFlow =
        _filterState
            .map { it.searchQuery }
            .distinctUntilChanged()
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
                                        !it.equals(query, ignoreCase = true)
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

    // ── State tracking for budget and preference detection ──
    private var previousExpenseTotal = 0.0
    private var previousTopCategory: String? = null

    // ── M2: Enriched transactions — only recomputes when filtered list or categories change ──
    private val enrichedFlow: StateFlow<List<Transaction>> =
        combine(filteredTransactionsFlow, categoriesCache) { filtered, categoryCache ->
            filtered.map { transaction ->
                val category = categoryCache[transaction.category]
                if (category != null &&
                    (transaction.categoryIcon.isEmpty() || transaction.categoryColor == 0xFF90A4AE)
                ) {
                    transaction.copy(
                        categoryIcon = category.icon,
                        categoryColor = category.color,
                    )
                } else {
                    transaction
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── M1: Previous period — only recomputes when transactions or filter date/preset change ──
    private val previousPeriodFlow: StateFlow<Pair<Double, Double>> =
        combine(
            transactionsFlow,
            _filterState.map { it.selectedPresetIndex }.distinctUntilChanged(),
            _filterState.map { it.dateRangeFrom }.distinctUntilChanged(),
            _filterState.map { it.dateRangeTo }.distinctUntilChanged(),
        ) { transactions, presetIndex, storedFrom, storedTo ->
            val from = if (presetIndex != SavedDateFilter.CUSTOM_PRESET_INDEX)
                           HomeState.getDateFromForPreset(presetIndex)
                       else storedFrom
            val to   = storedTo
            val duration = to - from
            val prevFrom = maxOf(0L, from - duration)
            val prevTo   = from - 1L
            val prevIncome = transactions
                .filter { it.timestamp in prevFrom..prevTo && it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val prevExpense = transactions
                .filter { it.timestamp in prevFrom..prevTo && it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
            prevIncome to prevExpense
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0 to 0.0)

    // ── DataStore preference flows — pre-warmed as hot StateFlows so the main
    // combine does not block on disk I/O before emitting its first value. ──
    private val homeTopCardsOrderFlow =
        settingsRepository.getHomeTopCardsOrder()
            .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    private val dateFilterExpandedFlow =
        settingsRepository.getDateFilterExpanded()
            .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val showPaymentTypeBreakdownFlow =
        settingsRepository.getShowPaymentTypeBreakdown()
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val showQuickInsightsCardFlow =
        settingsRepository.getShowQuickInsightsCard()
            .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val reduceMotionFlow =
        settingsRepository.getReduceMotion()
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val transactionDisplayTypeFlow =
        settingsRepository.getTransactionDisplayType()
            .stateIn(viewModelScope, SharingStarted.Eagerly, TransactionDisplayType.TREND)

    private val mealVoucherValueFlow =
        settingsRepository.getMealVoucherValue()
            .stateIn(viewModelScope, SharingStarted.Eagerly, DisplayConstant.DEFAULT_MEAL_VOUCHER_VALUE)

    private val savingsGoalRateFlow =
        settingsRepository.getSavingsGoalRate()
            .stateIn(viewModelScope, SharingStarted.Eagerly, 20f)

    // ── Combined UI State ──
    override val state: StateFlow<HomeState> =
        combine(
            transactionsFlow,
            enrichedFlow,
            searchSuggestionsFlow,
            _filterState,
            _selectedTransactionState,
            homeTopCardsOrderFlow,
            dateFilterExpandedFlow,
            showPaymentTypeBreakdownFlow,
            showQuickInsightsCardFlow,
            reduceMotionFlow,
            transactionDisplayTypeFlow,
            _editingTopCardsOrder,
            mealVoucherValueFlow,
            savingsGoalRateFlow,
            previousPeriodFlow,
            _transactionsLoaded,
        ) { args: Array<Any?> ->
            @Suppress("UNCHECKED_CAST")
            val transactions = (args[0] as? List<Transaction>) ?: emptyList()
            @Suppress("UNCHECKED_CAST")
            val enrichedFiltered = (args[1] as? List<Transaction>) ?: emptyList()
            @Suppress("UNCHECKED_CAST")
            val suggestions = (args[2] as? List<String>) ?: emptyList()
            val filterState = (args[3] as? FilterState) ?: FilterState()
            val selectedTransaction = args[4] as? Transaction
            val topCardsOrder = HomeTopCardType.parse((args[5] as? String) ?: "")
            val dateFilterExpanded = (args[6] as? Boolean) ?: true
            val showPaymentTypeBreakdown = (args[7] as? Boolean) ?: false
            val showQuickInsightsCard = (args[8] as? Boolean) ?: true
            val reduceMotion = (args[9] as? Boolean) ?: false
            val transactionDisplayType = (args[10] as? TransactionDisplayType) ?: TransactionDisplayType.TREND
            @Suppress("UNCHECKED_CAST")
            val editingTopCardsOrder = args[11] as? List<HomeTopCardType>
            val mealVoucherValue = (args[12] as? Double) ?: DisplayConstant.DEFAULT_MEAL_VOUCHER_VALUE
            val savingsGoalRate = (args[13] as? Float) ?: 20f
            @Suppress("UNCHECKED_CAST")
            val prevPeriod = (args[14] as? Pair<Double, Double>) ?: (0.0 to 0.0)
            val previousPeriodIncome = prevPeriod.first
            val previousPeriodExpense = prevPeriod.second
            val transactionsLoaded = (args[15] as? Boolean) ?: false

            val totalIncome = enrichedFiltered.calculateTotalIncome()
            val totalExpense = enrichedFiltered.calculateTotalExpense() // This will be negative
            val balance = enrichedFiltered.calculateBalance() // Sum of all amounts

            // Calculate balance by payment type (optimized with Map, excluding zeros)
            val balanceByPaymentType =
                enrichedFiltered
                    .groupBy { it.paymentType }
                    .mapValues { (_, txs) -> txs.sumOf { it.amount } }
                    .filterValues { it != 0.0 }

            // Track budget exceeded: when expense increases significantly
            val expenseAbsoluteValue = kotlin.math.abs(totalExpense)
            if (expenseAbsoluteValue > previousExpenseTotal && previousExpenseTotal > 0) {
                val increasePercent =
                    ((expenseAbsoluteValue - previousExpenseTotal) / previousExpenseTotal * 100)
                        .toInt()
                if (increasePercent > 20) {
                    segmentationTracker.trackBudgetExceededAlert(
                        category = "All_Categories",
                        budget = previousExpenseTotal,
                        spent = expenseAbsoluteValue,
                    )
                }
            }
            previousExpenseTotal = expenseAbsoluteValue

            // Track category preference shift: detect top category changes
            val categoryExpenses =
                enrichedFiltered
                    .filter { it.amount < 0 } // Only expenses
                    .groupBy { it.category }
                    .mapValues { (_, txs) -> kotlin.math.abs(txs.sumOf { it.amount }) }

            val currentTopCategory = categoryExpenses.maxByOrNull { it.value }?.key
            if (previousTopCategory != null &&
                previousTopCategory != currentTopCategory &&
                currentTopCategory != null
            ) {
                segmentationTracker.trackCategoryPreferenceShift(
                    oldCategory = previousTopCategory ?: "Unknown",
                    newCategory = currentTopCategory,
                    daysDiff = 1,
                )
            }
            previousTopCategory = currentTopCategory

            // Calculate meal voucher summary from filtered transactions (respects date/search filters, like QuickInsightsCard)
            val mealVoucherTxs = enrichedFiltered.filter { it.paymentType == PaymentType.MEAL_VOUCHERS }
            val mealVoucherSummary = if (mealVoucherTxs.isNotEmpty()) {
                val received = mealVoucherTxs
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.mealVoucherCount }
                val used = mealVoucherTxs
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.mealVoucherCount }
                if (received == 0 && used == 0) {
                    null
                } else {
                    val remaining = maxOf(0, received - used)
                    MealVoucherSummary(
                        received = received,
                        used = used,
                        remaining = remaining,
                        voucherValue = mealVoucherValue,
                        remainingValue = remaining * mealVoucherValue,
                        usedValue = used * mealVoucherValue,
                    )
                }
            } else {
                null
            }

            HomeState(
                transactions = transactions,
                filteredTransactions = enrichedFiltered,
                recentTransactions = enrichedFiltered.toUi(HomeConstant.ITEM_DATE_PATTERN),
                totalIncome = totalIncome,
                totalExpense = totalExpense, // Will be negative for display
                balance = balance,
                balanceByPaymentType = balanceByPaymentType,
                isLoading = !transactionsLoaded,
                selectedPresetIndex = filterState.selectedPresetIndex,
                dateRangeFrom = filterState.dateRangeFrom,
                dateRangeTo = filterState.dateRangeTo,
                selectedTransaction = selectedTransaction,
                searchQuery = filterState.searchQuery,
                isSearchExpanded = filterState.isSearchExpanded,
                searchSuggestions = suggestions,
                topCardsOrder = topCardsOrder,
                editingTopCardsOrder = editingTopCardsOrder,
                dateFilterExpanded = dateFilterExpanded,
                showPaymentTypeBreakdown = showPaymentTypeBreakdown,
                showQuickInsightsCard = showQuickInsightsCard,
                reduceMotion = reduceMotion,
                transactionDisplayType = transactionDisplayType,
                mealVoucherSummary = mealVoucherSummary,
                errorState = ErrorState(),
                previousPeriodIncome = previousPeriodIncome,
                previousPeriodExpense = previousPeriodExpense,
                savingsGoalRate = savingsGoalRate,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(30_000),
            initialValue = HomeState(isLoading = true),
        )

    // Convenience StateFlows used by UI/tests: expose transactions and recentTransactions directly
    val transactions =
        state
            .map { it.filteredTransactions }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        observeSavedDateFilter()
        logDebug("HomeViewModel initialized")
    }

    // ── Event Handling ──
    override fun handleEvent(event: HomeEvent) {
        logDebug("Event: $event")
        when (event) {
            is HomeEvent.SelectPresetEvent -> selectPreset(event.index)
            is HomeEvent.SetDateRangeEvent -> setDateRange(event.from, event.to)
            is HomeEvent.ShowTransactionDetailsEvent -> showTransactionDetails(event.transaction)
            HomeEvent.DismissTransactionDetailsEvent -> _selectedTransactionState.value = null
            is HomeEvent.UpdateSearchQueryEvent -> updateSearchQuery(event.query)
            HomeEvent.ToggleSearchExpandedEvent -> toggleSearchExpanded()
            HomeEvent.StartTopCardsReorderEvent -> _editingTopCardsOrder.value = state.value.visibleTopCards
            is HomeEvent.MoveTopCardEvent -> moveTopCard(event.index, event.up)
            HomeEvent.CancelTopCardsReorderEvent -> _editingTopCardsOrder.value = null
            HomeEvent.ConfirmTopCardsOrderEvent -> confirmTopCardsOrder()
            is HomeEvent.SetDateFilterExpandedEvent -> setDateFilterExpanded(event.expanded)
        }
    }

    private fun showTransactionDetails(transaction: Transaction) {
        _selectedTransactionState.value = transaction
        val index = state.value.recentTransactions.indexOfFirst { it.id == transaction.id }
        analyticsManager.logEvent(
            Events.HOME_TRANSACTION_CLICKED,
            Bundle().apply {
                putInt(Params.INDEX, index)
                putString(Params.TYPE, transaction.type.name)
            },
        )
        analyticsManager.logEvent(Events.HOME_TRANSACTION_DETAIL_OPENED)
    }

    private fun updateSearchQuery(query: String) {
        val previous = _filterState.value.searchQuery
        when {
            query.isNotEmpty() && previous.isEmpty() -> {
                analyticsManager.logEvent(Events.HOME_SEARCH_SUBMITTED)
                analyticsManager.logEvent(
                    Events.SEARCH_QUERY_INITIATED,
                    Bundle().apply {
                        putInt(Params.QUERY_LENGTH, query.length)
                        putBoolean(Params.FILTERS_ACTIVE, false)
                    },
                )
            }

            query.isEmpty() && previous.isNotEmpty() -> analyticsManager.logEvent(Events.HOME_SEARCH_CLEARED)
        }
        _filterState.update { it.copy(searchQuery = query) }
    }

    private fun moveTopCard(
        index: Int,
        up: Boolean,
    ) {
        _editingTopCardsOrder.update { it?.moved(index, if (up) index - 1 else index + 1) }
    }

    /**
     * Persists the edited order. When Quick Insights is hidden it is not part of the editable
     * list, so it is re-inserted at its previous position to keep the stored order complete.
     */
    private fun confirmTopCardsOrder() {
        val current = state.value
        val edited = _editingTopCardsOrder.value ?: return
        val updated =
            if (current.showQuickInsightsCard || HomeTopCardType.QUICK_INSIGHTS in edited) {
                edited
            } else {
                val lockedIndex = current.topCardsOrder.indexOf(HomeTopCardType.QUICK_INSIGHTS)
                if (lockedIndex >= 0) {
                    edited.toMutableList().apply { add(lockedIndex.coerceAtMost(size), HomeTopCardType.QUICK_INSIGHTS) }
                } else {
                    edited
                }
            }
        _editingTopCardsOrder.value = null
        setHomeTopCardsOrder(HomeTopCardType.serialize(updated))
        analyticsManager.logEvent(Events.HOME_TOP_CARDS_REORDERED)
    }

    private fun toggleSearchExpanded() {
        _filterState.update {
            it.copy(
                isSearchExpanded = !it.isSearchExpanded,
                // Cancella il searchQuery quando la ricerca viene disabilitata
                // per tornare ai dati completi filtrati solo per data
                searchQuery = if (it.isSearchExpanded) "" else it.searchQuery,
            )
        }
    }

    private fun setHomeTopCardsOrder(order: String) {
        viewModelScope.launch {
            settingsRepository.setHomeTopCardsOrder(order)
        }
    }

    private fun setDateFilterExpanded(expanded: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDateFilterExpanded(expanded)
        }
    }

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
                            HomeState.getDateFromForPreset(savedFilter.presetIndex) to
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
        analyticsManager.logEvent(
            Events.HOME_DATE_FILTER_CHANGED,
            Bundle().apply { putString(Params.PRESET, index.toString()) },
        )
        val dateRangeTo = System.currentTimeMillis()
        val dateRangeFrom = HomeState.getDateFromForPreset(index)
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
            val result = setHomeDateFilterStateUseCase(filter)
            result.onFailure { error ->
                if (error is kotlinx.coroutines.CancellationException) throw error
                logError("Failed to persist home date filter: ${error.message}", throwable = error)
            }
        }
    }
}

/**
 * Internal filter state.
 */
private data class FilterState(
    val selectedPresetIndex: Int = 1,
    val dateRangeFrom: Long = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000),
    val dateRangeTo: Long = System.currentTimeMillis(),
    val searchQuery: String = "",
    val isSearchExpanded: Boolean = false,
)
