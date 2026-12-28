package com.antcashmanager.android.drive

import android.app.PendingIntent
import android.content.Intent

/**
 * Esito di un tentativo di autorizzazione a Google Drive.
 */
sealed interface DriveAuthOutcome {
    /** Token disponibile: l'accesso a Drive è pronto. */
    data object Authorized : DriveAuthOutcome

    /** Serve il consenso dell'utente: va lanciato [pendingIntent] con un ActivityResultLauncher. */
    data class ConsentRequired(
        val pendingIntent: PendingIntent,
    ) : DriveAuthOutcome

    /** Autorizzazione non riuscita. */
    data class Failed(
        val message: String,
    ) : DriveAuthOutcome
}

/**
 * Backup automatico su Google Drive.
 *
 * Implementazione reale nel flavor `full` (`DriveUploadManager`), no-op nel flavor `lite`
 * ([UnavailableDriveBackupGateway]). Il resto dell'app dipende solo da questa interfaccia.
 */
interface DriveBackupGateway {
    /** False nel flavor `lite`: Drive non è disponibile. */
    val isAvailable: Boolean

    suspend fun isConnected(): Boolean

    suspend fun authorize(): DriveAuthOutcome

    /** Completa il consenso dopo il ritorno dal PendingIntent. */
    suspend fun completeConsent(data: Intent?): DriveAuthOutcome

    /** Cancella i token locali. */
    suspend fun disconnect()

    /** Crea (se manca) la cartella di backup e ne restituisce l'ID. */
    suspend fun ensureFolderExists(): Result<String>

    /** Carica un file nella cartella di backup e restituisce l'ID del file creato. */
    suspend fun uploadBackupFile(
        fileName: String,
        fileContent: ByteArray,
        mimeType: String = "application/json",
    ): Result<String>
}

/** Usata nel flavor `lite`, dove il backup Drive non è incluso. */
class UnavailableDriveBackupGateway : DriveBackupGateway {
    private val unavailable = "Google Drive non disponibile in questa versione"

    override val isAvailable: Boolean = false

    override suspend fun isConnected(): Boolean = false

    override suspend fun authorize(): DriveAuthOutcome = DriveAuthOutcome.Failed(unavailable)

    override suspend fun completeConsent(data: Intent?): DriveAuthOutcome = DriveAuthOutcome.Failed(unavailable)

    override suspend fun disconnect() = Unit

    override suspend fun ensureFolderExists(): Result<String> = Result.failure(UnsupportedOperationException(unavailable))

    override suspend fun uploadBackupFile(
        fileName: String,
        fileContent: ByteArray,
        mimeType: String,
    ): Result<String> = Result.failure(UnsupportedOperationException(unavailable))
}
