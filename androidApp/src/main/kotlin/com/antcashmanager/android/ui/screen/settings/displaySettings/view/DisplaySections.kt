package com.antcashmanager.android.ui.screen.settings.displaySettings.view

import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.compose.surfaces.AppCard
import com.antcashmanager.compose.surfaces.AppCardSectionHeader
import com.antcashmanager.compose.foundation.AppDivider
import com.antcashmanager.compose.foundation.AppSlider
import com.antcashmanager.compose.foundation.AppSwitch
import com.antcashmanager.compose.foundation.HorizontalSpacer
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.android.util.formatAmount
import com.antcashmanager.domain.model.CurrencyFormat
import com.antcashmanager.domain.model.TransactionDisplayType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun separatorLabel(
    value: String,
    isThou: Boolean,
): String {
    val comma = stringResource(R.string.settings_separator_comma)
    val period = stringResource(R.string.settings_separator_period)
    val space = stringResource(R.string.settings_separator_space)
    val none = stringResource(R.string.settings_separator_none)

    return when (value) {
        "," -> comma
        "." -> period
        " " -> space
        "" -> none
        else -> value
    }
}

@Composable
internal fun FormattingSection(
    currencySymbol: String,
    decimalDigits: Int,
    decimalSeparator: String,
    thousandsSeparator: String,
    onShowCurrencyDialog: () -> Unit,
    onShowDecimalDigitsDialog: () -> Unit,
    onShowDecimalSeparatorDialog: () -> Unit,
    onShowThousandsSeparatorDialog: () -> Unit,
    dateFormat: String,
    onShowDateFormatDialog: () -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_section_formatting))
    VerticalSpacer(SpacingSize.XS)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(
            title = stringResource(R.string.settings_currency_symbol),
            subtitle =
                CurrencyFormat.SUPPORTED_CURRENCIES.find { it.first == currencySymbol }?.second
                    ?: currencySymbol,
            leadingIcon = Icons.Default.MonetizationOn,
            onClick = onShowCurrencyDialog,
        )

        AppCard(
            title = stringResource(R.string.settings_decimal_digits),
            subtitle = stringResource(R.string.settings_decimal_digits_subtitle, decimalDigits),
            leadingIcon = Icons.Default.Exposure,
            onClick = onShowDecimalDigitsDialog,
        )

        AppCard(
            title = stringResource(R.string.settings_decimal_separator),
            subtitle = separatorLabel(decimalSeparator, isThou = false),
            leadingIcon = Icons.Default.TextFields,
            onClick = onShowDecimalSeparatorDialog,
        )

        AppCard(
            title = stringResource(R.string.settings_thousands_separator),
            subtitle = separatorLabel(thousandsSeparator, isThou = true),
            leadingIcon = Icons.Default.MoreHoriz,
            onClick = onShowThousandsSeparatorDialog,
        )
    }

    VerticalSpacer(SpacingSize.XS)

    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
    ) {
        AppText(
            text = stringResource(R.string.settings_format_preview),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )

        AppText(
            text =
                formatAmount(
                    1234567.89,
                    CurrencyFormat(
                        currencySymbol = currencySymbol,
                        decimalDigits = decimalDigits,
                        decimalSeparator = decimalSeparator,
                        thousandsSeparator = thousandsSeparator,
                    ),
                ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    VerticalSpacer(SpacingSize.SM)

    val currentDateExample =
        remember(dateFormat) {
            runCatching {
                val formatter = SimpleDateFormat(dateFormat, Locale.getDefault())
                formatter.format(Date())
            }.getOrElse { dateFormat }
        }

    AppCard(
        title = stringResource(R.string.settings_date_format),
        subtitle = stringResource(R.string.settings_date_format_subtitle, currentDateExample),
        leadingIcon = Icons.Default.CalendarMonth,
        onClick = onShowDateFormatDialog,
    )
}

@Composable
internal fun PaymentTypeSection(
    currencySymbol: String,
    decimalDigits: Int,
    decimalSeparator: String,
    thousandsSeparator: String,
    mealVoucherValue: Double,
    onShowMealVoucherDialog: () -> Unit,
    defaultPaymentType: String,
    onShowPaymentTypeDialog: () -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_payment_type_section))
    VerticalSpacer(SpacingSize.XS)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(
            title = stringResource(R.string.settings_meal_voucher_value),
            subtitle =
                stringResource(
                    R.string.settings_meal_voucher_value_subtitle,
                    formatAmount(
                        mealVoucherValue,
                        CurrencyFormat(
                            currencySymbol = currencySymbol,
                            decimalDigits = decimalDigits,
                            decimalSeparator = decimalSeparator,
                            thousandsSeparator = thousandsSeparator,
                        ),
                    ),
                ),
            leadingIcon = Icons.Default.Payment,
            onClick = onShowMealVoucherDialog,
        )

        val paymentTypeLabel =
            when (defaultPaymentType) {
                "CASH" -> stringResource(R.string.payment_type_cash)
                "MEAL_VOUCHERS" -> stringResource(R.string.payment_type_meal_vouchers)
                else -> stringResource(R.string.payment_type_electronic)
            }

        val paymentTypeIcon =
            when (defaultPaymentType) {
                "CASH" -> Icons.Default.MonetizationOn
                "MEAL_VOUCHERS" -> Icons.Default.Restaurant
                else -> Icons.Default.CreditCard
            }

        AppCard(
            title = stringResource(R.string.settings_default_payment_type),
            subtitle = stringResource(R.string.settings_default_payment_type_desc),
            leadingIcon = Icons.Default.Payment,
            onClick = onShowPaymentTypeDialog,
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = paymentTypeIcon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AppText(
                        text = paymentTypeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    }
}

@Composable
internal fun ChartsDisplaySection(
    showChartsSection: Boolean,
    onShowChartsSectionChanged: (Boolean) -> Unit,
    chartsZoomEnabled: Boolean,
    onChartsZoomEnabledChanged: (Boolean) -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.common_charts))
    VerticalSpacer(SpacingSize.XS)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(
            title = stringResource(R.string.settings_show_charts_section),
            subtitle =
                if (showChartsSection) {
                    stringResource(R.string.settings_show_charts_section_visible)
                } else {
                    stringResource(
                        R.string.settings_show_charts_section_hidden,
                    )
                },
            leadingIcon = Icons.Default.BarChart,
            trailingContent = {
                Switch(checked = showChartsSection, onCheckedChange = onShowChartsSectionChanged)
            },
            onClick = { onShowChartsSectionChanged(!showChartsSection) },
        )

        AppCard(
            title = stringResource(R.string.settings_charts_zoom),
            subtitle = stringResource(R.string.settings_charts_zoom_desc),
            leadingIcon = Icons.Default.Visibility,
            trailingContent = {
                Switch(checked = chartsZoomEnabled, onCheckedChange = onChartsZoomEnabledChanged)
            },
            onClick = { onChartsZoomEnabledChanged(!chartsZoomEnabled) },
        )
    }
}

