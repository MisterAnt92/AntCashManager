package com.antcashmanager.android.ui.screen.home.view

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antcashmanager.android.R
import com.antcashmanager.compose.motion.AnimatedCard
import com.antcashmanager.compose.motion.FadeInOnAppear
import com.antcashmanager.compose.surfaces.EqualHeightRow
import com.antcashmanager.compose.surfaces.equalHeightCell
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.display.CompactMoneyText
import com.antcashmanager.compose.display.MoneyText
import com.antcashmanager.android.util.formatMoneyDisplay
import com.antcashmanager.android.ui.screen.charts.TrendDirection
import com.antcashmanager.android.ui.screen.home.HomeConstant
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.compose.theme.expenseColor
import com.antcashmanager.compose.theme.incomeColor
import kotlin.math.abs

@Composable
fun IncomeExpenseRow(
    totalIncome: Double,
    totalExpense: Double,
    modifier: Modifier = Modifier,
    incomeDeltaPercent: Double? = null,
    expenseDeltaPercent: Double? = null,
    incomeAbsoluteDelta: Double? = null,
    expenseAbsoluteDelta: Double? = null,
) {
    FadeInOnAppear(durationMillis = HomeConstant.ROW_FADE_IN_MS) {
        EqualHeightRow(modifier = modifier) {
            // Income Card
            AnimatedCard(
                modifier = equalHeightCell(),
                backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingSize.MD.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppText(
                            text = stringResource(R.string.home_income),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                        if (incomeDeltaPercent != null) {
                            TrendBadge(
                                deltaPercent = incomeDeltaPercent,
                                absoluteDelta = incomeAbsoluteDelta,
                                baseColor = incomeColor(),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    CompactMoneyText(
                        formattedAmount = formatMoneyDisplay(totalIncome),
                        fontSize = 20,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Expense Card
            AnimatedCard(
                modifier = equalHeightCell(),
                backgroundColor = MaterialTheme.colorScheme.errorContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingSize.MD.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppText(
                            text = stringResource(R.string.home_expenses),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                        if (expenseDeltaPercent != null) {
                            TrendBadge(
                                deltaPercent = expenseDeltaPercent,
                                absoluteDelta = expenseAbsoluteDelta,
                                baseColor = expenseColor(),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    CompactMoneyText(
                        formattedAmount = formatMoneyDisplay(totalExpense),
                        fontSize = 20,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendBadge(
    deltaPercent: Double,
    baseColor: Color,
    absoluteDelta: Double? = null,
) {
    val trend = when {
        deltaPercent > 5.0  -> TrendDirection.UP
        deltaPercent < -5.0 -> TrendDirection.DOWN
        else                -> TrendDirection.NEUTRAL
    }
    val icon = when (trend) {
        TrendDirection.UP      -> Icons.AutoMirrored.Filled.TrendingUp
        TrendDirection.DOWN    -> Icons.AutoMirrored.Filled.TrendingDown
        TrendDirection.NEUTRAL -> Icons.AutoMirrored.Filled.TrendingFlat
    }
    val sign = if (deltaPercent >= 0) "+" else ""
    val description = when (trend) {
        TrendDirection.UP      -> stringResource(R.string.trend_badge_increased, sign, abs(deltaPercent))
        TrendDirection.DOWN    -> stringResource(R.string.trend_badge_decreased, sign, abs(deltaPercent))
        TrendDirection.NEUTRAL -> stringResource(R.string.trend_badge_stable, sign, abs(deltaPercent))
    }
    Column(
        modifier = Modifier
            .animateContentSize()
            .background(color = baseColor.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = baseColor,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "$sign${"%.0f".format(abs(deltaPercent))}%",
                color = baseColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (absoluteDelta != null) {
            MoneyText(
                formattedAmount = formatMoneyDisplay(abs(absoluteDelta)),
                fontSize = 9,
                fontWeight = FontWeight.Medium,
                color = baseColor,
            )
        }
    }
}

@Preview(showBackground = true, name = "Income Expense Row - Light")
@Composable
private fun IncomeExpenseRowLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        IncomeExpenseRow(
            totalIncome = 2500.0,
            totalExpense = 205.5,
        )
    }
}

@Preview(showBackground = true, name = "Income Expense Row - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun IncomeExpenseRowDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        IncomeExpenseRow(
            totalIncome = 2500.0,
            totalExpense = 205.5,
        )
    }
}
