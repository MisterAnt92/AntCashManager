package com.antcashmanager.android.data.backup

/**
 * Shared constants for backup data layer.
 */
object BackupConstants {
    /**
     * v1: transactions + categories.
     * v2: aggiunge paymentType/mealVoucherCount/categoryIcon/categoryColor alle transazioni
     * e un blocco `settings` opzionale (tema, lingua, accessibilità, visualizzazione).
     * Un backup v1 resta leggibile: i campi mancanti usano i default e `settings` resta null.
     *
     * Il blocco `settings` è stato esteso in seguito (suggerimenti, aspetto widget) senza
     * bisogno di bump di versione: ogni nuovo campo ha un default, quindi un backup v2
     * "vecchio" (senza quei campi) resta leggibile e li applica ai valori di default.
     *
     * v3: aggiunge card customization (chartCardsOrder, homeTopCardsOrder) e security flag
     * (dataEncryptionEnabled). Nuovo backup v3 è retrocompatibile: v2 backup resta leggibile
     * (nuovi campi usano default). Parsing lenient permette import di future versioni.
     *
     * v4: aggiunge backup destination config (autoBackupEnabled, autoBackupDestination,
     * autoBackupFolderUri, googleDriveFolderId, googleDriveUserEmail). I token di
     * autenticazione Google (authToken, refreshToken) NON sono salvati per sicurezza.
     * Nuovo backup v4 è retrocompatibile: v3 backup resta leggibile (nuovi campi usano default).
     *
     * v5: aggiunge i budget mensili per categoria (`budgets`), denormalizzati per nome+tipo
     * categoria così sopravvivono alla rigenerazione degli id categoria in restore. Nuovo
     * backup v5 è retrocompatibile: v4 backup resta leggibile (`budgets` usa il default vuoto).
     */
    const val CURRENT_VERSION = 5
}
