package com.antcashmanager.android.ui.screen.home.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.compose.motion.AnimatedCard
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.display.CompactMoneyText
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.android.util.formatMoneyDisplay
import com.antcashmanager.domain.model.MealVoucherSummary

@Composable
fun MealVoucherCard(
    summary: MealVoucherSummary,
    modifier: Modifier = Modifier,
) {
    AnimatedCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier =
                Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = stringResource(R.string.home_meal_vouchers_title),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp),
                )
                AppText(
                    text = stringResource(R.string.home_meal_vouchers_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppText(
                        text = summary.remaining.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    AppText(
                        text = stringResource(R.string.home_meal_vouchers_remaining),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppText(
                        text = summary.received.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    AppText(
                        text = stringResource(R.string.home_meal_vouchers_received),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppText(
                        text = summary.used.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                    AppText(
                        text = stringResource(R.string.home_meal_vouchers_used),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (summary.received > 0) {
                LinearProgressIndicator(
                    progress = { kotlin.math.max(0f, summary.used.toFloat() / summary.received.toFloat()) },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText(
                    text = stringResource(R.string.home_meal_vouchers_remaining_value),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CompactMoneyText(
                    formattedAmount = formatMoneyDisplay(summary.remainingValue),
                    fontSize = 14,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "MealVoucherCard - Light")
@Composable
private fun MealVoucherCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        MealVoucherCard(
            summary = MealVoucherSummary(
                received = 10,
                used = 4,
                remaining = 6,
                voucherValue = 5.29,
                remainingValue = 31.74,
                usedValue = 21.16,
            ),
        )
    }
}

@Preview(showBackground = true, name = "MealVoucherCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MealVoucherCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        MealVoucherCard(
            summary = MealVoucherSummary(
                received = 10,
                used = 4,
                remaining = 6,
                voucherValue = 5.29,
                remainingValue = 31.74,
                usedValue = 21.16,
            ),
        )
    }
}

@Preview(showBackground = true, name = "MealVoucherCard - 2x", fontScale = 2.0f)
@Composable
private fun MealVoucherCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        MealVoucherCard(
            summary = MealVoucherSummary(
                received = 10,
                used = 4,
                remaining = 6,
                voucherValue = 5.29,
                remainingValue = 31.74,
                usedValue = 21.16,
            ),
        )
    }
}
