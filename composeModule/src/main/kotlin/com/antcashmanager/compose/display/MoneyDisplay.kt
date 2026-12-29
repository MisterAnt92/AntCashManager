package com.antcashmanager.compose.display

import android.content.res.Configuration
import com.antcashmanager.compose.foundation.AppText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.compose.theme.ExpenseRed
import com.antcashmanager.compose.theme.IncomeGreen
import com.antcashmanager.compose.theme.expenseColor
import com.antcashmanager.compose.theme.incomeColor

/**
 * Reusable composable for displaying a pre-formatted monetary amount with customizable styling.
 *
 * @param formattedAmount The amount already formatted (and masked, if needed) by the caller
 * @param modifier Modifier for the Text composable
 * @param style TextStyle for customization (font, size, etc.)
 * @param color Color override for the text
 * @param fontWeight Font weight override
 * @param fontSize Font size override in sp
 */
@Composable
fun MoneyText(
    formattedAmount: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    fontSize: Int? = null,
    maxLines: Int = 1,
) {
    val finalStyle =
        style.let {
            var updated = it
            if (fontWeight != null) {
                updated = updated.copy(fontWeight = fontWeight)
            }
            if (fontSize != null) {
                updated = updated.copy(fontSize = fontSize.sp)
            }
            updated
        }

    AppText(
        text = formattedAmount,
        modifier = modifier,
        style = finalStyle,
        color = color,
        maxLines = maxLines,
    )
}

/**
 * Specialized MoneyText for displaying balance values.
 * Automatically colors positive amounts in green and negative in red.
 *
 * @param formattedAmount The balance already formatted (and masked, if needed) by the caller
 * @param isNegative Whether the underlying balance is negative (drives the color)
 * @param modifier Modifier for styling
 * @param style TextStyle for the text
 * @param fontWeight Font weight (default: Bold)
 * @param fontSize Font size in sp (default: 24)
 */
@Composable
fun BalanceText(
    formattedAmount: String,
    isNegative: Boolean,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    fontWeight: FontWeight = FontWeight.Bold,
    fontSize: Int = 24,
    positiveColor: Color = IncomeGreen,
    negativeColor: Color = ExpenseRed,
) {
    val color = if (isNegative) negativeColor else positiveColor

    MoneyText(
        formattedAmount = formattedAmount,
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
        fontSize = fontSize,
    )
}

/**
 * Specialized MoneyText for displaying transaction amounts with +/- sign.
 * Automatically colors based on the sign (+ green, - red).
 *
 * @param formattedAmount The transaction amount already formatted (with sign, and masked if needed)
 * @param isNegative Whether the underlying amount is negative (drives the color)
 * @param modifier Modifier for styling
 * @param style TextStyle for the text
 * @param fontWeight Font weight (default: ExtraBold)
 * @param fontSize Font size in sp (default: 14)
 */
@Composable
fun TransactionAmountText(
    formattedAmount: String,
    isNegative: Boolean,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelMedium,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    fontSize: Int = 14,
) {
    val color = if (isNegative) expenseColor() else incomeColor()

    MoneyText(
        formattedAmount = formattedAmount,
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
        fontSize = fontSize,
    )
}

/**
 * Compact MoneyText for inline display (e.g., in lists, summaries).
 * Uses smaller font size and no special styling.
 *
 * @param formattedAmount The amount already formatted by the caller
 * @param modifier Modifier for styling
 * @param fontWeight Font weight (default: SemiBold)
 * @param fontSize Font size in sp (default: 12)
 */
@Composable
fun CompactMoneyText(
    formattedAmount: String,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.SemiBold,
    fontSize: Int = 12,
) {
    MoneyText(
        formattedAmount = formattedAmount,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = fontWeight,
        fontSize = fontSize,
    )
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "MoneyText - Positive")
@Composable
private fun MoneyTextPositivePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        MoneyText(
            formattedAmount = "€1.234,56",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true, name = "MoneyText - Negative")
@Composable
private fun MoneyTextNegativePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        MoneyText(
            formattedAmount = "-€1.234,56",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true, name = "BalanceText - Positive")
@Composable
private fun BalanceTextPositivePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceText(formattedAmount = "€5.432,10", isNegative = false)
    }
}

@Preview(showBackground = true, name = "BalanceText - Negative")
@Composable
private fun BalanceTextNegativePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        BalanceText(formattedAmount = "-€500,00", isNegative = true)
    }
}

@Preview(showBackground = true, name = "TransactionAmountText - Income")
@Composable
private fun TransactionAmountTextIncomePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionAmountText(formattedAmount = "+€2.500,00", isNegative = false)
    }
}

@Preview(showBackground = true, name = "TransactionAmountText - Expense")
@Composable
private fun TransactionAmountTextExpensePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionAmountText(formattedAmount = "-€85,50", isNegative = true)
    }
}

@Preview(showBackground = true, name = "CompactMoneyText")
@Composable
private fun CompactMoneyTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CompactMoneyText(formattedAmount = "€12.345,67")
    }
}

@Preview(
    showBackground = true,
    name = "All MoneyText Variants - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun AllMoneyTextPreviewDark() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppText("MoneyText (Positive):")
            MoneyText(formattedAmount = "€1.234,56")

            AppText("MoneyText (Negative):")
            MoneyText(formattedAmount = "-€1.234,56")

            AppText("BalanceText:")
            BalanceText(formattedAmount = "€5.432,10", isNegative = false)

            AppText("TransactionAmountText:")
            TransactionAmountText(formattedAmount = "+€2.500,00", isNegative = false)

            AppText("CompactMoneyText:")
            CompactMoneyText(formattedAmount = "€12.345,67")
        }
    }
}

@Preview(name = "MoneyDisplay - Accessibility", showBackground = true, fontScale = 1.5f)
@Composable
private fun MoneyDisplayPreviewAccessibility() {
    MoneyTextPositivePreview()
}
