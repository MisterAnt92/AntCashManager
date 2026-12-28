package com.antcashmanager.android.ui.screen.transactions.addImport.view

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.selection.AppSelectionItemCard
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Composable per i campi di selezione principali nella form di aggiunta/modifica transazione.
 *
 * Campi inclusi:
 * - Categoria (AppSelectionItemCard, editabile al tap)
 * - Tipo Transazione (AppSelectionItemCard, editabile al tap)
 * - Data (AppSelectionItemCard, editabile al tap)
 * - Tipo di Pagamento (AppSelectionItemCard, editabile al tap)
 *
 * Responsabilità:
 * - Renderizzare i campi di selezione principali
 * - Formattare i valori per la visualizzazione
 * - Gestire i callback di modifica
 *
 * Visibilità:
 * - Sempre visibili
 * - Ordine: Categoria → Tipo → Data → Payment Type
 *
 * Note:
 * - I campi sono editabili solo al tap (dialog)
 * - La categoria mostra l'icona (emoji)
 * - La data è formattata come dd/MM/yyyy
 * - Il payment type mostra il nome localizzato
 */
@Composable
internal fun DetailsCategoryTypeSection(
    selectedCategory: Category?,
    selectedType: TransactionType?,
    selectedPaymentType: PaymentType,
    timestamp: Long,
    onEditCategory: () -> Unit,
    onEditType: () -> Unit,
    onEditDate: () -> Unit,
    onEditPaymentType: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // ── Categoria – sempre editabile al tap ──
    AppSelectionItemCard(
        label = stringResource(R.string.add_transaction_category),
        value =
            selectedCategory?.name
                ?: stringResource(R.string.add_transaction_none),
        icon = selectedCategory?.icon,
        isEditable = true,
        onClick = onEditCategory,
    )
    VerticalSpacer(SpacingSize.SM)

    // ── Tipo Transazione – sempre editabile al tap ──
    AppSelectionItemCard(
        label = stringResource(R.string.add_transaction_type),
        value =
            when (selectedType) {
                TransactionType.INCOME -> stringResource(R.string.add_transaction_income_label)
                TransactionType.EXPENSE -> stringResource(R.string.add_transaction_expense_label)
                null -> stringResource(R.string.add_transaction_none)
            },
        icon =
            when (selectedType) {
                TransactionType.INCOME -> "💰"
                TransactionType.EXPENSE -> "💸"
                null -> null
            },
        isEditable = true,
        onClick = onEditType,
    )
    VerticalSpacer(SpacingSize.SM)

    // ── Data – sempre editabile al tap ──
    AppSelectionItemCard(
        label = stringResource(R.string.add_transaction_field_date),
        value =
            SimpleDateFormat(
                "dd/MM/yyyy",
                LocalLocale.current.platformLocale,
            ).format(Date(timestamp)),
        isEditable = true,
        onClick = onEditDate,
    )
    VerticalSpacer(SpacingSize.SM)

    // ── Tipo di Pagamento – sempre editabile al tap ──
    AppSelectionItemCard(
        label = stringResource(R.string.add_transaction_payment_type),
        value =
            when (selectedPaymentType) {
                PaymentType.ELECTRONIC -> stringResource(R.string.add_transaction_payment_type_electronic)
                PaymentType.CASH -> stringResource(R.string.add_transaction_payment_type_cash)
                PaymentType.MEAL_VOUCHERS -> stringResource(R.string.add_transaction_payment_type_meal_vouchers)
            },
        isEditable = true,
        onClick = onEditPaymentType,
    )
    VerticalSpacer(SpacingSize.SM)
}

@Preview(showBackground = true, name = "DetailsCategoryTypeSection - Light")
@Composable
private fun DetailsCategoryTypeSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DetailsCategoryTypeSection(
            selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false),
            selectedType = TransactionType.EXPENSE,
            selectedPaymentType = PaymentType.ELECTRONIC,
            timestamp = 1_700_000_000_000L,
            onEditCategory = {},
            onEditType = {},
            onEditDate = {},
            onEditPaymentType = {},
        )
    }
}

@Preview(showBackground = true, name = "DetailsCategoryTypeSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailsCategoryTypeSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DetailsCategoryTypeSection(
            selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false),
            selectedType = TransactionType.EXPENSE,
            selectedPaymentType = PaymentType.ELECTRONIC,
            timestamp = 1_700_000_000_000L,
            onEditCategory = {},
            onEditType = {},
            onEditDate = {},
            onEditPaymentType = {},
        )
    }
}

@Preview(showBackground = true, name = "DetailsCategoryTypeSection - 2x", fontScale = 2.0f)
@Composable
private fun DetailsCategoryTypeSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DetailsCategoryTypeSection(
            selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false),
            selectedType = TransactionType.EXPENSE,
            selectedPaymentType = PaymentType.ELECTRONIC,
            timestamp = 1_700_000_000_000L,
            onEditCategory = {},
            onEditType = {},
            onEditDate = {},
            onEditPaymentType = {},
        )
    }
}
