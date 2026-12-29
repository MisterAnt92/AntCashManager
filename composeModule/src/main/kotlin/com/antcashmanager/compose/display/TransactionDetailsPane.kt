package com.antcashmanager.compose.display

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.compose.R
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme

/**
 * Right pane of the split layout on foldables/tablets: details of the selected transaction,
 * or an empty hint when nothing is selected. Shared by Home and Transactions screens.
 *
 * @param title Titolo della transazione selezionata, o null se nessuna è selezionata (mostra l'hint vuoto)
 * @param categoryAndTypeLabel Riga "Categoria • Tipo" già tradotta/formattata dal chiamante
 * @param formattedAmount Importo già formattato (e mascherato, se necessario) dal chiamante
 * @param notes Note della transazione
 * @param isNoteValid Se true, mostra la sezione note
 */
@Composable
fun TransactionDetailsPane(
    title: String?,
    categoryAndTypeLabel: String = "",
    formattedAmount: String = "",
    notes: String = "",
    isNoteValid: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (title == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AppText(
                text = stringResource(R.string.transactions_details_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppText(
            text = stringResource(R.string.transaction_details_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        AppText(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        AppText(
            text = categoryAndTypeLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AppText(
            text = formattedAmount,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        if (isNoteValid) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            AppText(
                text = stringResource(R.string.transaction_details_notes),
                style = MaterialTheme.typography.labelMedium,
            )
            AppText(
                text = notes,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Preview(showBackground = true, name = "TransactionDetailsPane - Light")
@Composable
private fun TransactionDetailsPaneLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDetailsPane(
            title = "Caffè",
            categoryAndTypeLabel = "Food • Uscita",
            formattedAmount = "€50,00",
            notes = "",
            isNoteValid = false,
        )
    }
}

@Preview(showBackground = true, name = "TransactionDetailsPane - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionDetailsPaneDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionDetailsPane(
            title = "Stipendio",
            categoryAndTypeLabel = "Salary • Entrata",
            formattedAmount = "€150,50",
            notes = "Stipendio mensile",
            isNoteValid = true,
        )
    }
}

@Preview(showBackground = true, name = "TransactionDetailsPane - 2x", fontScale = 2.0f)
@Composable
private fun TransactionDetailsPaneLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDetailsPane(
            title = "Cena",
            categoryAndTypeLabel = "Food • Uscita",
            formattedAmount = "€75,25",
            notes = "Con colleghi",
            isNoteValid = true,
        )
    }
}