@Composable
internal fun HomeDisplaySection(
    showPaymentTypeBreakdown: Boolean,
    onShowPaymentTypeBreakdownChanged: (Boolean) -> Unit,
    showQuickInsightsCard: Boolean,
    onShowQuickInsightsCardChanged: (Boolean) -> Unit,
    showRealBalanceCard: Boolean,
    onShowRealBalanceCardChanged: (Boolean) -> Unit,
    transactionDisplayType: TransactionDisplayType,
    onShowTransactionDisplayDialog: () -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.common_home))
    VerticalSpacer(SpacingSize.XS)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(
            title = stringResource(R.string.settings_show_payment_breakdown),
            subtitle = stringResource(R.string.settings_show_payment_breakdown_desc),
            leadingIcon = Icons.Default.Payment,
            trailingContent = {
                AppSwitch(
                    checked = showPaymentTypeBreakdown,
                    onCheckedChange = onShowPaymentTypeBreakdownChanged,
                )
            },
            onClick = { onShowPaymentTypeBreakdownChanged(!showPaymentTypeBreakdown) },
        )

        AppCard(
            title = stringResource(R.string.settings_show_quick_insights_card),
            subtitle = stringResource(R.string.settings_show_quick_insights_card_desc),
            leadingIcon = Icons.Default.TipsAndUpdates,
            trailingContent = {
                AppSwitch(
                    checked = showQuickInsightsCard,
                    onCheckedChange = onShowQuickInsightsCardChanged,
                )
            },
            onClick = { onShowQuickInsightsCardChanged(!showQuickInsightsCard) },
        )

        AppCard(
            title = stringResource(R.string.settings_show_real_balance_card),
            subtitle = stringResource(R.string.settings_show_real_balance_card_desc),
            leadingIcon = Icons.Default.AccountBalanceWallet,
            trailingContent = {
                AppSwitch(
                    checked = showRealBalanceCard,
                    onCheckedChange = onShowRealBalanceCardChanged,
                )
            },
            onClick = { onShowRealBalanceCardChanged(!showRealBalanceCard) },
        )

        AppCard(
            title = stringResource(R.string.settings_transaction_display_home),
            subtitle = stringResource(R.string.settings_transaction_display_desc),
            leadingIcon = Icons.Default.Visibility,
            onClick = onShowTransactionDisplayDialog,
        )

        VerticalSpacer(SpacingSize.SM)
        TransactionDisplayPreviewHome(transactionDisplayType)
    }
}

