package com.antcashmanager.compose.display

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.compose.foundation.HorizontalSpacer
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.compose.theme.expenseColor
import com.antcashmanager.compose.theme.incomeColor
import com.antcashmanager.domain.model.TransactionDisplayType

/**
 * Shared icon badge for transaction list items (trend arrow or category icon).
 * Used by both [TransactionItem] and [RecentTransactionItem].
 *
 * @param categoryIcon Icona della categoria già risolta dal chiamante (es. da categoryIconMap);
 * se null viene mostrata [categoryInitial]
 */
@Composable
fun TransactionIconBadge(
    isIncome: Boolean,
    displayType: TransactionDisplayType,
    categoryIcon: ImageVector?,
    categoryColor: Long,
    categoryName: String,
    categoryInitial: String,
) {
    when (displayType) {
        TransactionDisplayType.TREND -> {
            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .background(
                            (if (isIncome) incomeColor() else expenseColor()).copy(alpha = 0.25f),
                            shape = MaterialTheme.shapes.extraLarge,
                        )
                        .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isIncome) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                    contentDescription = null,
                    tint = if (isIncome) incomeColor() else expenseColor(),
                    modifier = Modifier.size(20.dp),
                )
            }
            HorizontalSpacer(SpacingSize.SM)
        }

        TransactionDisplayType.CATEGORY -> {
            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .background(
                            color = Color(categoryColor),
                            shape = CircleShape,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (categoryIcon != null) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = categoryName,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                } else {
                    AppText(
                        text = categoryInitial,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            HorizontalSpacer(SpacingSize.SM)
        }

        TransactionDisplayType.NONE -> {
            // No icon
        }
    }
}

@Preview(showBackground = true, name = "TransactionIconBadge - Light")
@Composable
private fun TransactionIconBadgeLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionIconBadge(
            isIncome = false,
            displayType = TransactionDisplayType.CATEGORY,
            categoryIcon = null,
            categoryColor = 0xFF4CAF50L,
            categoryName = "Spesa",
            categoryInitial = "S",
        )
    }
}

@Preview(showBackground = true, name = "TransactionIconBadge - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionIconBadgeDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionIconBadge(
            isIncome = false,
            displayType = TransactionDisplayType.CATEGORY,
            categoryIcon = null,
            categoryColor = 0xFF4CAF50L,
            categoryName = "Spesa",
            categoryInitial = "S",
        )
    }
}

@Preview(showBackground = true, name = "TransactionIconBadge - 2x", fontScale = 2.0f)
@Composable
private fun TransactionIconBadgeLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionIconBadge(
            isIncome = false,
            displayType = TransactionDisplayType.CATEGORY,
            categoryIcon = null,
            categoryColor = 0xFF4CAF50L,
            categoryName = "Spesa",
            categoryInitial = "S",
        )
    }
}
