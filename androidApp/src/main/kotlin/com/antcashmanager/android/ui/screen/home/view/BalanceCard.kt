package com.antcashmanager.android.ui.screen.home.view

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.compose.motion.AnimatedCard
import com.antcashmanager.compose.motion.FadeInOnAppear
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.display.BalanceText
import com.antcashmanager.compose.display.MoneyText
import com.antcashmanager.android.ui.mapper.icon
import com.antcashmanager.android.ui.mapper.labelRes
import com.antcashmanager.android.ui.screen.home.HomeConstant
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.compose.theme.expenseColor
import com.antcashmanager.compose.theme.incomeColor
import com.antcashmanager.android.ui.theme.ThemeConstants
import com.antcashmanager.compose.locals.LocalAmountsMasked
import com.antcashmanager.compose.locals.LocalCurrencyFormat
import com.antcashmanager.android.util.formatAmount
import com.antcashmanager.android.util.formatMoneyDisplay
import com.antcashmanager.android.util.maskDigits
import com.antcashmanager.domain.model.PaymentType
import java.util.Locale

@Composable
fun BalanceCard(
    balance: Double,
    modifier: Modifier = Modifier,
    showPaymentTypeBreakdown: Boolean = false,
    balanceByPaymentType: List<Pair<PaymentType, Double>> = emptyList(),
    reduceMotion: Boolean = false,
    transactionCount: Int = 0,
    dailyAverageExpense: Double = 0.0,
    showRealBalance: Boolean = false,
    realBalance: Double? = null,
    onClick: (() -> Unit)? = null,
) {
    val balanceStateColor by animateColorAsState(
        targetValue = if (balance >= 0) incomeColor() else expenseColor(),
        animationSpec = tween(HomeConstant.BALANCE_COLOR_ANIM_MS),
        label = "balance_color",
    )
    val balanceStateContainerColor by animateColorAsState(
        targetValue =
            if (balance >= 0) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(
                    alpha = ThemeConstants.BALANCE_STATUS_POSITIVE_CONTAINER_ALPHA,
                )
            } else {
                MaterialTheme.colorScheme.errorContainer.copy(
                    alpha = ThemeConstants.BALANCE_STATUS_NEGATIVE_CONTAINER_ALPHA,
                )
            },
        animationSpec = tween(HomeConstant.BALANCE_COLOR_ANIM_MS),
        label = "balance_state_container_color",
    )

    FadeInOnAppear(durationMillis = HomeConstant.BALANCE_COLOR_ANIM_MS) {
        AnimatedCard(
            modifier =
                modifier
                    .fillMaxWidth()
                    .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m },
            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
        ) {
            val balanceStatusText =
                if (balance >= 0) {
                    stringResource(R.string.home_balance_positive)
                } else {
                    stringResource(R.string.home_balance_negative)
                }
            val formattedBalance =
                formatAmount(balance, LocalCurrencyFormat.current).let {
                    if (LocalAmountsMasked.current) maskDigits(it) else it
                }
            val balanceSummaryDescription =
                stringResource(
                    R.string.home_balance_summary_cd,
                    stringResource(R.string.home_total_balance),
                    formattedBalance,
                    balanceStatusText,
                )

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier =
                        Modifier.semantics(mergeDescendants = true) {
                            contentDescription = balanceSummaryDescription
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Title
                    AppText(
                        text = stringResource(R.string.home_total_balance),
                        style = MaterialTheme.typography.labelLarge,
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                alpha = ThemeConstants.HIGH_EMPHASIS_TEXT_ALPHA,
                            ),
                        fontWeight = FontWeight.SemiBold,
                    )
                    VerticalSpacer(SpacingSize.SM)
                    BalanceText(
                        formattedAmount = formatMoneyDisplay(balance, masked = LocalAmountsMasked.current),
                        isNegative = balance < 0,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        fontSize = 32,
                        positiveColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        negativeColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        AppText(
                            text = balanceStatusText,
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(balanceStateContainerColor)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = balanceStateColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Stats row: transaction count + daily average (only when data is present)
                if (transactionCount > 0) {
                    VerticalSpacer(SpacingSize.ML)
                    StatsRow(
                        transactionCount = transactionCount,
                        dailyAverageExpense = dailyAverageExpense,
                    )
                }

                if (showRealBalance) {
                    VerticalSpacer(SpacingSize.SM)
                    RealBalanceRow(balance = balance, realBalance = realBalance)
                }

                // Payment Type Breakdown (lo Spacer sopra vive qui dentro: altrimenti
                // occuperebbe 20dp anche quando la ripartizione è nascosta/vuota, che è
                // il caso di default per ogni installazione nuova).
                AnimatedVisibility(
                    visible = showPaymentTypeBreakdown && balanceByPaymentType.isNotEmpty(),
                    enter =
                        if (reduceMotion) {
                            EnterTransition.None
                        } else {
                            fadeIn(animationSpec = tween(HomeConstant.BALANCE_BREAKDOWN_ANIM_MS)) + expandVertically()
                        },
                    exit =
                        if (reduceMotion) {
                            ExitTransition.None
                        } else {
                            fadeOut(animationSpec = tween(HomeConstant.BALANCE_BREAKDOWN_ANIM_MS)) + shrinkVertically()
                        },
                ) {
                    Column {
                        VerticalSpacer(SpacingSize.ML)
                        PaymentTypeBreakdown(
                            balanceByPaymentType = balanceByPaymentType,
                            reduceMotion = reduceMotion,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentTypeBreakdown(
    balanceByPaymentType: List<Pair<PaymentType, Double>>,
    reduceMotion: Boolean,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppText(
            text = stringResource(R.string.payment_breakdown_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium,
        )
        VerticalSpacer(SpacingSize.XS)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            balanceByPaymentType.forEach { (paymentType, amount) ->
                FadeInOnAppear(
                    durationMillis = if (reduceMotion) 0 else HomeConstant.BREAKDOWN_ITEM_FADE_MS,
                ) {
                    PaymentTypeItem(
                        paymentType = paymentType,
                        amount = amount,
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentTypeItem(
    paymentType: PaymentType,
    amount: Double,
) {
    val paymentTypeName = stringResource(paymentType.labelRes())
    val contentDesc =
        stringResource(
            R.string.payment_breakdown_item_desc,
            paymentTypeName,
            amount,
        )

    Card(
        modifier =
            Modifier.semantics {
                contentDescription = contentDesc
                role = Role.Button
            },
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            ),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .wrapContentWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = paymentType.icon(),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.onSurface,
            )
            VerticalSpacer(SpacingSize.XXS)
            AppText(
                text = paymentTypeName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            VerticalSpacer(SpacingSize.XXXS)
            MoneyText(
                formattedAmount = formatMoneyDisplay(amount),
                fontSize = 15,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun StatsRow(
    transactionCount: Int,
    dailyAverageExpense: Double,
) {
    val currencyFormat = LocalCurrencyFormat.current
    val dailyFormatted = formatAmount(dailyAverageExpense, currencyFormat)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
    ) {
        StatChip(
            icon = Icons.Outlined.Receipt,
            text = stringResource(R.string.home_balance_stats_transactions, transactionCount),
        )
        StatChip(
            icon = Icons.Outlined.CalendarMonth,
            text = stringResource(R.string.home_balance_stats_daily_avg, dailyFormatted),
        )
    }
}

@Composable
private fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
        )
        Spacer(modifier = Modifier.width(4.dp))
        AppText(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
        )
    }
}

@Composable
private fun RealBalanceRow(
    balance: Double,
    realBalance: Double?,
) {
    if (realBalance == null) {
        StatChip(
            icon = Icons.Outlined.AccountBalanceWallet,
            text = stringResource(R.string.home_real_balance_cta),
        )
        return
    }
    val difference = realBalance - balance
    val currencyFormat = LocalCurrencyFormat.current
    val realBalanceFormatted =
        formatAmount(realBalance, currencyFormat).let {
            if (LocalAmountsMasked.current) maskDigits(it) else it
        }
    val differenceText =
        when {
            kotlin.math.abs(difference) < HomeConstant.REAL_BALANCE_DIFFERENCE_EPSILON ->
                stringResource(R.string.home_real_balance_matches)
            difference > 0 -> stringResource(R.string.home_real_balance_higher, formatAmount(difference, currencyFormat))
            else -> stringResource(R.string.home_real_balance_lower, formatAmount(-difference, currencyFormat))
        }
    val differenceColor =
        when {
            kotlin.math.abs(difference) < HomeConstant.REAL_BALANCE_DIFFERENCE_EPSILON ->
                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f)
            difference > 0 -> incomeColor()
            else -> expenseColor()
        }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.AccountBalanceWallet,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
            )
            Spacer(modifier = Modifier.width(4.dp))
            AppText(
                text = stringResource(R.string.home_real_balance_label, realBalanceFormatted),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
            )
        }
        VerticalSpacer(SpacingSize.XXXS)
        AppText(
            text = differenceText,
            style = MaterialTheme.typography.labelSmall,
            color = differenceColor,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - Positive")
@Composable
private fun BalanceCardPositivePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(balance = 2294.50)
    }
}

@Preview(showBackground = true, name = "Balance Card - Negative")
@Composable
private fun BalanceCardNegativePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(balance = -150.25)
    }
}

@Preview(showBackground = true, name = "Balance Card - Zero")
@Composable
private fun BalanceCardZeroPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(balance = 0.0)
    }
}

@Preview(showBackground = true, name = "Balance Card - With Breakdown (3 Types)")
@Composable
private fun BalanceCardWithBreakdownPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 3500.75,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.ELECTRONIC to 2000.50,
                    PaymentType.CASH to 1200.25,
                    PaymentType.MEAL_VOUCHERS to 300.0,
                ),
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - With Breakdown (1 Type)")
@Composable
private fun BalanceCardWithBreakdownOneTypePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 1500.00,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.ELECTRONIC to 1500.0,
                ),
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - With Breakdown (Cash Only)")
@Composable
private fun BalanceCardWithBreakdownCashOnlyPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 850.50,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.CASH to 850.50,
                ),
        )
    }
}

