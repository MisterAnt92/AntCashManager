package com.antcashmanager.android.ui.screen.charts.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.card.EqualHeightRow
import com.antcashmanager.android.ui.components.card.equalHeightCell
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.charts.ChartDetailsData
import com.antcashmanager.android.ui.screen.charts.TrendDirection
import com.antcashmanager.android.ui.screen.charts.TransactionSummary
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.android.ui.theme.ExpenseRed
import com.antcashmanager.android.ui.theme.IncomeGreen
import com.antcashmanager.android.util.LocalAmountsMasked
import com.antcashmanager.android.util.LocalCurrencyFormat
import com.antcashmanager.domain.model.CurrencyFormat
import com.antcashmanager.android.util.formatAmount
import com.antcashmanager.android.util.formatAmountWithSign
import com.antcashmanager.android.util.maskDigits
import com.antcashmanager.android.util.translateCategory
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Bottom sheet di dettaglio per una categoria (o metodo di pagamento) selezionata nei grafici.
 *
 * Layout: intestazione con quota del totale, griglia 2×2 di metriche, lista delle ultime transazioni.
 * Tutti i valori arrivano già calcolati da [ChartDetailsData].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChartsDetailsBottomSheet(
    chartDetails: ChartDetailsData?,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(),
    modifier: Modifier = Modifier,
) {
    if (chartDetails == null) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { BottomSheetDefaults.windowInsets },
        modifier = modifier,
    ) {
        ChartsDetailsContent(details = chartDetails, onDismiss = onDismiss)
    }
}

@Composable
private fun ChartsDetailsContent(
    details: ChartDetailsData,
    onDismiss: () -> Unit,
) {
    val fmt = LocalCurrencyFormat.current
    val masked = LocalAmountsMasked.current
    val name = translateCategory(details.categoryName)
    val accent = Color(details.colorHex)

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
    ) {
        SheetHeader(onDismiss = onDismiss)

        HeroSection(
            name = name,
            accent = accent,
            percentage = details.percentage,
            amountText = maskIf(formatAmount(details.amount, fmt), masked),
        )

        VerticalSpacer(SpacingSize.MD)

        EqualHeightRow {
            MetricTile(
                label = stringResource(R.string.chart_details_transactions),
                value = details.transactionCount.toString(),
                modifier = equalHeightCell(),
            )
            MetricTile(
                label = stringResource(R.string.chart_details_average),
                value = maskIf(formatAmount(details.averageAmount, fmt), masked),
                modifier = equalHeightCell(),
            )
        }
        VerticalSpacer(SpacingSize.SM)
        EqualHeightRow {
            LargestTile(
                largest = details.largestTransaction,
                fmt = fmt,
                masked = masked,
                modifier = equalHeightCell(),
            )
            TrendTile(
                trend = details.trend,
                deltaPercent = details.trendDeltaPercent,
                modifier = equalHeightCell(),
            )
        }

        VerticalSpacer(SpacingSize.LG)

        RecentTransactions(
            transactions = details.recentTransactions,
            fmt = fmt,
            masked = masked,
        )
    }
}

@Composable
private fun SheetHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppText(
            text = stringResource(R.string.chart_details_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.common_close),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun HeroSection(
    name: String,
    accent: Color,
    percentage: Int,
    amountText: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier =
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(accent),
            )
            Spacer(Modifier.size(8.dp))
            AppText(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        VerticalSpacer(SpacingSize.XXS)
        AppText(
            text = amountText,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        VerticalSpacer(SpacingSize.XS)
        ShareBar(fraction = percentage / 100f, color = accent)
        VerticalSpacer(SpacingSize.XXXS)
        AppText(
            text = stringResource(R.string.chart_details_percentage, percentage),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ShareBar(
    fraction: Float,
    color: Color,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color),
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            AppText(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            VerticalSpacer(SpacingSize.XXXS)
            AppText(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (supporting != null) {
                AppText(
                    text = supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LargestTile(
    largest: TransactionSummary?,
    fmt: CurrencyFormat,
    masked: Boolean,
    modifier: Modifier = Modifier,
) {
    MetricTile(
        label = stringResource(R.string.chart_details_largest),
        value = largest?.let { maskedAmount(it.amount, fmt, masked) } ?: EMPTY_VALUE,
        supporting = largest?.title,
        modifier = modifier,
    )
}

@Composable
private fun TrendTile(
    trend: TrendDirection,
    deltaPercent: Double?,
    modifier: Modifier = Modifier,
) {
    val supporting =
        if (deltaPercent == null) {
            stringResource(R.string.chart_details_trend_no_previous)
        } else {
            stringResource(R.string.chart_details_trend_vs_previous)
        }
    val value =
        if (deltaPercent == null) {
            EMPTY_VALUE
        } else {
            "${trend.symbol} ${"%+.0f".format(deltaPercent)}%"
        }
    MetricTile(
        label = stringResource(R.string.chart_details_trend),
        value = value,
        supporting = supporting,
        modifier = modifier,
    )
}

@Composable
private fun RecentTransactions(
    transactions: List<TransactionSummary>,
    fmt: CurrencyFormat,
    masked: Boolean,
) {
    AppText(
        text = stringResource(R.string.chart_details_recent_title),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
    )
    VerticalSpacer(SpacingSize.XS)
    if (transactions.isEmpty()) {
        AppText(
            text = stringResource(R.string.chart_details_no_transactions),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.getDefault()) }
    transactions.forEach { tx ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                AppText(
                    text = tx.title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AppText(
                    text = dateFormat.format(tx.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.size(12.dp))
            AppText(
                text = maskIf(formatAmountWithSign(tx.amount, fmt, !tx.isExpense), masked),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (tx.isExpense) ExpenseRed else IncomeGreen,
            )
        }
    }
}

private fun maskIf(text: String, masked: Boolean): String = if (masked) maskDigits(text) else text

private fun maskedAmount(amount: Double, fmt: CurrencyFormat, masked: Boolean): String =
    maskIf(formatAmount(amount, fmt), masked)

private const val EMPTY_VALUE = "—"

@Preview(name = "Dettagli grafico - Light", showBackground = true)
@Composable
private fun ChartsDetailsContentPreviewLight() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsDetailsContent(previewDetails(), onDismiss = {})
    }
}

@Preview(name = "Dettagli grafico - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ChartsDetailsContentPreviewDark() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsDetailsContent(previewDetails(), onDismiss = {})
    }
}

@Preview(name = "Dettagli grafico - FontScale 2x", showBackground = true, fontScale = 2.0f)
@Composable
private fun ChartsDetailsContentPreviewLargeFont() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsDetailsContent(previewDetails(), onDismiss = {})
    }
}

private fun previewDetails() =
    ChartDetailsData(
        categoryName = "Food",
        amount = 356.21,
        percentage = 41,
        colorHex = 0xFFE57373,
        transactionCount = 7,
        averageAmount = 50.89,
        trend = TrendDirection.UP,
        trendDeltaPercent = 12.4,
        largestTransaction = TransactionSummary("Supermercato", 120.0, 0L, isExpense = true),
        recentTransactions =
            listOf(
                TransactionSummary("Supermercato", 120.0, 0L, isExpense = true),
                TransactionSummary("Pizzeria", 32.5, 0L, isExpense = true),
            ),
    )
