package com.antcashmanager.android.drive

import android.content.Context
import android.content.Intent
import co.touchlab.kermit.Logger
import com.antcashmanager.android.data.storage.EncryptedGoogleDriveStorage
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Autorizzazione a Google Drive tramite Identity `AuthorizationClient`.
 *
 * Richiede solo lo scope `drive.file` (accesso ai soli file creati dall'app) e non serve un
 * client ID server: il token viene restituito direttamente. Il consenso, quando serve, passa
 * da un [android.app.PendingIntent] lanciato dalla UI.
 */
class DriveAuthManager(
    private val context: Context,
    private val tokenStorage: EncryptedGoogleDriveStorage,
) {
    private val logger = Logger
    private val request: AuthorizationRequest =
        AuthorizationRequest
            .builder()
            .setRequestedScopes(listOf(Scope(DriveScopes.DRIVE_FILE)))
            .build()

    /** Richiede il token Drive. Restituisce [DriveAuthOutcome.ConsentRequired] se serve il consenso. */
    suspend fun authorize(): DriveAuthOutcome =
        try {
            handleResult(Identity.getAuthorizationClient(context).authorize(request).await())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(tag = TAG) { "Authorization failed: ${e.message}" }
            DriveAuthOutcome.Failed(e.message ?: "Autorizzazione Google Drive fallita")
        }

    /** Legge il risultato del consenso ricevuto dal PendingIntent. */
    suspend fun completeConsent(data: Intent?): DriveAuthOutcome =
        try {
            handleResult(Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(tag = TAG) { "Consent failed: ${e.message}" }
            DriveAuthOutcome.Failed(e.message ?: "Consenso Google Drive negato")
        }

    suspend fun isConnected(): Boolean = !tokenStorage.getAccessToken().isNullOrBlank()

    suspend fun accessToken(): String? = tokenStorage.getAccessToken()

    suspend fun disconnect() {
        tokenStorage.clearAllTokens()
    }

    private suspend fun handleResult(result: AuthorizationResult): DriveAuthOutcome {
        val pendingIntent = result.pendingIntent
        if (result.hasResolution() && pendingIntent != null) {
            return DriveAuthOutcome.ConsentRequired(pendingIntent)
        }
        val token = result.accessToken
        if (token.isNullOrBlank()) {
            return DriveAuthOutcome.Failed("Token Google Drive non ricevuto")
        }
        tokenStorage.saveAccessToken(token)
        return DriveAuthOutcome.Authorized
    }

    private companion object {
        const val TAG = "DriveAuthManager"
    }
}