@Preview(
    showBackground = true,
    name = "Balance Card - Dark Theme with Breakdown",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun BalanceCardDarkWithBreakdownPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        BalanceCard(
            balance = 2500.75,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.ELECTRONIC to 1800.50,
                    PaymentType.CASH to 700.25,
                ),
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - Reduce Motion")
@Composable
private fun BalanceCardReduceMotionPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 1250.00,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.ELECTRONIC to 1000.0,
                    PaymentType.MEAL_VOUCHERS to 250.0,
                ),
            reduceMotion = true,
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - Breakdown Hidden (Empty)")
@Composable
private fun BalanceCardBreakdownHiddenPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 500.00,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType = emptyList(),
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - With Long Labels Test")
@Composable
private fun BalanceCardLongLabelsPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 4500.00,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.ELECTRONIC to 2500.0,
                    PaymentType.CASH to 1500.0,
                    PaymentType.MEAL_VOUCHERS to 500.0,
                ),
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - Large Amounts Test")
@Composable
private fun BalanceCardLargeAmountsPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 125450.75,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.ELECTRONIC to 99999.99,
                    PaymentType.CASH to 12345.50,
                    PaymentType.MEAL_VOUCHERS to 13105.26,
                ),
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - Two Types Only")
@Composable
private fun BalanceCardTwoTypesPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 5500.00,
            showPaymentTypeBreakdown = true,
            balanceByPaymentType =
                listOf(
                    PaymentType.ELECTRONIC to 3500.0,
                    PaymentType.MEAL_VOUCHERS to 2000.0,
                ),
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - Real Balance Set")
@Composable
private fun BalanceCardRealBalanceSetPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 2294.50,
            transactionCount = 12,
            dailyAverageExpense = 18.40,
            showRealBalance = true,
            realBalance = 2250.00,
            onClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Balance Card - Real Balance Not Set")
@Composable
private fun BalanceCardRealBalanceNotSetPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceCard(
            balance = 2294.50,
            showRealBalance = true,
            realBalance = null,
            onClick = {},
        )
    }
}