@Composable
internal fun TransactionsDisplaySection(
    transactionDisplayType: TransactionDisplayType,
    onShowTransactionDisplayDialog: () -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.common_transactions))
    VerticalSpacer(SpacingSize.XS)

    AppCard(
        title = stringResource(R.string.settings_transaction_display_list),
        subtitle = stringResource(R.string.settings_transaction_display_desc),
        leadingIcon = Icons.Default.Visibility,
        onClick = onShowTransactionDisplayDialog,
    )

    VerticalSpacer(SpacingSize.SM)
    TransactionDisplayPreview(transactionDisplayType)
}

@Composable
internal fun TransactionDisplayPreviewHome(displayType: TransactionDisplayType) {
    TransactionDisplayPreview(displayType)
}

@Composable
internal fun TransactionDisplayPreview(displayType: TransactionDisplayType) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppText(
            text = stringResource(R.string.common_preview),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        when (displayType) {
            TransactionDisplayType.TREND -> {
                TrendPreviewCard()
            }

            TransactionDisplayType.CATEGORY -> {
                CategoryPreviewCard()
            }

            TransactionDisplayType.NONE -> {
                NoIconPreviewCard()
            }
        }
    }
}

@Composable
internal fun TrendPreviewCard() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppText(
            text = stringResource(R.string.settings_transaction_display_trend_desc),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                AppText(
                    "↑",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            AppText(
                "Income +€50,00",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                AppText(
                    "↓",
                    color = MaterialTheme.colorScheme.onError,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            AppText(
                "Expense -€15,00",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
internal fun CategoryPreviewCard() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppText(
            text = stringResource(R.string.settings_transaction_display_category_desc),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                Icons.Default.MonetizationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
            AppText(
                "Salary +€2500,00",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                Icons.Default.Restaurant,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(32.dp),
            )
            AppText(
                "Restaurant -€25,00",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
internal fun NoIconPreviewCard() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppText(
            text = stringResource(R.string.settings_transaction_display_none_desc),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppText(
                "Income +€2500,00",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            AppText(
                "Expense -€25,00",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
internal fun OtherSection(
    showTransactionNotes: Boolean,
    onShowTransactionNotesChanged: (Boolean) -> Unit,
    maskAmounts: Boolean,
    onMaskAmountsChanged: (Boolean) -> Unit,
    useDynamicColor: Boolean = true,
    onUseDynamicColorChanged: (Boolean) -> Unit = {},
    onShowResetPreferencesDialog: () -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_section_other))
    VerticalSpacer(SpacingSize.XS)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(
            title = stringResource(R.string.settings_show_transaction_notes),
            subtitle =
                if (showTransactionNotes) {
                    stringResource(R.string.settings_show_transaction_notes_subtitle_enabled)
                } else {
                    stringResource(
                        R.string.settings_show_transaction_notes_subtitle_disabled,
                    )
                },
            leadingIcon = Icons.Default.TextFields,
            trailingContent = {
                Switch(
                    checked = showTransactionNotes,
                    onCheckedChange = onShowTransactionNotesChanged,
                )
            },
            onClick = { onShowTransactionNotesChanged(!showTransactionNotes) },
        )

        AppCard(
            title = stringResource(R.string.settings_mask_amounts),
            subtitle =
                if (maskAmounts) {
                    stringResource(R.string.settings_mask_amounts_subtitle_enabled)
                } else {
                    stringResource(R.string.settings_mask_amounts_subtitle_disabled)
                },
            leadingIcon = Icons.Default.VisibilityOff,
            trailingContent = {
                Switch(
                    checked = maskAmounts,
                    onCheckedChange = onMaskAmountsChanged,
                )
            },
            onClick = { onMaskAmountsChanged(!maskAmounts) },
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AppCard(
                title = stringResource(R.string.settings_use_dynamic_color),
                subtitle = if (useDynamicColor) {
                    stringResource(R.string.settings_use_dynamic_color_subtitle_enabled)
                } else {
                    stringResource(R.string.settings_use_dynamic_color_subtitle_disabled)
                },
                leadingIcon = Icons.Default.Palette,
                trailingContent = {
                    Switch(
                        checked = useDynamicColor,
                        onCheckedChange = onUseDynamicColorChanged,
                    )
                },
                onClick = { onUseDynamicColorChanged(!useDynamicColor) },
            )
        }

        VerticalSpacer(SpacingSize.SM)
        AppDivider()
        VerticalSpacer(SpacingSize.SM)

        AppCard(
            title = stringResource(R.string.settings_reset_preferences),
            subtitle = stringResource(R.string.settings_reset_preferences_subtitle),
            leadingIcon = Icons.Default.Refresh,
            iconBackgroundColor = MaterialTheme.colorScheme.errorContainer,
            iconTint = MaterialTheme.colorScheme.onErrorContainer,
            showChevron = false,
            onClick = onShowResetPreferencesDialog,
        )
    }
}

@Composable
internal fun WidgetsDisplaySection(
    widgetBackgroundColor: Long,
    onShowWidgetBackgroundColorDialog: () -> Unit,
    widgetOpacity: Int,
    onWidgetOpacityChanged: (Int) -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_section_widgets))
    VerticalSpacer(SpacingSize.XS)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(
            title = stringResource(R.string.settings_widget_background_color),
            leadingIcon = Icons.Default.Palette,
            trailingContent = {
                Box(
                    modifier =
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(widgetBackgroundColor))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                )
            },
            onClick = onShowWidgetBackgroundColorDialog,
        )

        var sliderValue by remember(widgetOpacity) { mutableFloatStateOf(widgetOpacity.toFloat()) }

        AppCard(
            title = stringResource(R.string.settings_widget_opacity),
            subtitle = stringResource(R.string.settings_widget_opacity_value, sliderValue.toInt()),
            leadingIcon = Icons.Default.Opacity,
            showChevron = false,
            bottomContent = {
                AppSlider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = { onWidgetOpacityChanged(sliderValue.toInt()) },
                    valueRange = 0f..100f,
                    steps = 99,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        )

        WidgetPreviewMock(backgroundColor = widgetBackgroundColor, opacity = sliderValue.toInt())
    }
}

@Composable
internal fun WidgetPreviewMock(
    backgroundColor: Long,
    opacity: Int,
) {
    val resolvedColor = Color(backgroundColor).copy(alpha = opacity / 100f)
    val isLight = isColorPerceptuallyLight(backgroundColor)
    val primaryText = if (isLight) Color(0xFF212121) else Color.White
    val secondaryText = if (isLight) Color(0xFF757575) else Color(0xFFE0E0E0)

    AppText(
        text = stringResource(R.string.settings_widget_preview_title),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    VerticalSpacer(SpacingSize.XXXS)

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF90A4AE), Color(0xFF64B5F6)),
                    ),
                )
                .padding(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(resolvedColor)
                        .padding(10.dp),
            ) {
                AppText(
                    text = stringResource(R.string.settings_widget_preview_recent),
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryText,
                )
                VerticalSpacer(SpacingSize.XXS)
                MockTransactionRows.forEach { (color, label, amount) ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(color)),
                            )
                            HorizontalSpacer(SpacingSize.XXS)
                            AppText(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryText,
                            )
                        }
                        AppText(
                            text = amount,
                            style = MaterialTheme.typography.labelSmall,
                            color = secondaryText,
                        )
                    }
                }
            }

            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(resolvedColor)
                        .padding(10.dp),
            ) {
                AppText(
                    text = stringResource(R.string.settings_widget_preview_category),
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryText,
                )
                VerticalSpacer(SpacingSize.XXS)
                AppText(
                    text = stringResource(R.string.charts_expenses),
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryText,
                )
                MockCategoryBars.forEach { (color, fraction) ->
                    VerticalSpacer(SpacingSize.XXXS)
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(fraction)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(color)),
                    )
                }
            }
        }
    }
}

