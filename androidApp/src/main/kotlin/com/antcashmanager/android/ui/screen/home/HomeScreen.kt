package com.antcashmanager.android.ui.screen.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.antcashmanager.android.BuildConfig
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.LocalScreenHeaderConfigCallback
import com.antcashmanager.android.navigation.ScreenHeaderConfig
import com.antcashmanager.android.ui.base.LocalMultiPaneCoordinator
import com.antcashmanager.compose.motion.AntEasterEggAnimation
import com.antcashmanager.compose.layout.FoldableAwareLayout
import com.antcashmanager.compose.layout.LocalDisplayFeatures
import com.antcashmanager.compose.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.compose.feedback.AntErrorState
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.display.TransactionDetailsPane
import com.antcashmanager.android.navigation.navigateToAddTransaction
import com.antcashmanager.android.navigation.navigateToTotalAmount
import com.antcashmanager.android.ui.mapper.labelRes
import com.antcashmanager.android.util.formatAmount
import com.antcashmanager.android.util.isProtectedSalaryTransaction
import com.antcashmanager.android.util.isValidNote
import com.antcashmanager.android.util.maskDigits
import com.antcashmanager.android.util.translateCategory
import com.antcashmanager.compose.locals.LocalAmountsMasked
import com.antcashmanager.compose.locals.LocalCurrencyFormat
import com.antcashmanager.android.ui.screen.home.event.HomeEvent
import com.antcashmanager.android.ui.screen.home.transactionDetail.TransactionDetailsRoute

import com.antcashmanager.android.ui.screen.home.view.HomeListPane
import com.antcashmanager.android.ui.screen.home.view.HomeSkeletonLoader
import com.antcashmanager.android.ui.screen.home.view.HomeTopCardsOrderDialog
import com.antcashmanager.compose.theme.AntCashManagerTheme
import org.koin.androidx.compose.koinViewModel

// ══════════════════════════════════════════════════════════════════════════════
// SCREEN
// ══════════════════════════════════════════════════════════════════════════════

/**
 * Route: binds [HomeViewModel] from Koin and forwards state to [HomeScreen].
 * Glue only, no UI of its own.
 */
@Composable
fun HomeRoute(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val viewModel: HomeViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        navController = navController,
        modifier = modifier,
    )
}

/** Stateless home screen: all data comes from [state], all actions go to [onEvent]. */
@Composable
internal fun HomeScreen(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    HomeContent(
        state = state,
        onEvent = onEvent,
        navController = navController,
        modifier = modifier,
    )
}

// ══════════════════════════════════════════════════════════════════════════════
// CONTENT
// ══════════════════════════════════════════════════════════════════════════════

