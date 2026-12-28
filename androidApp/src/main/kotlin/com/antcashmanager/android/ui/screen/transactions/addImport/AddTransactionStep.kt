package com.antcashmanager.android.ui.screen.transactions.addImport

/**
 * Flusso semplificato:
 * - Nuova transazione: Categoria -> Dettagli (salvataggio diretto)
 * - Modifica transazione: Dettagli (salvataggio diretto)
 *
 * Categoria, Tipo e Data sono sempre modificabili al tap tramite dialog.
 */
enum class AddTransactionStep {
    CATEGORY_SELECTION,
    DETAILS,
}
