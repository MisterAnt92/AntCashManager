package com.antcashmanager.android.ui.screen.home.totalAmount

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.android.ui.screen.common.DateRangePreset
import com.antcashmanager.android.ui.screen.transactions.addImport.validator.TransactionValidator
import com.antcashmanager.architecture.ErrorState
import com.antcashmanager.domain.model.RealBalanceEntry
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.calculateBalance
import com.antcashmanager.domain.model.calculateTotalExpense
import com.antcashmanager.domain.model.calculateTotalIncome
import com.antcashmanager.domain.model.withCorrectAmounts
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.realBalance.GetLatestRealBalanceUseCase
import com.antcashmanager.domain.usecase.realBalance.GetRealBalanceHistoryUseCase
import com.antcashmanager.domain.usecase.realBalance.SetRealBalanceUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel della schermata Saldo Totale / Saldo Reale.
 *
 * Il Saldo Totale mostrato qui mirror-a esattamente il filtro data che Home sta usando in quel
 * momento ([getDateFilterStateUseCase]), così le due schermate restano sempre coerenti.
 */
class TotalAmountViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getDateFilterStateUseCase: GetSettingUseCase<SavedDateFilter>,
    private val getLatestRealBalanceUseCase: GetLatestRealBalanceUseCase,
    private val getRealBalanceHistoryUseCase: GetRealBalanceHistoryUseCase,
    private val setRealBalanceUseCase: SetRealBalanceUseCase,
    private val settingsRepository: SettingsRepository,
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<TotalAmountEvent, TotalAmountState>(TotalAmountState()) {

    // ── Local, ephemeral UI state (not persisted): included directly in the combine below ──
    private val _realBalanceInput = MutableStateFlow("")
    private val _saveSucceeded = MutableStateFlow(false)
    private val _errorState = MutableStateFlow(ErrorState())

    private val transactionsFlow =
        getTransactionsUseCase()
            .map { it.getOrElse { emptyList() }.withCorrectAmounts() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val dateFilterFlow =
        getDateFilterStateUseCase()
            .map { it.getOrNull() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val latestRealBalanceFlow =
        getLatestRealBalanceUseCase()
            .map { it.getOrNull() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val historyFlow =
        getRealBalanceHistoryUseCase()
            .map { it.getOrElse { emptyList() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val showRealBalanceCardFlow =
        settingsRepository.getShowRealBalanceCard()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    override val state: StateFlow<TotalAmountState> =
        combine(
            transactionsFlow,
            dateFilterFlow,
            latestRealBalanceFlow,
            historyFlow,
            showRealBalanceCardFlow,
            _realBalanceInput,
            _saveSucceeded,
            _errorState,
        ) { args: Array<Any?> ->
            @Suppress("UNCHECKED_CAST")
            val transactions = (args[0] as? List<Transaction>) ?: emptyList()
            val filter = args[1] as? SavedDateFilter
            val latest = args[2] as? RealBalanceEntry
            @Suppress("UNCHECKED_CAST")
            val history = (args[3] as? List<RealBalanceEntry>) ?: emptyList()
            val showRealBalanceCard = (args[4] as? Boolean) ?: true
            val realBalanceInput = (args[5] as? String) ?: ""
            val saveSucceeded = (args[6] as? Boolean) ?: false
            val errorState = (args[7] as? ErrorState) ?: ErrorState()

            val (from, to) = dateRange(filter)
            val filtered = transactions.filter { it.timestamp in from..to }
            TotalAmountState(
                totalBalance = filtered.calculateBalance(),
                totalIncome = filtered.calculateTotalIncome(),
                totalExpense = filtered.calculateTotalExpense(),
                transactionCount = filtered.size,
                realBalanceInput = realBalanceInput,
                currentRealBalance = latest?.amount,
                history = history,
                showRealBalanceCard = showRealBalanceCard,
                saveSucceeded = saveSucceeded,
                errorState = errorState,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(TotalAmountConstant.SHARING_TIMEOUT),
            TotalAmountState(isLoading = true),
        )

    /** Ricalcola il range [from, to] dal filtro salvato, ricomputando i preset relativi come Home. */
    private fun dateRange(filter: SavedDateFilter?): Pair<Long, Long> {
        if (filter == null) return 0L to System.currentTimeMillis()
        if (filter.presetIndex == SavedDateFilter.CUSTOM_PRESET_INDEX) return filter.from to filter.to
        val from = DateRangePreset.dateFromForPreset(filter.presetIndex)
        val to =
            Calendar.getInstance().apply {
                timeInMillis = System.currentTimeMillis()
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
        return from to to
    }

    override fun handleEvent(event: TotalAmountEvent) {
        logDebug("Event: $event")
        when (event) {
            is TotalAmountEvent.UpdateRealBalanceInputEvent -> updateRealBalanceInput(event.value)
            TotalAmountEvent.SaveRealBalanceEvent -> saveRealBalance()
            is TotalAmountEvent.SetShowRealBalanceCardEvent -> setShowRealBalanceCard(event.show)
            TotalAmountEvent.DismissSaveResultEvent -> _saveSucceeded.value = false
            TotalAmountEvent.ScreenOpenedEvent -> analyticsManager.logEvent(Events.REAL_BALANCE_SCREEN_OPENED)
        }
    }

    private fun updateRealBalanceInput(value: String) {
        _realBalanceInput.value = TransactionValidator.normalizeAmount(value)
    }

    private fun saveRealBalance() {
        val amount = _realBalanceInput.value.toDoubleOrNull() ?: return
        viewModelScope.launch {
            setRealBalanceUseCase(SetRealBalanceUseCase.Params(amount = amount))
                .handleError { errorState -> _errorState.update { errorState } }
            analyticsManager.logEvent(Events.REAL_BALANCE_SAVED)
            _realBalanceInput.value = ""
            _saveSucceeded.value = true
        }
    }

    private fun setShowRealBalanceCard(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowRealBalanceCard(show)
            analyticsManager.logEvent(Events.REAL_BALANCE_CARD_TOGGLED)
        }
    }
}
