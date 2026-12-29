package com.antcashmanager.android.ui.screen.home.view

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.screen.common.getRangeDisplayText
import com.antcashmanager.compose.inputs.DateRangeFilter
import com.antcashmanager.compose.inputs.SearchComponent
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.feedback.AntEmptyState
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.android.ui.mapper.TransactionUi
import com.antcashmanager.android.ui.screen.home.HomeConstant
import com.antcashmanager.android.ui.screen.home.HomeState
import com.antcashmanager.android.ui.screen.home.event.HomeEvent
import com.antcashmanager.android.ui.screen.home.model.HomeTopCardType
import androidx.compose.foundation.layout.Box
import com.antcashmanager.compose.theme.AntCashManagerTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val HOME_SCREEN_TAG = "home_screen"
private const val RECENT_COUNT_TAG = "recent_transactions_count"
private const val SEARCH_TAG = "search_component"

/** Scrollable list pane of the Home screen (used both single-pane and as the top pane on foldables). */
@Composable
fun HomeListPane(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    listState: LazyListState,
    horizontalPadding: Dp,
    isExpanded: Boolean,
    onFromDateEdit: () -> Unit,
    onToDateEdit: () -> Unit,
    onTransactionClick: (TransactionUi) -> Unit,
    onAddTransaction: (() -> Unit)? = null,
    onNavigateToTotalAmount: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val showScrollToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > HomeConstant.SCROLL_TO_TOP_ITEM_THRESHOLD }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag(HOME_SCREEN_TAG),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            AnimatedVisibility(
                visible = showScrollToTop,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                FloatingActionButton(
                    onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = stringResource(R.string.home_scroll_to_top),
                    )
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = horizontalPadding, vertical = 0.dp)
                    .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(SpacingSize.MD.dp),
        ) {
            if (!state.isSearchExpanded) {
                item {
                    DateRangeFilter(
                        selectedPresetIndex = state.selectedPresetIndex,
                        presets = HomeState.PRESETS,
                        displayText =
                            getRangeDisplayText(
                                selectedPresetIndex = state.selectedPresetIndex,
                                dateRangeFrom = state.dateRangeFrom,
                                dateRangeTo = state.dateRangeTo,
                            ),
                        dateRangeFrom = state.dateRangeFrom,
                        dateRangeTo = state.dateRangeTo,
                        expanded = state.dateFilterExpanded,
                        onExpandedChange = { onEvent(HomeEvent.SetDateFilterExpandedEvent(it)) },
                        onPresetSelected = { onEvent(HomeEvent.SelectPresetEvent(it)) },
                        onFromDateEdit = onFromDateEdit,
                        onToDateEdit = onToDateEdit,
                    )
                }
                state.visibleTopCards.forEach { topCardType ->
                    item(key = topCardType.storageKey) {
                        TopCard(topCardType, state, onNavigateToTotalAmount)
                    }
                }
                val savingsRate = state.savingsRate
                if (savingsRate != null) {
                    item(key = "savings_rate_card") {
                        SavingsRateCard(
                            savingsAmount = state.savingsAmount,
                            savingsRate = savingsRate,
                            savingsGoalRate = state.savingsGoalRate,
                        )
                    }
                }
            }

            item {
                AppText(
                    text = stringResource(R.string.home_recent_transactions_count, state.transactionCount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag(RECENT_COUNT_TAG),
                )
            }

            // Rendered as its own item so the FocusRequester is attached after composition
            if (state.isSearchExpanded) {
                item {
                    SearchComponent(
                        isVisible = true,
                        searchQuery = state.searchQuery,
                        onSearchQueryChange = { onEvent(HomeEvent.UpdateSearchQueryEvent(it)) },
                        searchSuggestions = state.searchSuggestions,
                        modifier = Modifier.testTag(SEARCH_TAG),
                    )
                }
            }

            if (state.recentTransactions.isEmpty()) {
                item {
                    AntEmptyState(
                        mascotRes = R.drawable.ic_piggy_bank,
                        title = stringResource(R.string.empty_state_no_transactions),
                        subtitle = stringResource(R.string.empty_state_no_transactions_subtitle),
                        actionLabel = onAddTransaction?.let { stringResource(R.string.empty_state_add_transaction_cta) },
                        onAction = onAddTransaction,
                    )
                }
            } else {
                itemsIndexed(
                    items = state.recentTransactions,
                    key = { _, transaction -> transaction.id },
                ) { idx, transaction ->
                    RecentTransactionItem(
                        transaction = transaction,
                        index = idx,
                        onClick = { onTransactionClick(transaction) },
                        displayType = state.transactionDisplayType,
                    )
                }
            }

            item { VerticalSpacer(SpacingSize.XS) }
        }
    }
}

