package com.antcashmanager.android.ui.screen.transactions.addImport.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.input.AutocompleteTextField
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

/**
 * Composable per i campi opzionali nella form di aggiunta/modifica transazione.
 *
 * Campi inclusi:
 * - Note (AutocompleteTextField)
 * - Beneficiario/Payee (AutocompleteTextField)
 * - Luogo/Location (AutocompleteTextField)
 *
 * Responsabilità:
 * - Renderizzare i campi opzionali (Note, Payee, Location)
 * - Fornire suggerimenti da storici (autocomplete)
 * - Gestire gli aggiornamenti via callback
 *
 * Visibilità:
 * - Sempre visibili
 * - Ordine: Note → Payee → Location
 *
 * Note:
 * - Tutti i campi sono facoltativi (non validati)
 * - Supportano autocomplete da storici
 * - Spacer di 12.dp tra i campi
 * - Tag rimane in DetailsStep per ora (componente privato)
 */
@Composable
internal fun DetailsOptionalFieldsSection(
    notes: String,
    payee: String,
    location: String,
    notesSuggestions: List<String>,
    payeeSuggestions: List<String>,
    locationSuggestions: List<String>,
    onNotesChanged: (String) -> Unit,
    onPayeeChanged: (String) -> Unit,
    onLocationChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // ── Note ──
    AutocompleteTextField(
        value = notes,
        onValueChange = onNotesChanged,
        suggestions = notesSuggestions,
        label = stringResource(R.string.add_transaction_notes_label),
        modifier = Modifier.fillMaxWidth(),
    )
    VerticalSpacer(SpacingSize.SM)

    // ── Beneficiario/Payee ──
    AutocompleteTextField(
        value = payee,
        onValueChange = onPayeeChanged,
        suggestions = payeeSuggestions,
        label = stringResource(R.string.add_transaction_payee_label),
        modifier = Modifier.fillMaxWidth(),
    )
    VerticalSpacer(SpacingSize.SM)

    // ── Luogo/Location ──
    AutocompleteTextField(
        value = location,
        onValueChange = onLocationChanged,
        suggestions = locationSuggestions,
        label = stringResource(R.string.add_transaction_location_label),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true, name = "DetailsOptionalFieldsSection - Light")
@Composable
private fun DetailsOptionalFieldsSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DetailsOptionalFieldsSection(
            notes = "Cena con amici",
            payee = "Trattoria",
            location = "Milano",
            notesSuggestions = emptyList(),
            payeeSuggestions = listOf("Trattoria"),
            locationSuggestions = listOf("Milano"),
            onNotesChanged = {},
            onPayeeChanged = {},
            onLocationChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "DetailsOptionalFieldsSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailsOptionalFieldsSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DetailsOptionalFieldsSection(
            notes = "Cena con amici",
            payee = "Trattoria",
            location = "Milano",
            notesSuggestions = emptyList(),
            payeeSuggestions = listOf("Trattoria"),
            locationSuggestions = listOf("Milano"),
            onNotesChanged = {},
            onPayeeChanged = {},
            onLocationChanged = {},
        )
    }
}

@Preview(showBackground = true, name = "DetailsOptionalFieldsSection - 2x", fontScale = 2.0f)
@Composable
private fun DetailsOptionalFieldsSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DetailsOptionalFieldsSection(
            notes = "Cena con amici",
            payee = "Trattoria",
            location = "Milano",
            notesSuggestions = emptyList(),
            payeeSuggestions = listOf("Trattoria"),
            locationSuggestions = listOf("Milano"),
            onNotesChanged = {},
            onPayeeChanged = {},
            onLocationChanged = {},
        )
    }
}