internal val MockTransactionRows =
    listOf(
        Triple(0xFF81C784L, "Spesa", "-45,00 €"),
        Triple(0xFF64B5F6L, "Stipendio", "+1.200,00 €"),
        Triple(0xFFFFB74DL, "Benzina", "-30,00 €"),
    )

internal val MockCategoryBars =
    listOf(
        0xFFE57373L to 1f,
        0xFFFFB74DL to 0.6f,
    )

internal fun isColorPerceptuallyLight(color: Long): Boolean {
    val r = (color shr 16 and 0xFF) / 255f
    val g = (color shr 8 and 0xFF) / 255f
    val b = (color and 0xFF) / 255f
    val luminance = 0.299f * r + 0.587f * g + 0.114f * b
    return luminance >= 0.5f
}

@Preview(showBackground = true, name = "separatorLabel - Light")
@Composable
private fun separatorLabelLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Text(separatorLabel(value = ",", isThou = false))
    }
}

@Preview(showBackground = true, name = "separatorLabel - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun separatorLabelDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Text(separatorLabel(value = ",", isThou = false))
    }
}

@Preview(showBackground = true, name = "separatorLabel - 2x", fontScale = 2.0f)
@Composable
private fun separatorLabelLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Text(separatorLabel(value = ",", isThou = false))
    }
}

