package com.antcashmanager.android.ui.screen.transactions

/**
 * Calcolo puro dei filtri attivi per la telemetria "combinazione di filtri".
 * Restituisce solo i nomi dei tipi di filtro, nell'ordine fisso: search, category, type, payment_type.
 * Nessun valore inserito dall'utente viene restituito.
 */
internal object TransactionsFilterAnalytics {
    fun activeFilterTypes(
        hasSearch: Boolean,
        hasCategory: Boolean,
        hasType: Boolean,
        hasPaymentType: Boolean,
    ): List<String> =
        buildList {
            if (hasSearch) add("search")
            if (hasCategory) add("category")
            if (hasType) add("type")
            if (hasPaymentType) add("payment_type")
        }
}