@Composable
private fun TopCard(
    type: HomeTopCardType,
    state: HomeState,
    onNavigateToTotalAmount: (() -> Unit)? = null,
) {
    when (type) {
        HomeTopCardType.BALANCE ->
            BalanceCard(
                balance = state.balance,
                showPaymentTypeBreakdown = state.showPaymentTypeBreakdown,
                balanceByPaymentType = state.balanceByPaymentTypeOrdered,
                reduceMotion = state.reduceMotion,
                transactionCount = state.transactionCount,
                dailyAverageExpense = state.dailyAverageExpense,
                showRealBalance = state.showRealBalanceCard,
                realBalance = state.realBalance,
                onClick = onNavigateToTotalAmount,
            )

        HomeTopCardType.INCOME_EXPENSE ->
            IncomeExpenseRow(
                totalIncome = state.totalIncome,
                totalExpense = abs(state.totalExpense),
                incomeDeltaPercent = state.incomeDeltaPercent,
                expenseDeltaPercent = state.expenseDeltaPercent,
                incomeAbsoluteDelta = state.incomeAbsoluteDelta,
                expenseAbsoluteDelta = state.expenseAbsoluteDelta,
            )

        HomeTopCardType.QUICK_INSIGHTS ->
            QuickInsightsCard(
                transactionCount = state.transactionCount,
                netBalance = state.netBalance,
                averageAmount = state.averageAmount,
                dailyAverageExpense = state.dailyAverageExpense,
                biggestExpenseCategory = state.biggestExpense?.category,
                biggestExpenseAmount = state.biggestExpense?.amount,
            )

        HomeTopCardType.MEAL_VOUCHERS ->
            state.mealVoucherSummary?.let { MealVoucherCard(summary = it) }
    }
}

@Preview(showBackground = true, name = "HomeListPane - Light")
@Composable
private fun HomeListPaneLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeListPane(
            state = HomeState(),
            onEvent = {},
            listState = rememberLazyListState(),
            horizontalPadding = 16.dp,
            isExpanded = false,
            onFromDateEdit = {},
            onToDateEdit = {},
            onTransactionClick = {},
        )
    }
}

@Preview(showBackground = true, name = "HomeListPane - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeListPaneDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        HomeListPane(
            state = HomeState(),
            onEvent = {},
            listState = rememberLazyListState(),
            horizontalPadding = 16.dp,
            isExpanded = false,
            onFromDateEdit = {},
            onToDateEdit = {},
            onTransactionClick = {},
        )
    }
}

@Preview(showBackground = true, name = "HomeListPane - 2x", fontScale = 2.0f)
@Composable
private fun HomeListPaneLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeListPane(
            state = HomeState(),
            onEvent = {},
            listState = rememberLazyListState(),
            horizontalPadding = 16.dp,
            isExpanded = false,
            onFromDateEdit = {},
            onToDateEdit = {},
            onTransactionClick = {},
        )
    }
}

@Preview(showBackground = true, name = "TopCard - Light")
@Composable
private fun TopCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TopCard(type = HomeTopCardType.BALANCE, state = HomeState())
    }
}

@Preview(showBackground = true, name = "TopCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TopCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TopCard(type = HomeTopCardType.BALANCE, state = HomeState())
    }
}

@Preview(showBackground = true, name = "TopCard - 2x", fontScale = 2.0f)
@Composable
private fun TopCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TopCard(type = HomeTopCardType.BALANCE, state = HomeState())
    }
}