@Preview(showBackground = true, name = "FormattingSection - Light")
@Composable
private fun FormattingSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FormattingSection(
            currencySymbol = "€",
            decimalDigits = 2,
            decimalSeparator = ",",
            thousandsSeparator = ".",
            onShowCurrencyDialog = {},
            onShowDecimalDigitsDialog = {},
            onShowDecimalSeparatorDialog = {},
            onShowThousandsSeparatorDialog = {},
            dateFormat = "dd/MM/yyyy",
            onShowDateFormatDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "FormattingSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FormattingSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        FormattingSection(
            currencySymbol = "€",
            decimalDigits = 2,
            decimalSeparator = ",",
            thousandsSeparator = ".",
            onShowCurrencyDialog = {},
            onShowDecimalDigitsDialog = {},
            onShowDecimalSeparatorDialog = {},
            onShowThousandsSeparatorDialog = {},
            dateFormat = "dd/MM/yyyy",
            onShowDateFormatDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "FormattingSection - 2x", fontScale = 2.0f)
@Composable
private fun FormattingSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FormattingSection(
            currencySymbol = "€",
            decimalDigits = 2,
            decimalSeparator = ",",
            thousandsSeparator = ".",
            onShowCurrencyDialog = {},
            onShowDecimalDigitsDialog = {},
            onShowDecimalSeparatorDialog = {},
            onShowThousandsSeparatorDialog = {},
            dateFormat = "dd/MM/yyyy",
            onShowDateFormatDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "PaymentTypeSection - Light")
@Composable
private fun PaymentTypeSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PaymentTypeSection(
            currencySymbol = "€",
            decimalDigits = 2,
            decimalSeparator = ",",
            thousandsSeparator = ".",
            mealVoucherValue = 5.29,
            onShowMealVoucherDialog = {},
            defaultPaymentType = "Elettronico",
            onShowPaymentTypeDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "PaymentTypeSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PaymentTypeSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        PaymentTypeSection(
            currencySymbol = "€",
            decimalDigits = 2,
            decimalSeparator = ",",
            thousandsSeparator = ".",
            mealVoucherValue = 5.29,
            onShowMealVoucherDialog = {},
            defaultPaymentType = "Elettronico",
            onShowPaymentTypeDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "PaymentTypeSection - 2x", fontScale = 2.0f)
