package com.antcashmanager.android.ui.screen.transactions.addImport.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.screen.categories.view.categoryIconMap
import com.antcashmanager.compose.surfaces.AppCategoryCard
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.TransactionType
import java.util.Locale

@Composable
internal fun CategorySelectionDialog(
    categories: List<Category>,
    selectedCategory: Category?,
    onSelectCategory: (Category) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            AppText(
                text = stringResource(R.string.add_transaction_select_category),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(categories) { category ->
                    val typeLabel =
                        when (category.type.uppercase(Locale.ROOT)) {
                            "INCOME" -> stringResource(R.string.add_transaction_income_label)
                            else -> stringResource(R.string.add_transaction_expense_label)
                        }

                    AppCategoryCard(
                        name = category.name,
                        icon = categoryIconMap[category.icon],
                        colorValue = category.color,
                        isSelected = selectedCategory?.id == category.id,
                        onClick = { onSelectCategory(category) },
                        subtitle = typeLabel,
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_cancel))
            }
        },
    )
}

@Composable
internal fun TypeSelectionDialog(
    selectedType: TransactionType?,
    onSelectType: (TransactionType) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            AppText(
                text = stringResource(R.string.add_transaction_select_type),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TransactionType.entries.forEach { type ->
                    TypeRadioButton(
                        type = type,
                        isSelected = selectedType == type,
                        onClick = { onSelectType(type) },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_cancel))
            }
        },
    )
}

@Composable
internal fun TypeRadioButton(
    type: TransactionType,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                )
                .clickable(onClick = onClick)
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = isSelected, onClick = onClick)
        val typeLabel =
            when (type) {
                TransactionType.INCOME -> stringResource(R.string.add_transaction_income_label)
                TransactionType.EXPENSE -> stringResource(R.string.add_transaction_expense_label)
            }
        AppText(
            text = typeLabel,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun PaymentTypeSelectionDialog(
    selectedPaymentType: PaymentType?,
    onSelectPaymentType: (PaymentType) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            AppText(
                text = stringResource(R.string.add_transaction_select_payment_type),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PaymentType.entries.forEach { paymentType ->
                    PaymentTypeRadioButton(
                        paymentType = paymentType,
                        isSelected = selectedPaymentType == paymentType,
                        onClick = { onSelectPaymentType(paymentType) },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_cancel))
            }
        },
    )
}

@Composable
internal fun PaymentTypeRadioButton(
    paymentType: PaymentType,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                )
                .clickable(onClick = onClick)
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = isSelected, onClick = onClick)
        val paymentTypeLabel =
            when (paymentType) {
                PaymentType.CASH -> stringResource(R.string.add_transaction_payment_type_cash)
                PaymentType.ELECTRONIC -> stringResource(R.string.add_transaction_payment_type_electronic)
                PaymentType.MEAL_VOUCHERS -> stringResource(R.string.add_transaction_payment_type_meal_vouchers)
            }
        AppText(
            text = paymentTypeLabel,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true, name = "CategorySelectionDialog - Light")
@Composable
private fun CategorySelectionDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategorySelectionDialog(categories = listOf(Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false)), selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), onSelectCategory = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "CategorySelectionDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategorySelectionDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        CategorySelectionDialog(categories = listOf(Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false)), selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), onSelectCategory = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "CategorySelectionDialog - 2x", fontScale = 2.0f)
@Composable
private fun CategorySelectionDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        CategorySelectionDialog(categories = listOf(Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false)), selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false), onSelectCategory = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "TypeSelectionDialog - Light")
@Composable
private fun TypeSelectionDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TypeSelectionDialog(selectedType = TransactionType.EXPENSE, onSelectType = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "TypeSelectionDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TypeSelectionDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TypeSelectionDialog(selectedType = TransactionType.EXPENSE, onSelectType = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "TypeSelectionDialog - 2x", fontScale = 2.0f)
@Composable
private fun TypeSelectionDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TypeSelectionDialog(selectedType = TransactionType.EXPENSE, onSelectType = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "TypeRadioButton - Light")
@Composable
private fun TypeRadioButtonLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TypeRadioButton(type = TransactionType.INCOME, isSelected = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "TypeRadioButton - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TypeRadioButtonDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TypeRadioButton(type = TransactionType.INCOME, isSelected = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "TypeRadioButton - 2x", fontScale = 2.0f)
@Composable
private fun TypeRadioButtonLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TypeRadioButton(type = TransactionType.INCOME, isSelected = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "PaymentTypeSelectionDialog - Light")
@Composable
private fun PaymentTypeSelectionDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PaymentTypeSelectionDialog(selectedPaymentType = PaymentType.CASH, onSelectPaymentType = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "PaymentTypeSelectionDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PaymentTypeSelectionDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        PaymentTypeSelectionDialog(selectedPaymentType = PaymentType.CASH, onSelectPaymentType = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "PaymentTypeSelectionDialog - 2x", fontScale = 2.0f)
@Composable
private fun PaymentTypeSelectionDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PaymentTypeSelectionDialog(selectedPaymentType = PaymentType.CASH, onSelectPaymentType = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "PaymentTypeRadioButton - Light")
@Composable
private fun PaymentTypeRadioButtonLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PaymentTypeRadioButton(paymentType = PaymentType.CASH, isSelected = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "PaymentTypeRadioButton - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PaymentTypeRadioButtonDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        PaymentTypeRadioButton(paymentType = PaymentType.CASH, isSelected = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "PaymentTypeRadioButton - 2x", fontScale = 2.0f)
@Composable
private fun PaymentTypeRadioButtonLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PaymentTypeRadioButton(paymentType = PaymentType.CASH, isSelected = true, onClick = {})
    }
}
