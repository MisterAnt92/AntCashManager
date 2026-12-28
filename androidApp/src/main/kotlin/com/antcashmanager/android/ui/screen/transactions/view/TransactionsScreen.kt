package com.antcashmanager.android.ui.screen.transactions.view

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import co.touchlab.kermit.Logger
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.AppRoute
import com.antcashmanager.android.navigation.LocalScreenHeaderConfigCallback
import com.antcashmanager.android.navigation.navigateToAddTransaction
import com.antcashmanager.android.navigation.ScreenHeaderConfig
import com.antcashmanager.android.ui.base.LocalMultiPaneCoordinator
import com.antcashmanager.android.ui.components.animation.SkeletonLoader
import com.antcashmanager.android.ui.components.filter.DateRangeFilter
import com.antcashmanager.android.ui.components.filter.SearchComponent
import com.antcashmanager.android.ui.components.layout.FoldableAwareLayout
import com.antcashmanager.android.ui.components.layout.LocalDisplayFeatures
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.android.ui.components.state.AntEmptyState
import com.antcashmanager.android.ui.components.state.AntErrorState
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionDisplayType
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import com.antcashmanager.android.ui.screen.transactions.TransactionsState
import com.antcashmanager.android.ui.screen.transactions.TransactionsViewModel
import com.antcashmanager.android.ui.screen.transactions.event.TransactionsEvent

// ══════════════════════════════════════════════════════════════════════════════
// SCREEN
// ══════════════════════════════════════════════════════════════════════════════

@Composable
fun TransactionsScreen(
    navController: NavController? = null,
    modifier: Modifier = Modifier,
) {
    Logger.d(tag = "TransactionsScreen") { "Displaying TransactionsScreen" }
    val viewModel: TransactionsViewModel =
        koinViewModel()

    val state by viewModel.state.collectAsStateWithLifecycle()
    val transactionDisplayType = state.transactionDisplayType

    TransactionsContent(
        params =
            TransactionsContentParams(
                state = state,
                onEvent = viewModel::emitEvent,
                navController = navController,
                transactionDisplayType = transactionDisplayType,
                modifier = modifier,
            ),
    )
}