@Composable
private fun PaymentTypeSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PaymentTypeSection(
            currencySymbol = "€",
            decimalDigits = 2,
            decimalSeparator = ",",
            thousandsSeparator = ".",
            mealVoucherValue = 5.29,
            onShowMealVoucherDialog = {},
            defaultPaymentType = "Elettronico",
            onShowPaymentTypeDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "ChartsDisplaySection - Light")
@Composable
private fun ChartsDisplaySectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsDisplaySection(
            showChartsSection = true,
            onShowChartsSectionChanged = {},
            chartsZoomEnabled = true,
            onChartsZoomEnabledChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "ChartsDisplaySection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChartsDisplaySectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ChartsDisplaySection(
            showChartsSection = true,
            onShowChartsSectionChanged = {},
            chartsZoomEnabled = true,
            onChartsZoomEnabledChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "ChartsDisplaySection - 2x", fontScale = 2.0f)
@Composable
private fun ChartsDisplaySectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsDisplaySection(
            showChartsSection = true,
            onShowChartsSectionChanged = {},
            chartsZoomEnabled = true,
            onChartsZoomEnabledChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "HomeDisplaySection - Light")
@Composable
private fun HomeDisplaySectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeDisplaySection(
            showPaymentTypeBreakdown = true,
            onShowPaymentTypeBreakdownChanged = {},
            showQuickInsightsCard = true,
            onShowQuickInsightsCardChanged = {},
            showRealBalanceCard = true,
            onShowRealBalanceCardChanged = {},
            transactionDisplayType = TransactionDisplayType.TREND,
            onShowTransactionDisplayDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "HomeDisplaySection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeDisplaySectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        HomeDisplaySection(
            showPaymentTypeBreakdown = true,
            onShowPaymentTypeBreakdownChanged = {},
            showQuickInsightsCard = true,
            onShowQuickInsightsCardChanged = {},
            showRealBalanceCard = true,
            onShowRealBalanceCardChanged = {},
            transactionDisplayType = TransactionDisplayType.TREND,
            onShowTransactionDisplayDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "HomeDisplaySection - 2x", fontScale = 2.0f)
@Composable
private fun HomeDisplaySectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HomeDisplaySection(
            showPaymentTypeBreakdown = true,
            onShowPaymentTypeBreakdownChanged = {},
            showQuickInsightsCard = true,
            onShowQuickInsightsCardChanged = {},
            showRealBalanceCard = true,
            onShowRealBalanceCardChanged = {},
            transactionDisplayType = TransactionDisplayType.TREND,
            onShowTransactionDisplayDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "TransactionsDisplaySection - Light")
@Composable
private fun TransactionsDisplaySectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsDisplaySection(
            transactionDisplayType = TransactionDisplayType.TREND,
            onShowTransactionDisplayDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "TransactionsDisplaySection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsDisplaySectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionsDisplaySection(
            transactionDisplayType = TransactionDisplayType.TREND,
            onShowTransactionDisplayDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "TransactionsDisplaySection - 2x", fontScale = 2.0f)
@Composable
private fun TransactionsDisplaySectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionsDisplaySection(
            transactionDisplayType = TransactionDisplayType.TREND,
            onShowTransactionDisplayDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "TransactionDisplayPreviewHome - Light")
@Composable
private fun TransactionDisplayPreviewHomeLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDisplayPreviewHome(displayType = TransactionDisplayType.TREND)
    }
}

@Preview(showBackground = true, name = "TransactionDisplayPreviewHome - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionDisplayPreviewHomeDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionDisplayPreviewHome(displayType = TransactionDisplayType.TREND)
    }
}

@Preview(showBackground = true, name = "TransactionDisplayPreviewHome - 2x", fontScale = 2.0f)
@Composable
private fun TransactionDisplayPreviewHomeLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDisplayPreviewHome(displayType = TransactionDisplayType.TREND)
    }
}

@Preview(showBackground = true, name = "TransactionDisplayPreview - Light")
@Composable
private fun TransactionDisplayPreviewLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDisplayPreview(displayType = TransactionDisplayType.CATEGORY)
    }
}

@Preview(showBackground = true, name = "TransactionDisplayPreview - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionDisplayPreviewDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionDisplayPreview(displayType = TransactionDisplayType.CATEGORY)
    }
}

