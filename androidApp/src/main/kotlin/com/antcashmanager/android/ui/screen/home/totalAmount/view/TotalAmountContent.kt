package com.antcashmanager.android.ui.screen.home.totalAmount.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.screen.home.totalAmount.TotalAmountState
import com.antcashmanager.android.util.formatAmount
import com.antcashmanager.compose.actions.AppButton
import com.antcashmanager.compose.display.MoneyText
import com.antcashmanager.compose.foundation.AppSwitch
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.inputs.AppTextField
import com.antcashmanager.compose.inputs.InputType
import com.antcashmanager.compose.locals.LocalCurrencyFormat
import com.antcashmanager.compose.surfaces.AppCard
import com.antcashmanager.compose.surfaces.AppCardSectionHeader
import com.antcashmanager.compose.theme.expenseColor
import com.antcashmanager.compose.theme.incomeColor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TotalAmountContent(
    state: TotalAmountState,
    onRealBalanceInputChanged: (String) -> Unit,
    onSaveRealBalance: () -> Unit,
    onShowRealBalanceCardChanged: (Boolean) -> Unit,
    onDismissSaveResult: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { AppText(stringResource(R.string.total_amount_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    end = 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                TotalBalanceSummaryCard(state = state)
            }
            item {
                VerticalSpacer(SpacingSize.SM)
                AppText(
                    text = stringResource(R.string.total_amount_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                VerticalSpacer(SpacingSize.MD)
                RealBalanceInputSection(
                    state = state,
                    onRealBalanceInputChanged = onRealBalanceInputChanged,
                    onSaveRealBalance = onSaveRealBalance,
                    onDismissSaveResult = onDismissSaveResult,
                )
            }
            if (state.currentRealBalance != null) {
                item {
                    VerticalSpacer(SpacingSize.MD)
                    DifferenceCard(state = state)
                }
            }
            item {
                VerticalSpacer(SpacingSize.MD)
                AppCard(
                    title = stringResource(R.string.settings_show_real_balance_card),
                    subtitle = stringResource(R.string.total_amount_show_on_home_card_desc),
                    leadingIcon = Icons.Filled.AccountBalanceWallet,
                    trailingContent = {
                        AppSwitch(
                            checked = state.showRealBalanceCard,
                            onCheckedChange = onShowRealBalanceCardChanged,
                        )
                    },
                    onClick = { onShowRealBalanceCardChanged(!state.showRealBalanceCard) },
                )
            }
            if (state.history.isNotEmpty()) {
                item {
                    StatisticsSection(state = state)
                }
            }
        }
    }
}

@Composable
private fun TotalBalanceSummaryCard(state: TotalAmountState) {
    val currencyFormat = LocalCurrencyFormat.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppText(
            text = stringResource(R.string.home_total_balance),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        VerticalSpacer(SpacingSize.XS)
        MoneyText(
            formattedAmount = formatAmount(state.totalBalance, currencyFormat),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        VerticalSpacer(SpacingSize.SM)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AppText(
                text = stringResource(R.string.home_balance_stats_transactions, state.transactionCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RealBalanceInputSection(
    state: TotalAmountState,
    onRealBalanceInputChanged: (String) -> Unit,
    onSaveRealBalance: () -> Unit,
    onDismissSaveResult: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AppTextField(
            value = state.realBalanceInput,
            onValueChange = onRealBalanceInputChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { AppText(stringResource(R.string.total_amount_input_label)) },
            placeholder = { AppText(stringResource(R.string.total_amount_input_placeholder)) },
            inputType = InputType.Decimal,
        )
        VerticalSpacer(SpacingSize.SM)
        AppButton(
            text = stringResource(R.string.total_amount_save),
            modifier = Modifier.fillMaxWidth(),
            onClick = onSaveRealBalance,
            enabled = state.realBalanceInput.toDoubleOrNull() != null,
        )
        if (state.saveSucceeded) {
            VerticalSpacer(SpacingSize.XS)
            AppText(
                text = stringResource(R.string.total_amount_save_success),
                style = MaterialTheme.typography.labelMedium,
                color = incomeColor(),
            )
        }
        LaunchedEffect(state.saveSucceeded) {
            if (state.saveSucceeded) {
                delay(SAVE_SUCCESS_MESSAGE_MS)
                onDismissSaveResult()
            }
        }
    }
}

private const val SAVE_SUCCESS_MESSAGE_MS = 2_000L

@Composable
private fun DifferenceCard(state: TotalAmountState) {
    val currencyFormat = LocalCurrencyFormat.current
    val difference = state.difference ?: return
    val color =
        when {
            kotlin.math.abs(difference) < 0.005 -> MaterialTheme.colorScheme.onSurfaceVariant
            difference > 0 -> incomeColor()
            else -> expenseColor()
        }
    val text =
        when {
            kotlin.math.abs(difference) < 0.005 -> stringResource(R.string.home_real_balance_matches)
            difference > 0 -> stringResource(R.string.home_real_balance_higher, formatAmount(difference, currencyFormat))
            else -> stringResource(R.string.home_real_balance_lower, formatAmount(-difference, currencyFormat))
        }
    AppText(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun StatisticsSection(state: TotalAmountState) {
    val currencyFormat = LocalCurrencyFormat.current
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    AppCardSectionHeader(title = stringResource(R.string.total_amount_statistics_title))
    VerticalSpacer(SpacingSize.XS)

    state.history.firstOrNull()?.let { latest ->
        AppText(
            text = stringResource(R.string.total_amount_last_updated, dateFormat.format(Date(latest.createdAt))),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    AppText(
        text = stringResource(R.string.total_amount_entries_count, state.history.size),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    state.averageHistoricalDifference?.let { avg ->
        AppText(
            text = stringResource(R.string.total_amount_average_difference, formatAmount(avg, currencyFormat)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    VerticalSpacer(SpacingSize.SM)
    state.historyPreview.forEach { entry ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AppText(
                text = dateFormat.format(Date(entry.createdAt)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MoneyText(
                formattedAmount = formatAmount(entry.amount, currencyFormat),
                style = MaterialTheme.typography.labelSmall,
            )
        }
        VerticalSpacer(SpacingSize.XXS)
    }
}