// ══════════════════════════════════════════════════════════════════════════════
// CONTENT
// ══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun TransactionsContent(params: TransactionsContentParams) {
    val state = params.state
    val onEvent = params.onEvent
    val navController = params.navController
    val transactionDisplayType = params.transactionDisplayType
    val modifier = params.modifier

    // Local UI state for dialogs only (not business logic)
    var showFromDatePicker by remember { mutableStateOf(false) }
    var showToDatePicker by remember { mutableStateOf(false) }
    // DateRangeFilter expanded state from state (UDF)
    val dateFilterExpanded = state.dateFilterExpanded
    val coroutineScope = rememberCoroutineScope()

    // Foldable device support
    val displayFeatures = LocalDisplayFeatures.current
    val adaptiveLayoutInfo = rememberAdaptiveLayoutInfo(displayFeatures = displayFeatures)
    val multiPaneCoordinator = LocalMultiPaneCoordinator.current
    val foldingFeature = adaptiveLayoutInfo.foldingFeature

    val listState = rememberLazyListState()
    val showScrollToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 3 }
    }

    // Dialogs
    if (showFromDatePicker) {
        val datePickerState =
            rememberDatePickerState(
                initialSelectedDateMillis = state.dateRangeFrom,
            )
        DatePickerDialog(
            onDismissRequest = { showFromDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onEvent(
                                TransactionsEvent.SetDateRangeEvent(
                                    from = it,
                                    to = state.dateRangeTo,
                                ),
                            )
                        }
                        showFromDatePicker = false
                    },
                ) {
                    AppText(stringResource(R.string.common_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showFromDatePicker = false }) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showToDatePicker) {
        val datePickerState =
            rememberDatePickerState(
                initialSelectedDateMillis = state.dateRangeTo,
            )
        DatePickerDialog(
            onDismissRequest = { showToDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onEvent(
                                TransactionsEvent.SetDateRangeEvent(
                                    from = state.dateRangeFrom,
                                    to = it,
                                ),
                            )
                        }
                        showToDatePicker = false
                    },
                ) {
                    AppText(stringResource(R.string.common_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showToDatePicker = false }) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Configure screen header with actions
    val headerConfigCallback = LocalScreenHeaderConfigCallback.current
    val transactionsTitle = stringResource(R.string.common_transactions)

    LaunchedEffect(Unit) {
        headerConfigCallback?.invoke(
            ScreenHeaderConfig(
                title = transactionsTitle,
                filterCount = if (state.hasActiveFilters) 1 else 0,
                onFilterClick = {
                    onEvent(TransactionsEvent.ToggleFiltersExpandedEvent)
                },
                actions = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                onEvent(
                                    TransactionsEvent.ToggleSearchExpandedEvent,
                                )
                            },
                        ) {
                            Icon(
                                imageVector = if (state.isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = stringResource(R.string.transactions_search),
                                tint =
                                    if (state.searchQuery.isNotEmpty()) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                            )
                        }
                    }
                },
            ),
        )
    }

    // FASE 1: Composable for list pane (used in both single-pane and split-pane layouts)
    @Composable
    fun TransactionListPane() {
        val isGridLayout = false
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .testTag("transactions_screen"),
        ) {
            if (isGridLayout) {
                // FASE 2: Tablet grid layout (2 columns) for expanded screens without fold
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = adaptiveLayoutInfo.horizontalPadding,
                                vertical = 0.dp,
                            )
                            .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(TransactionsScreenDefaults.CardSpacing),
                    verticalArrangement = Arrangement.spacedBy(TransactionsScreenDefaults.CardSpacing),
                    contentPadding = PaddingValues(bottom = TransactionsScreenDefaults.ListBottomSpacer),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column {
                            TransactionListHeaders(
                                state = state,
                                onEvent = onEvent,
                                dateFilterExpanded = dateFilterExpanded,
                                onShowFromDatePicker = { showFromDatePicker = true },
                                onShowToDatePicker = { showToDatePicker = true },
                            )
                        }
                    }
                    when {
                        state.isLoading -> {
                            // Same edge alignment as the real grid cards (no extra inset)
                            items(6) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    SkeletonLoader(
                                        height = TransactionsScreenDefaults.SkeletonLoaderHeight,
                                        cornerRadius = TransactionsScreenDefaults.SkeletonLoaderCornerRadius,
                                    )
                                    VerticalSpacer(SpacingSize.XS)
                                    SkeletonLoader(
                                        height = TransactionsScreenDefaults.SkeletonLoaderBottomHeight,
                                        cornerRadius = TransactionsScreenDefaults.SkeletonLoaderCornerRadius,
                                    )
                                }
                            }
                        }

                        state.filteredTransactions.isEmpty() -> {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                AntEmptyState(
                                    mascotRes = R.drawable.ic_piggy_bank,
                                    title = stringResource(R.string.empty_state_no_transactions),
                                    subtitle = stringResource(R.string.empty_state_no_transactions_subtitle),
                                    modifier = Modifier.fillMaxWidth(),
                                    actionLabel = if (state.hasActiveFilters)
                                        stringResource(R.string.empty_state_clear_filters_cta)
                                    else
                                        stringResource(R.string.empty_state_add_transaction_cta),
                                    onAction = if (state.hasActiveFilters)
                                        { { onEvent(TransactionsEvent.ClearAllFiltersEvent) } }
                                    else
                                        { { navController?.navigateToAddTransaction() } },
                                )
                            }
                        }

                        else -> {
                            itemsIndexed(
                                items = state.filteredTransactions,
                                key = { _, transaction -> transaction.id },
                            ) { idx, transaction ->
                                TransactionItem(
                                    transaction = transaction,
                                    index = idx,
                                    onClick = {
                                        multiPaneCoordinator?.selectTransaction(
                                            transaction = transaction,
                                            navigateToDetailsPane = foldingFeature?.isSeparating == true,
                                        )
                                        navController?.navigate(
                                            AppRoute.TransactionRoute.Edit.createRoute(transaction.id),
                                        )
                                    },
                                    displayType = transactionDisplayType,
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = adaptiveLayoutInfo.horizontalPadding,
                                vertical = 0.dp,
                            )
                            .padding(top = 4.dp),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(TransactionsScreenDefaults.CardSpacing),
                    contentPadding = PaddingValues(bottom = TransactionsScreenDefaults.ListBottomSpacer),
                ) {
                    // Search bar
                    if (state.isSearchExpanded) {
                        item {
                            SearchComponent(
                                isVisible = true,
                                searchQuery = state.searchQuery,
                                onSearchQueryChange = {
                                    onEvent(
                                        TransactionsEvent
                                            .UpdateSearchQueryEvent(
                                                it,
                                            ),
                                    )
                                },
                                searchSuggestions = state.searchSuggestions,
                            )
                        }
                    }
                    // Filters
                    if (state.isFiltersExpanded) {
                        item { VerticalSpacer(SpacingSize.SM) }
                        item {
                            FilterCard(
                                categories = state.categories,
                                selectedCategory = state.pendingCategory,
                                selectedTransactionType = state.pendingTransactionType,
                                selectedPaymentType = state.pendingPaymentType,
                                onCategorySelected = {
                                    onEvent(
                                        TransactionsEvent
                                            .UpdateCategoryFilterEvent(
                                                it,
                                            ),
                                    )
                                },
                                onTransactionTypeSelected = {
                                    onEvent(
                                        TransactionsEvent
                                            .UpdateTransactionTypeFilterEvent(
                                                it,
                                            ),
                                    )
                                },
                                onPaymentTypeSelected = {
                                    onEvent(
                                        TransactionsEvent
                                            .UpdatePaymentTypeFilterEvent(
                                                it,
                                            ),
                                    )
                                },
                                onClearFilters = {
                                    onEvent(
                                        TransactionsEvent.ClearAllFiltersEvent,
                                    )
                                },
                                hasFilterChanges = state.hasFilterChanges,
                                onApplyFilters = {
                                    onEvent(
                                        TransactionsEvent.ApplyFiltersEvent,
                                    )
                                    onEvent(
                                        TransactionsEvent.ToggleFiltersExpandedEvent,
                                    )
                                },
                                onCancelFilters = {
                                    onEvent(
                                        TransactionsEvent.CancelFilterChangesEvent,
                                    )
                                },
                            )
                        }
                    }
                    // Active filters indicator (compact)
                    if (state.hasActiveFilters && !state.isFiltersExpanded) {
                        item { VerticalSpacer(SpacingSize.XS) }
                        item {
                            ActiveFiltersRow(
                                searchQuery = state.searchQuery,
                                selectedCategory = state.selectedCategory,
                                selectedTransactionType = state.selectedTransactionType,
                                selectedPaymentType = state.selectedPaymentType,
                                onClearAll = {
                                    onEvent(
                                        TransactionsEvent.ClearAllFiltersEvent,
                                    )
                                },
                            )
                        }
                    }
                    item { VerticalSpacer(SpacingSize.SM) }
                    // Date Range Filter
                    item {
                        DateRangeFilter(
                            selectedPresetIndex = state.selectedPresetIndex,
                            presets = TransactionsState.Companion.PRESETS,
                            dateRangeFrom = state.dateRangeFrom,
                            dateRangeTo = state.dateRangeTo,
                            expanded = dateFilterExpanded,
                            onExpandedChange = { expanded ->
                                onEvent(
                                    TransactionsEvent
                                        .SetDateFilterExpandedEvent(
                                            expanded,
                                        ),
                                )
                            },
                            onPresetSelected = {
                                onEvent(
                                    TransactionsEvent
                                        .SelectPresetEvent(
                                            it,
                                        ),
                                )
                            },
                            onFromDateEdit = { showFromDatePicker = true },
                            onToDateEdit = { showToDatePicker = true },
                        )
                    }
                    item { VerticalSpacer(SpacingSize.SM) }
                    // Results count
                    if (state.hasActiveFilters) {
                        item {
                            AppText(
                                text =
                                    stringResource(
                                        R.string.transactions_results_count,
                                        state.filteredTransactions.size,
                                    ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        item { VerticalSpacer(SpacingSize.XS) }
                    }
                    // Content based on state
                    when {
                        state.isLoading -> {
                            // Same edge alignment as the real list rows (no extra inset)
                            items(5) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    SkeletonLoader(
                                        height = TransactionsScreenDefaults.SkeletonLoaderHeight,
                                        cornerRadius = TransactionsScreenDefaults.SkeletonLoaderCornerRadius,
                                    )
                                    VerticalSpacer(SpacingSize.XS)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(TransactionsScreenDefaults.SectionSpacing),
                                    ) {
                                        repeat(2) {
                                            SkeletonLoader(
                                                modifier =
                                                    Modifier
                                                        .weight(1f)
                                                        .height(TransactionsScreenDefaults.SkeletonLoaderRowHeight),
                                                cornerRadius = TransactionsScreenDefaults.SkeletonLoaderRowCornerRadius,
                                            )
                                        }
                                    }
                                    VerticalSpacer(SpacingSize.XS)
                                    SkeletonLoader(
                                        height = TransactionsScreenDefaults.SkeletonLoaderBottomHeight,
                                        cornerRadius = TransactionsScreenDefaults.SkeletonLoaderCornerRadius,
                                    )
                                }
                            }
                            item { VerticalSpacer(SpacingSize.XXXL) }
                        }

                        state.filteredTransactions.isEmpty() -> {
                            item {
                                AntEmptyState(
                                    mascotRes = R.drawable.ic_piggy_bank,
                                    title = stringResource(R.string.empty_state_no_transactions),
                                    subtitle = stringResource(R.string.empty_state_no_transactions_subtitle),
                                    modifier = Modifier.fillMaxWidth(),
                                    actionLabel = if (state.hasActiveFilters)
                                        stringResource(R.string.empty_state_clear_filters_cta)
                                    else
                                        stringResource(R.string.empty_state_add_transaction_cta),
                                    onAction = if (state.hasActiveFilters)
                                        { { onEvent(TransactionsEvent.ClearAllFiltersEvent) } }
                                    else
                                        { { navController?.navigateToAddTransaction() } },
                                )
                            }
                        }

                        else -> {
                            itemsIndexed(
                                items = state.filteredTransactions,
                                key = { _, transaction -> transaction.id },
                            ) { idx, transaction ->
                                TransactionItem(
                                    transaction = transaction,
                                    index = idx,
                                    onClick = {
                                        onEvent(TransactionsEvent.LogItemClickedEvent(transaction, idx))
                                        // Notify multi-pane coordinator for foldable split-view sync
                                        multiPaneCoordinator?.selectTransaction(
                                            transaction = transaction,
                                            navigateToDetailsPane = foldingFeature?.isSeparating == true,
                                        )
                                        navController?.navigate(
                                            AppRoute.TransactionRoute.Edit.createRoute(transaction.id),
                                        )
                                    },
                                    displayType = transactionDisplayType,
                                )
                            }
                        }
                    }
                }
            } // end else (single-column LazyColumn)
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Compare solo quando serve, sopra i FAB principali senza lasciare "buchi" in basso.
                AnimatedVisibility(
                    visible = showScrollToTop,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                ) {
                    FloatingActionButton(
                        onClick = {
                            coroutineScope.launch {
                                listState.animateScrollToItem(0)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    // FloatingActionButton scan receipt (sempre visibile)
                    FloatingActionButton(
                        onClick = {
                            onEvent(TransactionsEvent.ReceiptScanOpenedEvent)
                            navController?.navigate(AppRoute.TransactionRoute.ReceiptScan.route)
                        },
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = stringResource(R.string.receipt_scan_nav_label),
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    // FloatingActionButton add transaction (sempre visibile)
                    FloatingActionButton(
                        onClick = {
                            onEvent(TransactionsEvent.AddTransactionOpenedEvent)
                            navController?.navigate(AppRoute.TransactionRoute.Add.route)
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.transactions_add),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
    }

    // FASE 1: Composable for transaction details pane (used in split-pane layout on foldable)
    @Composable
    fun TransactionDetailsPane(transaction: Transaction) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppText(
                text = "Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            AppText(
                text = transaction.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            AppText(
                text = "${transaction.category} • ${transaction.type.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AppText(
                text = "€ ${String.format("%.2f", kotlin.math.abs(transaction.amount))}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )

            if (transaction.notes.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = DividerDefaults.Thickness,
                    color = DividerDefaults.color
                )
                AppText(
                    text = "Notes",
                    style = MaterialTheme.typography.labelMedium,
                )
                AppText(
                    text = transaction.notes,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }

    // Error state overlay (FASE 5: Error Feedback UX)
    if (state.errorState.isError) {
        AntErrorState(
            mascotRes = R.drawable.ic_piggy_bank,
            title = state.errorState.message ?: stringResource(R.string.error_generic),
            subtitle = stringResource(R.string.error_generic_subtitle),
            modifier = modifier.fillMaxSize(),
            retryLabel = null, // TODO: add RetryLastOperation event to TransactionsEvent
            onRetry = null,
        )
        return
    }

    // FASE 1: Main layout logic - choose between split-pane and single-pane
    if (adaptiveLayoutInfo.hasFold && adaptiveLayoutInfo.foldingFeature != null) {
        // Split-pane layout for foldable devices
        FoldableAwareLayout(
            foldingFeature = adaptiveLayoutInfo.foldingFeature,
            modifier = Modifier.fillMaxSize(),
            topContent = { _, _ ->
                TransactionListPane()
            },
            bottomContent = { _, _ ->
                // Details pane (MVP: placeholder for foldable devices)
                // Note: TransactionsScreen uses navigation for details, not split-pane
                // This can be enhanced later when selectedTransaction is added to state
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppText(
                        text = "Select a transaction to view details",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    } else {
        // Single-pane layout for phones and tablets without fold
        TransactionListPane()
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PARAMS & COSTANTI
// ══════════════════════════════════════════════════════════════════════════════

/**
 * Parametri raggruppati per TransactionsContent per ridurre la lunghezza della signature.
 */
data class TransactionsContentParams(
    val state: TransactionsState,
    val onEvent: (TransactionsEvent) -> Unit,
    val navController: NavController? = null,
    val transactionDisplayType: TransactionDisplayType = TransactionDisplayType.TREND,
    val modifier: Modifier = Modifier,
)

private object TransactionsScreenDefaults {
    val ScreenHorizontalPadding = 16.dp
    val ScreenVerticalPadding = 12.dp
    val CardSpacing = 12.dp
    val SectionSpacing = 8.dp
    val FilterChipSpacing = 8.dp
    val FilterChipVerticalSpacing = 4.dp
    val FilterCardPadding = 12.dp
    val SkeletonLoaderHeight = 16.dp
    val SkeletonLoaderCornerRadius = 8
    val SkeletonLoaderRowHeight = 12.dp
    val SkeletonLoaderRowCornerRadius = 6
    val SkeletonLoaderBottomHeight = 20.dp
    val ScrollToTopButtonSize = 44.dp
    val ScrollToTopIconSize = 20.dp
    val ReceiptButtonIconSize = 24.dp
    val AddButtonIconSize = 28.dp
    val FilterHeaderSpacing = 4.dp
    val FilterHeaderFontWeight = FontWeight.SemiBold
    val FilterSectionSpacing = 6.dp
    val ListBottomSpacer = 80.dp
}

@Preview(showBackground = true, name = "TransactionsContent - Light")
@Composable
private fun TransactionsContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsContent(
            params = TransactionsContentParams(
                state = TransactionsState(),
                onEvent = {},
                navController = null,
                transactionDisplayType = TransactionDisplayType.TREND,
            ),
        )
    }
}

@Preview(showBackground = true, name = "TransactionsContent - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionsContent(
            params = TransactionsContentParams(
                state = TransactionsState(),
                onEvent = {},
                navController = null,
                transactionDisplayType = TransactionDisplayType.TREND,
            ),
        )
    }
}

@Preview(showBackground = true, name = "TransactionsContent - 2x", fontScale = 2.0f)
@Composable
private fun TransactionsContentLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsContent(
            params = TransactionsContentParams(
                state = TransactionsState(),
                onEvent = {},
                navController = null,
                transactionDisplayType = TransactionDisplayType.TREND,
            ),
        )
    }
}