@Composable
internal fun HomeContent(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    // Pure UI state: dialog visibility
    var showFromDatePicker by remember { mutableStateOf(false) }
    var showToDatePicker by remember { mutableStateOf(false) }
    var showVersionDialog by remember { mutableStateOf(false) }

    // Foldable device support
    val adaptiveLayoutInfo = rememberAdaptiveLayoutInfo(displayFeatures = LocalDisplayFeatures.current)
    val multiPaneCoordinator = LocalMultiPaneCoordinator.current
    val foldingFeature = adaptiveLayoutInfo.foldingFeature

    // Preserva scroll position durante navigazione back/forward
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    val headerConfigCallback = LocalScreenHeaderConfigCallback.current
    val dashboardTitle = stringResource(R.string.common_dashboard)
    LaunchedEffect(Unit) {
        headerConfigCallback?.invoke(
            ScreenHeaderConfig(
                title = dashboardTitle,
                showSearchIcon = true,
                hasOrderOption = true,
                onSearchClick = { onEvent(HomeEvent.ToggleSearchExpandedEvent) },
                onOrderClick = { onEvent(HomeEvent.StartTopCardsReorderEvent) },
            ),
        )
    }

    // Error state overlay (FASE 5: Error Feedback UX)
    if (state.errorState.isError) {
        AntErrorState(
            mascotRes = R.drawable.ic_piggy_bank,
            title = state.errorState.message ?: stringResource(R.string.error_generic),
            subtitle = stringResource(R.string.error_generic_subtitle),
            modifier = modifier.fillMaxSize(),
            retryLabel = null, // TODO: add RetryLastOperation event to HomeEvent
            onRetry = null,
        )
        return
    }

    if (showFromDatePicker) {
        HomeDatePickerDialog(
            initialDate = state.dateRangeFrom,
            onConfirm = { onEvent(HomeEvent.SetDateRangeEvent(it, state.dateRangeTo)) },
            onDismiss = { showFromDatePicker = false },
        )
    }
    if (showToDatePicker) {
        HomeDatePickerDialog(
            initialDate = state.dateRangeTo,
            onConfirm = { onEvent(HomeEvent.SetDateRangeEvent(state.dateRangeFrom, it)) },
            onDismiss = { showToDatePicker = false },
        )
    }
    state.editingTopCardsOrder?.let { editingOrder ->
        HomeTopCardsOrderDialog(
            order = editingOrder,
            onMoveUp = { onEvent(HomeEvent.MoveTopCardEvent(it, up = true)) },
            onMoveDown = { onEvent(HomeEvent.MoveTopCardEvent(it, up = false)) },
            onDismiss = { onEvent(HomeEvent.CancelTopCardsReorderEvent) },
            onConfirm = { onEvent(HomeEvent.ConfirmTopCardsOrderEvent) },
        )
    }
    state.selectedTransaction?.let { selected ->
        TransactionDetailsRoute(
            transaction = selected,
            onDismiss = { onEvent(HomeEvent.DismissTransactionDetailsEvent) },
        )
    }
    if (showVersionDialog) {
        AntEasterEggAnimation(
            versionName = BuildConfig.VERSION_NAME,
            onDismiss = { showVersionDialog = false },
        )
    }

    val listPane: @Composable () -> Unit = {
        HomeListPane(
            state = state,
            onEvent = onEvent,
            listState = listState,
            horizontalPadding = adaptiveLayoutInfo.horizontalPadding,
            isExpanded = adaptiveLayoutInfo.isExpanded,
            onFromDateEdit = { showFromDatePicker = true },
            onToDateEdit = { showToDatePicker = true },
            onTransactionClick = { item ->
                // Foldable split-view sync is a layout concern, so it stays in the screen
                multiPaneCoordinator?.selectTransaction(
                    transaction = item.transaction,
                    navigateToDetailsPane = foldingFeature?.isSeparating == true,
                )
                onEvent(HomeEvent.ShowTransactionDetailsEvent(item.transaction))
            },
            onAddTransaction = { navController.navigateToAddTransaction() },
            onNavigateToTotalAmount = { navController.navigateToTotalAmount() },
            modifier = modifier,
        )
    }

    // While loading, the skeleton keeps the same split as the real content on folds
    // (list pane on top, details pane empty) so nothing jumps when data arrives.
    when {
        adaptiveLayoutInfo.hasFold && foldingFeature != null ->
            FoldableAwareLayout(
                foldingFeature = foldingFeature,
                modifier = Modifier.fillMaxSize(),
                topContent = { _, _ ->
                    if (state.isLoading) {
                        HomeSkeletonLoader(horizontalPadding = adaptiveLayoutInfo.horizontalPadding)
                    } else {
                        listPane()
                    }
                },
                bottomContent = { _, _ ->
                    if (!state.isLoading && multiPaneCoordinator?.showDetailsPane?.value == true) {
                        val selected = state.selectedTransaction
                        TransactionDetailsPane(
                            title = selected?.title,
                            categoryAndTypeLabel =
                                selected?.let {
                                    "${translateCategory(it.category)} • ${stringResource(it.type.labelRes())}"
                                } ?: "",
                            formattedAmount =
                                selected?.let {
                                    val amountText = formatAmount(it.amount, LocalCurrencyFormat.current)
                                    if (LocalAmountsMasked.current && isProtectedSalaryTransaction(it)) {
                                        maskDigits(amountText)
                                    } else {
                                        amountText
                                    }
                                } ?: "",
                            notes = selected?.notes.orEmpty(),
                            isNoteValid = selected?.notes.isValidNote(),
                        )
                    }
                },
            )

        state.isLoading -> HomeSkeletonLoader(horizontalPadding = adaptiveLayoutInfo.horizontalPadding)
        else -> listPane()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeDatePickerDialog(
    initialDate: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let(onConfirm)
                    onDismiss()
                },
            ) { AppText(stringResource(R.string.common_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { AppText(stringResource(R.string.common_cancel)) }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@Preview(showBackground = true, name = "HomeContent - Light")
@Composable
private fun HomeContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeContent(state = HomeState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "HomeContent - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        HomeContent(state = HomeState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "HomeContent - 2x", fontScale = 2.0f)
@Composable
private fun HomeContentLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeContent(state = HomeState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "HomeDatePickerDialog - Light")
@Composable
private fun HomeDatePickerDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeDatePickerDialog(initialDate = 1_700_000_000_000L, onConfirm = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "HomeDatePickerDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeDatePickerDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        HomeDatePickerDialog(initialDate = 1_700_000_000_000L, onConfirm = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "HomeDatePickerDialog - 2x", fontScale = 2.0f)
@Composable
private fun HomeDatePickerDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeDatePickerDialog(initialDate = 1_700_000_000_000L, onConfirm = {}, onDismiss = {})
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — HomeScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "HomeScreen - Light")
@Composable
private fun HomeScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeScreen(state = HomeState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "HomeScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        HomeScreen(state = HomeState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "HomeScreen - 2x", fontScale = 2.0f)
@Composable
private fun HomeScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeScreen(state = HomeState(), onEvent = {}, navController = rememberNavController())
    }
}
