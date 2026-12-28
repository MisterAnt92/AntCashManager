package com.antcashmanager.domain.model

/**
 * Contratto degli indici dell'elenco unico dei periodi (Oggi, Settimana, Mese, 3 mesi, 6 mesi,
 * Anno, 2/3/5/6 anni, Tutto). L'elenco con le etichette vive in `DateRangePreset` (androidApp):
 * gli indici qui devono restare allineati a quell'ordine.
 */
public object DateFilterPreset {
    /** Indice del periodo predefinito: Settimana. */
    public const val DEFAULT_INDEX: Int = 1
}
