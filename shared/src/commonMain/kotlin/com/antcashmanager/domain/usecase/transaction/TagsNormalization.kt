package com.antcashmanager.domain.usecase.transaction

/**
 * [Transaction.tags] è una stringa di tag separati da virgola (es. "pizza, cena"). Senza
 * normalizzazione in salvataggio, varianti come "pizza" e "#pizza" inserite in momenti diversi
 * restano tag distinti e frammentano le statistiche per tag. Rimuove un eventuale "#" iniziale,
 * fa il trim di ogni tag e scarta i duplicati case-insensitive (mantenendo la prima occorrenza).
 */
internal fun normalizeTags(rawTags: String): String =
    rawTags
        .split(",")
        .map { it.trim().removePrefix("#").trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
        .joinToString(", ")