@Preview(showBackground = true, name = "TransactionDisplayPreview - 2x", fontScale = 2.0f)
@Composable
private fun TransactionDisplayPreviewLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDisplayPreview(displayType = TransactionDisplayType.CATEGORY)
    }
}

@Preview(showBackground = true, name = "TrendPreviewCard - Light")
@Composable
private fun TrendPreviewCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TrendPreviewCard()
    }
}

@Preview(showBackground = true, name = "TrendPreviewCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TrendPreviewCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TrendPreviewCard()
    }
}

@Preview(showBackground = true, name = "TrendPreviewCard - 2x", fontScale = 2.0f)
@Composable
private fun TrendPreviewCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TrendPreviewCard()
    }
}

@Preview(showBackground = true, name = "CategoryPreviewCard - Light")
@Composable
private fun CategoryPreviewCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoryPreviewCard()
    }
}

@Preview(showBackground = true, name = "CategoryPreviewCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryPreviewCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        CategoryPreviewCard()
    }
}

@Preview(showBackground = true, name = "CategoryPreviewCard - 2x", fontScale = 2.0f)
@Composable
private fun CategoryPreviewCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategoryPreviewCard()
    }
}

@Preview(showBackground = true, name = "NoIconPreviewCard - Light")
@Composable
private fun NoIconPreviewCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        NoIconPreviewCard()
    }
}

@Preview(showBackground = true, name = "NoIconPreviewCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun NoIconPreviewCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        NoIconPreviewCard()
    }
}

@Preview(showBackground = true, name = "NoIconPreviewCard - 2x", fontScale = 2.0f)
@Composable
private fun NoIconPreviewCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        NoIconPreviewCard()
    }
}

@Preview(showBackground = true, name = "OtherSection - Light")
@Composable
private fun OtherSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        OtherSection(
            showTransactionNotes = true,
            onShowTransactionNotesChanged = {},
            maskAmounts = false,
            onMaskAmountsChanged = {},
            useDynamicColor = true,
            onUseDynamicColorChanged = {},
            onShowResetPreferencesDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "OtherSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OtherSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        OtherSection(
            showTransactionNotes = true,
            onShowTransactionNotesChanged = {},
            maskAmounts = false,
            onMaskAmountsChanged = {},
            useDynamicColor = true,
            onUseDynamicColorChanged = {},
            onShowResetPreferencesDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "OtherSection - 2x", fontScale = 2.0f)
@Composable
private fun OtherSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        OtherSection(
            showTransactionNotes = true,
            onShowTransactionNotesChanged = {},
            maskAmounts = false,
            onMaskAmountsChanged = {},
            useDynamicColor = true,
            onUseDynamicColorChanged = {},
            onShowResetPreferencesDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "WidgetsDisplaySection - Light")
@Composable
private fun WidgetsDisplaySectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WidgetsDisplaySection(
            widgetBackgroundColor = 0xFF1E88E5L,
            onShowWidgetBackgroundColorDialog = {},
            widgetOpacity = 80,
            onWidgetOpacityChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "WidgetsDisplaySection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WidgetsDisplaySectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        WidgetsDisplaySection(
            widgetBackgroundColor = 0xFF1E88E5L,
            onShowWidgetBackgroundColorDialog = {},
            widgetOpacity = 80,
            onWidgetOpacityChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "WidgetsDisplaySection - 2x", fontScale = 2.0f)
@Composable
private fun WidgetsDisplaySectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WidgetsDisplaySection(
            widgetBackgroundColor = 0xFF1E88E5L,
            onShowWidgetBackgroundColorDialog = {},
            widgetOpacity = 80,
            onWidgetOpacityChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "WidgetPreviewMock - Light")
@Composable
private fun WidgetPreviewMockLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WidgetPreviewMock(backgroundColor = 0xFF1E88E5L, opacity = 80)
    }
}

@Preview(showBackground = true, name = "WidgetPreviewMock - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WidgetPreviewMockDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        WidgetPreviewMock(backgroundColor = 0xFF1E88E5L, opacity = 80)
    }
}

@Preview(showBackground = true, name = "WidgetPreviewMock - 2x", fontScale = 2.0f)
@Composable
private fun WidgetPreviewMockLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        WidgetPreviewMock(backgroundColor = 0xFF1E88E5L, opacity = 80)
    }
}
