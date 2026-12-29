package com.antcashmanager.android.ui.screen.home.totalAmount

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.domain.model.RealBalanceEntry
import com.antcashmanager.domain.model.SavedDateFilter
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import com.antcashmanager.domain.repository.RealBalanceRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.domain.usecase.realBalance.GetLatestRealBalanceUseCase
import com.antcashmanager.domain.usecase.realBalance.GetRealBalanceHistoryUseCase
import com.antcashmanager.domain.usecase.realBalance.SetRealBalanceUseCase
import com.antcashmanager.domain.usecase.settings.GetSettingUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TotalAmountViewModelTest : BaseUnitTest() {
    private lateinit var transactionsFlow: MutableStateFlow<List<Transaction>>
    private lateinit var dateFilterFlow: MutableStateFlow<SavedDateFilter>
    private lateinit var latestRealBalanceFlow: MutableStateFlow<RealBalanceEntry?>
    private lateinit var historyFlow: MutableStateFlow<List<RealBalanceEntry>>
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var realBalanceRepository: RealBalanceRepository
    private lateinit var setRealBalanceUseCase: SetRealBalanceUseCase
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var viewModel: TotalAmountViewModel

    @Before
    fun setup() {
        val now = System.currentTimeMillis()
        transactionsFlow =
            MutableStateFlow(
                listOf(
                    Transaction(id = 1L, title = "Salary", amount = 1000.0, category = "Income", type = TransactionType.INCOME, timestamp = now),
                    Transaction(id = 2L, title = "Groceries", amount = 200.0, category = "Food", type = TransactionType.EXPENSE, timestamp = now),
                ),
            )
        dateFilterFlow = MutableStateFlow(SavedDateFilter(presetIndex = SavedDateFilter.CUSTOM_PRESET_INDEX, from = 0L, to = Long.MAX_VALUE))
        latestRealBalanceFlow = MutableStateFlow(null)
        historyFlow = MutableStateFlow(emptyList())

        transactionRepository = mockk()
        settingsRepository = mockk(relaxed = true)
        realBalanceRepository = mockk()
        setRealBalanceUseCase = mockk()
        analyticsManager = mockk(relaxed = true)

        every { transactionRepository.getAllTransactions() } returns transactionsFlow
        every { settingsRepository.getDateFilterState() } returns dateFilterFlow
        every { settingsRepository.getShowRealBalanceCard() } returns MutableStateFlow(true)
        every { realBalanceRepository.getLatest() } returns latestRealBalanceFlow
        every { realBalanceRepository.getHistory() } returns historyFlow

        viewModel = buildViewModel()
    }

    @After
    override fun tearDownDispatchers() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
            testDispatcher.scheduler.advanceUntilIdle()
        }
        super.tearDownDispatchers()
    }

    private fun buildViewModel(): TotalAmountViewModel =
        TotalAmountViewModel(
            getTransactionsUseCase = GetTransactionsUseCase(transactionRepository, testDispatcher),
            getDateFilterStateUseCase = GetSettingUseCase(getter = settingsRepository::getDateFilterState, dispatcher = testDispatcher),
            getLatestRealBalanceUseCase = GetLatestRealBalanceUseCase(realBalanceRepository, testDispatcher),
            getRealBalanceHistoryUseCase = GetRealBalanceHistoryUseCase(realBalanceRepository, testDispatcher),
            setRealBalanceUseCase = setRealBalanceUseCase,
            settingsRepository = settingsRepository,
            analyticsManager = analyticsManager,
        )

    @Test
    fun state_shouldExposeComputedTotals_whenViewModelIsInitialized() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(800.0, state.totalBalance, 0.001)
            assertEquals(1000.0, state.totalIncome, 0.001)
            assertEquals(-200.0, state.totalExpense, 0.001)
            assertEquals(2, state.transactionCount)
            collectJob.cancel()
        }

    @Test
    fun state_shouldExposeNullDifference_whenNoRealBalanceEntered() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            assertNull(viewModel.state.value.currentRealBalance)
            assertNull(viewModel.state.value.difference)
            collectJob.cancel()
        }

    @Test
    fun state_shouldExposeDifference_whenRealBalanceEntryExists() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }
            latestRealBalanceFlow.value = RealBalanceEntry(id = 1L, amount = 850.0, createdAt = System.currentTimeMillis())
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(850.0, state.currentRealBalance)
            assertEquals(50.0, state.difference!!, 0.001)
            collectJob.cancel()
        }

    @Test
    fun updateRealBalanceInput_shouldNormalizeAndStoreValue_whenEventIsEmitted() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }

            viewModel.emitEvent(TotalAmountEvent.UpdateRealBalanceInputEvent("1250,50"))
            advanceUntilIdle()

            assertEquals("1250.50", viewModel.state.value.realBalanceInput)
            collectJob.cancel()
        }

    @Test
    fun saveRealBalance_shouldPersistAmountAndSignalSuccess_whenInputIsValid() =
        runViewModelTest {
            coEvery { setRealBalanceUseCase(SetRealBalanceUseCase.Params(amount = 1250.5)) } returns Result.success(Unit)
            val collectJob = launch { viewModel.state.collect {} }

            viewModel.emitEvent(TotalAmountEvent.UpdateRealBalanceInputEvent("1250.5"))
            viewModel.emitEvent(TotalAmountEvent.SaveRealBalanceEvent)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertTrue(state.saveSucceeded)
            assertEquals("", state.realBalanceInput)
            verify(exactly = 1) { analyticsManager.logEvent(Events.REAL_BALANCE_SAVED, any()) }
            collectJob.cancel()
        }

    @Test
    fun saveRealBalance_shouldDoNothing_whenInputIsNotANumber() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }

            viewModel.emitEvent(TotalAmountEvent.UpdateRealBalanceInputEvent("abc"))
            viewModel.emitEvent(TotalAmountEvent.SaveRealBalanceEvent)
            advanceUntilIdle()

            assertFalseSaveSucceeded()
            collectJob.cancel()
        }

    private fun assertFalseSaveSucceeded() {
        assertEquals(false, viewModel.state.value.saveSucceeded)
    }

    @Test
    fun dismissSaveResult_shouldResetSaveSucceeded_whenCalled() =
        runViewModelTest {
            coEvery { setRealBalanceUseCase(any()) } returns Result.success(Unit)
            val collectJob = launch { viewModel.state.collect {} }
            viewModel.emitEvent(TotalAmountEvent.UpdateRealBalanceInputEvent("100"))
            viewModel.emitEvent(TotalAmountEvent.SaveRealBalanceEvent)
            advanceUntilIdle()

            viewModel.emitEvent(TotalAmountEvent.DismissSaveResultEvent)
            advanceUntilIdle()

            assertFalseSaveSucceeded()
            collectJob.cancel()
        }

    @Test
    fun setShowRealBalanceCard_shouldUpdateSettingAndLogAnalytics_whenToggled() =
        runViewModelTest {
            coEvery { settingsRepository.setShowRealBalanceCard(false) } just Runs
            val collectJob = launch { viewModel.state.collect {} }

            viewModel.emitEvent(TotalAmountEvent.SetShowRealBalanceCardEvent(false))
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsRepository.setShowRealBalanceCard(false) }
            verify(exactly = 1) { analyticsManager.logEvent(Events.REAL_BALANCE_CARD_TOGGLED, any()) }
            collectJob.cancel()
        }

    @Test
    fun screenOpened_shouldLogAnalyticsEvent_whenEmitted() =
        runViewModelTest {
            val collectJob = launch { viewModel.state.collect {} }

            viewModel.emitEvent(TotalAmountEvent.ScreenOpenedEvent)
            advanceUntilIdle()

            verify(exactly = 1) { analyticsManager.logEvent(Events.REAL_BALANCE_SCREEN_OPENED, any()) }
            collectJob.cancel()
        }
}
