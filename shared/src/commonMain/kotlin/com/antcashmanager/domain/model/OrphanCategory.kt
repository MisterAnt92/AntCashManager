package com.antcashmanager.domain.model

/**
 * Categoria referenziata da almeno una transazione (per nome+tipo) ma non più presente
 * nell'elenco categorie attuale, tipicamente perché rinominata/eliminata prima che
 * [com.antcashmanager.domain.usecase.transaction.SyncTransactionCategoriesUseCase] propagasse
 * la modifica.
 */
public data class OrphanCategory(
    val name: String,
    val type: String,
    val transactionCount: Int,
)
