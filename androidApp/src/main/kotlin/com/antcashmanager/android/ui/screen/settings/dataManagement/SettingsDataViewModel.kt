package com.antcashmanager.android.ui.screen.settings.dataManagement

import android.content.Intent
import android.os.Build
import androidx.lifecycle.viewModelScope
import android.os.Bundle
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsConstants.Params
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.drive.DriveAuthOutcome
import com.antcashmanager.android.security.BackupPayloadCipher
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.android.domain.usecase.backup.CancelAutoBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.ScheduleAutoBackupUseCase
import com.antcashmanager.domain.model.BackupDestination
import com.antcashmanager.domain.model.BackupFrequency
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.transaction.DeleteAllTransactionsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.antcashmanager.android.domain.usecase.backup.CreateBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.RestoreBackupUseCase
import com.antcashmanager.android.domain.usecase.drive.AuthorizeDriveUseCase
import com.antcashmanager.android.domain.usecase.drive.CompleteDriveConsentUseCase
import com.antcashmanager.android.domain.usecase.drive.DisconnectDriveUseCase
import com.antcashmanager.android.domain.usecase.drive.IsDriveAvailableUseCase
import com.antcashmanager.android.domain.usecase.drive.IsDriveConnectedUseCase
import com.antcashmanager.domain.usecase.category.DeleteAllCategoriesUseCase
import com.antcashmanager.domain.usecase.realBalance.DeleteAllRealBalanceEntriesUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase

/**
 * ViewModel per la sotto-sezione Gestione Dati.
 *
 * **Backup Automatico (Phase 1 & 2)**:
 * - Gestisce l'abilitazione/disabilitazione del backup automatico
 * - Gestisce la selezione della cartella locale (SAF picker)
 * - Gestisce il sign-in OAuth con Google per Google Drive backup
 * - Coordina il cambio di destinazione (LOCAL ↔ GOOGLE_DRIVE)
 */
class SettingsDataViewModel(
    settingsRepository: SettingsRepository,
    private val deleteAllTransactionsUseCase: DeleteAllTransactionsUseCase,
    private val deleteAllCategoriesUseCase: DeleteAllCategoriesUseCase,
    private val deleteAllRealBalanceEntriesUseCase: DeleteAllRealBalanceEntriesUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val createBackupUseCase: CreateBackupUseCase,
    private val restoreBackupUseCase: RestoreBackupUseCase,
    private val isDriveAvailableUseCase: IsDriveAvailableUseCase,
    private val isDriveConnectedUseCase: IsDriveConnectedUseCase,
    private val authorizeDriveUseCase: AuthorizeDriveUseCase,
    private val completeDriveConsentUseCase: CompleteDriveConsentUseCase,
    private val disconnectDriveUseCase: DisconnectDriveUseCase,
    private val scheduleAutoBackupUseCase: ScheduleAutoBackupUseCase,
    private val cancelAutoBackupUseCase: CancelAutoBackupUseCase,
    private val performanceTracker: PerformanceTracker,
    private val errorTracker: ErrorTracker,
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<SettingsDataEvent, SettingsDataState>(SettingsDataState()) {

    override fun handleEvent(event: SettingsDataEvent) {
        when (event) {
            is SettingsDataEvent.SetDataEncryptionEnabledEvent -> setDataEncryptionEnabled(event.enabled)
            is SettingsDataEvent.SetSuggestionsEnabledEvent -> setSuggestionsEnabled(event.enabled)
            is SettingsDataEvent.ShowDeleteSuggestionsDialogEvent -> showDeleteSuggestionsDialog()
            is SettingsDataEvent.DismissDeleteSuggestionsDialogEvent -> dismissDeleteSuggestionsDialog()
            is SettingsDataEvent.DeleteAllSuggestionsEvent -> deleteAllSuggestions()
            is SettingsDataEvent.SetAutoBackupEnabledEvent -> setAutoBackupEnabled(event.enabled)
            is SettingsDataEvent.OnAutoBackupFolderSelectedEvent -> onAutoBackupFolderSelected(event.uriString)
            is SettingsDataEvent.OnAutoBackupFolderSelectionCancelledEvent -> onAutoBackupFolderSelectionCancelled()
            is SettingsDataEvent.SetAutoBackupDestinationEvent -> setAutoBackupDestination(event.destination)
            is SettingsDataEvent.SetBackupFrequencyEvent -> setBackupFrequency(event.frequency)
            is SettingsDataEvent.ShowDeleteConfirmDialogEvent -> showDeleteConfirmDialog()
            is SettingsDataEvent.DismissDeleteConfirmDialogEvent -> dismissDeleteConfirmDialog()
            is SettingsDataEvent.DismissDeleteSuccessDialogEvent -> dismissDeleteSuccessDialog()
            is SettingsDataEvent.DeleteAllDataEvent -> deleteAllData()
            is SettingsDataEvent.ShowResetPreferencesDialogEvent -> showResetPreferencesDialog()
            is SettingsDataEvent.DismissResetPreferencesDialogEvent -> dismissResetPreferencesDialog()
            is SettingsDataEvent.ResetAllPreferencesEvent -> resetAllPreferences()
            is SettingsDataEvent.CreateBackupEvent -> createBackup()
            is SettingsDataEvent.OnBackupFileSavedEvent -> onBackupFileSaved()
            is SettingsDataEvent.ClearPendingBackupRequestEvent -> clearPendingBackupRequest()
            is SettingsDataEvent.OnBackupFileSaveErrorEvent -> onBackupFileSaveError(event.message)
            is SettingsDataEvent.DismissBackupSuccessDialogEvent -> dismissBackupSuccessDialog()
            is SettingsDataEvent.DismissBackupErrorDialogEvent -> dismissBackupErrorDialog()
            is SettingsDataEvent.RestoreBackupEvent -> restoreBackup(event.jsonString)
            is SettingsDataEvent.OnRestoreFileReadErrorEvent -> onRestoreFileReadError(event.message)
            is SettingsDataEvent.DismissRestoreSuccessDialogEvent -> dismissRestoreSuccessDialog()
            is SettingsDataEvent.DismissRestoreErrorDialogEvent -> dismissRestoreErrorDialog()
            is SettingsDataEvent.InitiateGoogleSignInEvent -> initiateGoogleSignIn()
            is SettingsDataEvent.SignOutFromGoogleEvent -> signOutFromGoogle()
            is SettingsDataEvent.DismissGoogleSignInDialogEvent -> dismissGoogleSignInDialog()
            is SettingsDataEvent.DriveConsentResultEvent -> completeDriveConsent(event.data)
            is SettingsDataEvent.LogRestoreOpenRequestedEvent -> analyticsManager.logEvent(Events.RESTORE_FILE_SELECTED)
            is SettingsDataEvent.LogRestoreFileSelectedEvent -> analyticsManager.logEvent(Events.RESTORE_FILE_SELECTED)
            is SettingsDataEvent.LogBackupFileReadCharsetErrorEvent -> analyticsManager.logEvent(Events.BACKUP_FILE_READ_CHARSET_ERROR)
            is SettingsDataEvent.LogNotificationPermissionGrantedEvent -> analyticsManager.logEvent(Events.NOTIFICATION_PERMISSION_GRANTED)
            is SettingsDataEvent.LogAutoBackupFolderSelectedEvent -> analyticsManager.logEvent(Events.AUTO_BACKUP_FOLDER_SELECTED)
            is SettingsDataEvent.LogBackupCreateRequestedEvent -> analyticsManager.logEvent(Events.BACKUP_CREATE_REQUESTED)
            is SettingsDataEvent.LogDeleteAllDataConfirmedEvent -> analyticsManager.logEvent(Events.DELETE_ALL_DATA_CONFIRMED)
            is SettingsDataEvent.LogResetPreferencesConfirmedEvent -> analyticsManager.logEvent(Events.RESET_PREFERENCES_CONFIRMED)
            is SettingsDataEvent.LogDeleteSuggestionsConfirmedEvent -> analyticsManager.logEvent(Events.DELETE_SUGGESTIONS_CONFIRMED)
            is SettingsDataEvent.LogAiImportSectionOpenedEvent -> analyticsManager.logEvent(Events.AI_IMPORT_SCREEN_OPENED)
        }
    }

    private val settingsRepositoryRef = settingsRepository

    init {
        viewModelScope.launch {
            settingsRepositoryRef.getDataEncryptionEnabled().collect { enabled ->
                _state.update { it.copy(dataEncryptionEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepositoryRef.getLastBackupTimestamp().collect { timestamp ->
                _state.update { it.copy(lastBackupTimestamp = timestamp) }
            }
        }
        viewModelScope.launch {
            settingsRepositoryRef.getLastRestoreTimestamp().collect { timestamp ->
                _state.update { it.copy(lastRestoreTimestamp = timestamp) }
            }
        }
        viewModelScope.launch {
            settingsRepositoryRef.getSuggestionsEnabled().collect { enabled ->
                _state.update { it.copy(suggestionsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepositoryRef.getAutoBackupEnabled().collect { enabled ->
                _state.update { it.copy(autoBackupEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            settingsRepositoryRef.getAutoBackupFolderUri().collect { uri ->
                _state.update { it.copy(autoBackupFolderUri = uri) }
            }
        }
        viewModelScope.launch {
            settingsRepositoryRef.getBackupFrequency().collect { frequency ->
                _state.update { it.copy(autoBackupFrequency = frequency) }
            }
        }
        // ── Phase 2: Google Drive Backup ──
        viewModelScope.launch {
            settingsRepositoryRef.getAutoBackupDestination().collect { destination ->
                _state.update { it.copy(autoBackupDestination = destination) }
            }
        }
        viewModelScope.launch {
            _state.update { it.copy(isGoogleDriveSignedIn = isDriveConnectedUseCase().getOrThrow()) }
        }
        viewModelScope.launch {
            settingsRepositoryRef.getGoogleDriveFolderId().collect { folderId ->
                _state.update { it.copy(googleDriveFolderId = folderId) }
            }
        }
    }

    private fun setDataEncryptionEnabled(enabled: Boolean) {
        analyticsManager.logEvent(Events.DATA_ENCRYPTION_TOGGLED, Bundle().apply { putBoolean(Params.ENABLED, enabled) })
        logDebug("Setting data encryption enabled: $enabled")
        launchCancelling {
            try {
                // Apply encryption flag
                settingsRepositoryRef.setDataEncryptionEnabled(enabled)

                // Re-encrypt/decrypt all existing transactions
                // CRITICAL: Must run AFTER flag is applied, so cipher respects new state
                performReEncryption()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError("Failed to toggle encryption: ${e.message}")
                // Rollback the flag on error
                try {
                    settingsRepositoryRef.setDataEncryptionEnabled(!enabled)
                } catch (e: CancellationException) {
                    throw e
                } catch (rollbackError: Exception) {
                    logError("CRITICAL: Failed to rollback encryption flag: ${rollbackError.message}")
                    errorTracker.trackDatabaseError(
                        "encryption_toggle_rollback_failed",
                        rollbackError.message ?: "unknown",
                    )
                }
                errorTracker.trackDatabaseError("encryption_toggle_failed", e.message ?: "unknown")
            }
        }
    }

    private suspend fun performReEncryption() {
        try {
            val allTransactions = getTransactionsUseCase().first().getOrThrow()
            if (allTransactions.isEmpty()) {
                logDebug("No transactions to re-encrypt")
                return
            }

            logDebug("Re-encrypting ${allTransactions.size} transactions...")
            var reencrypted = 0
            for (transaction in allTransactions) {
                try {
                    // Re-write each transaction: cipher will apply new encryption state
                    updateTransactionUseCase(transaction).getOrThrow()
                    reencrypted++
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logError("Failed to re-encrypt transaction ${transaction.id}: ${e.message}")
                    throw e // Fail fast: abort re-encryption on first error
                }
            }

            logDebug("Successfully re-encrypted $reencrypted transactions")
        } catch (e: CancellationException) {
            throw e // Propagate cancellation
        } catch (e: Exception) {
            logError("Re-encryption failed: ${e.message}")
            throw e // Propagate to caller for rollback handling
        }
    }

    private fun setSuggestionsEnabled(enabled: Boolean) {
        analyticsManager.logEvent(Events.SUGGESTIONS_TOGGLED, Bundle().apply { putBoolean(Params.ENABLED, enabled) })
        logDebug("Setting suggestions enabled: $enabled")
        viewModelScope.launch {
            settingsRepositoryRef.setSuggestionsEnabled(enabled)
        }
    }

    private fun showDeleteSuggestionsDialog() {
        _state.update { it.copy(showDeleteSuggestionsDialog = true) }
    }

    private fun dismissDeleteSuggestionsDialog() {
        _state.update { it.copy(showDeleteSuggestionsDialog = false) }
    }

    private fun deleteAllSuggestions() {
        logDebug("Deleting all suggestions")
        viewModelScope.launch {
            settingsRepositoryRef.setSuggestionsClearedAt(System.currentTimeMillis())
            _state.update { it.copy(showDeleteSuggestionsDialog = false) }
        }
    }

    private fun setAutoBackupEnabled(enabled: Boolean) {
        analyticsManager.logEvent(Events.AUTO_BACKUP_TOGGLED, Bundle().apply { putBoolean(Params.ENABLED, enabled) })
        logDebug("Setting auto backup enabled: $enabled")
        viewModelScope.launch {
            if (enabled) {
                // Enable: chiama il scheduler con la frequenza corrente
                scheduleAutoBackupUseCase(_state.value.autoBackupFrequency.intervalDays).getOrThrow()
            } else {
                // Disable: cancella il lavoro schedulato
                cancelAutoBackupUseCase().getOrThrow()
            }
            settingsRepositoryRef.setAutoBackupEnabled(enabled)
        }
    }

    private fun onAutoBackupFolderSelected(uriString: String) {
        logDebug("Auto backup folder selected: $uriString")
        viewModelScope.launch {
            // Persisti URI, abilita backup, e schedula il lavoro
            settingsRepositoryRef.setAutoBackupFolderUri(uriString)
            settingsRepositoryRef.setAutoBackupEnabled(true)
            scheduleAutoBackupUseCase(_state.value.autoBackupFrequency.intervalDays).getOrThrow()
        }
    }

    private fun setBackupFrequency(frequency: BackupFrequency) {
        analyticsManager.logEvent(Events.BACKUP_FREQUENCY_CHANGED, Bundle().apply { putString(Params.FREQUENCY, frequency.name) })
        logDebug("Setting backup frequency: $frequency")
        viewModelScope.launch {
            settingsRepositoryRef.setBackupFrequency(frequency)
            // Se il backup è abilitato, re-schedula con il nuovo intervallo
            if (_state.value.autoBackupEnabled) {
                scheduleAutoBackupUseCase(frequency.intervalDays).getOrThrow()
            }
        }
    }

    private fun onAutoBackupFolderSelectionCancelled() {
        logDebug("Auto backup folder selection cancelled")
        // No-op: il toggle rimane OFF, niente è stato persistito
    }

    private fun showDeleteConfirmDialog() {
        _state.update { it.copy(showDeleteConfirmDialog = true) }
    }

    private fun dismissDeleteConfirmDialog() {
        _state.update { it.copy(showDeleteConfirmDialog = false) }
    }

    private fun dismissDeleteSuccessDialog() {
        _state.update {
            it.copy(
                showDeleteSuccessDialog = false,
                deleteResult = DeleteResult.Idle,
            )
        }
    }

    private fun showResetPreferencesDialog() {
        _state.update { it.copy(showResetPreferencesDialog = true) }
    }

    private fun dismissResetPreferencesDialog() {
        _state.update { it.copy(showResetPreferencesDialog = false) }
    }

    private fun dismissBackupSuccessDialog() {
        _state.update {
            it.copy(
                showBackupSuccessDialog = false,
                backupResult = BackupResult.Idle,
            )
        }
    }

    private fun dismissBackupErrorDialog() {
        _state.update {
            it.copy(
                showBackupErrorDialog = false,
                backupResult = BackupResult.Idle,
                backupErrorMessage = "",
            )
        }
    }

    private fun dismissRestoreSuccessDialog() {
        _state.update {
            it.copy(
                showRestoreSuccessDialog = false,
                restoreResult = RestoreOperationResult.Idle,
                restoreSuccessInfo = null,
            )
        }
    }

    private fun dismissRestoreErrorDialog() {
        _state.update {
            it.copy(
                showRestoreErrorDialog = false,
                restoreResult = RestoreOperationResult.Idle,
                restoreErrorMessage = "",
            )
        }
    }

    private fun onBackupFileSaved() {
        analyticsManager.logEvent(Events.BACKUP_FILE_SAVED)
        _state.update {
            it.copy(
                pendingBackupData = null,
                pendingBackupFileName = null,
                showBackupSuccessDialog = true,
            )
        }
        viewModelScope.launch {
            settingsRepositoryRef.setLastBackupTimestamp(System.currentTimeMillis())
        }
    }

    private fun clearPendingBackupRequest() {
        _state.update {
            it.copy(
                pendingBackupData = null,
                pendingBackupFileName = null,
            )
        }
    }

    private fun onBackupFileSaveError(message: String) {
        analyticsManager.logEvent(Events.BACKUP_FILE_SAVE_ERROR)
        _state.update {
            it.copy(
                pendingBackupData = null,
                pendingBackupFileName = null,
                backupResult = BackupResult.Error(message),
                backupErrorMessage = message,
                showBackupErrorDialog = true,
            )
        }
    }

    private fun onRestoreFileReadError(message: String) {
        analyticsManager.logEvent(Events.BACKUP_FILE_READ_ERROR)
        _state.update {
            it.copy(
                restoreResult = RestoreOperationResult.Error(message),
                restoreErrorMessage = message,
                showRestoreErrorDialog = true,
            )
        }
    }

    private fun deleteAllData() {
        logDebug("Deleting all data")
        viewModelScope.launch {
            try {
                deleteAllTransactionsUseCase()
                    .onSuccess {
                        deleteAllCategoriesUseCase().getOrThrow()
                        deleteAllRealBalanceEntriesUseCase().getOrThrow()
                        _state.update {
                            it.copy(
                                deleteResult = DeleteResult.Success,
                                showDeleteConfirmDialog = false,
                                showDeleteSuccessDialog = true,
                            )
                        }
                    }.onFailure { error ->
                        if (error is CancellationException) throw error
                        logError("Error deleting data: ${error.message}", error)
                        _state.update {
                            it.copy(
                                deleteResult =
                                    DeleteResult.Error(
                                        error.message ?: SettingsDataConstant.UNKNOWN_ERROR,
                                    ),
                                showDeleteConfirmDialog = false,
                            )
                        }
                    }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                logError("Error deleting data: ${error.message}", error)
                _state.update {
                    it.copy(
                        deleteResult =
                            DeleteResult.Error(
                                error.message ?: SettingsDataConstant.UNKNOWN_ERROR,
                            ),
                        showDeleteConfirmDialog = false,
                    )
                }
            }
        }
    }

    /**
     * Garantisce che [block] resti "percepibile" almeno per [SettingsDataConstant.MIN_LOADING_DURATION_MS]:
     * se l'operazione reale è più veloce, attende la differenza prima di restituire il risultato,
     * cosicché la dialog di caricamento non lampeggi troppo velocemente per essere notata.
     */
    private suspend fun <T> withMinimumLoadingDuration(block: suspend () -> T): T {
        val startTime = System.currentTimeMillis()
        val result = block()
        val remaining =
            SettingsDataConstant.MIN_LOADING_DURATION_MS - (System.currentTimeMillis() - startTime)
        if (remaining > 0) delay(remaining)
        return result
    }

    /** Job corrente di backup e ripristino: un nuovo evento sostituisce quello in corso. */
    private var backupJob: Job? = null
    private var restoreJob: Job? = null

    private fun createBackup() {
        logDebug("Creating backup")
        backupJob?.cancel()
        _state.update { it.copy(backupResult = BackupResult.Loading) }
        backupJob = viewModelScope.launch {
            val backupStartTime = System.currentTimeMillis()
            withMinimumLoadingDuration { createBackupUseCase() }
                .onSuccess { jsonString ->
                    val duration = System.currentTimeMillis() - backupStartTime
                    val fileSizeMb = jsonString.length.toDouble() / (1024 * 1024)
                    performanceTracker.trackBackupRestoreDuration(duration, fileSizeMb, operation = "backup")

                    val payloadToPersist =
                        if (_state.value.dataEncryptionEnabled) {
                            runCatching { BackupPayloadCipher.encrypt(jsonString) }
                                .getOrElse { error ->
                                    val message = error.message ?: SettingsDataConstant.UNKNOWN_ERROR
                                    _state.update {
                                        it.copy(
                                            backupResult = BackupResult.Error(message),
                                            backupErrorMessage = message,
                                            showBackupErrorDialog = true,
                                        )
                                    }
                                    return@onSuccess
                                }
                        } else {
                            jsonString
                        }

                    val timestamp =
                        SimpleDateFormat(
                            SettingsDataConstant.BACKUP_TIMESTAMP_PATTERN,
                            Locale.getDefault(),
                        ).format(Date())
                    _state.update {
                        it.copy(
                            backupResult = BackupResult.Success,
                            pendingBackupData = payloadToPersist,
                            pendingBackupFileName =
                                "${SettingsDataConstant.BACKUP_FILE_PREFIX}$timestamp${SettingsDataConstant.BACKUP_FILE_SUFFIX}",
                        )
                    }
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                    val duration = System.currentTimeMillis() - backupStartTime
                    val errorCode =
                        when {
                            error.message?.contains("permission") == true -> "permission_denied"
                            error.message?.contains("storage") == true -> "storage_error"
                            error.message?.contains("encrypt") == true -> "encryption_error"
                            else -> "backup_failed"
                        }
                    errorTracker.trackSyncError("backup_local", errorCode)
                    val message = error.message ?: SettingsDataConstant.UNKNOWN_ERROR
                    _state.update {
                        it.copy(
                            backupResult = BackupResult.Error(message),
                            backupErrorMessage = message,
                            showBackupErrorDialog = true,
                        )
                    }
                }
        }.also { job ->
            job.invokeOnCompletion { cause ->
                // Solo il job ancora corrente ripristina lo stato: un job sostituito non deve toccare il nuovo.
                if (cause is CancellationException && backupJob === job) {
                    _state.update { it.copy(backupResult = BackupResult.Idle) }
                }
            }
        }
    }

    private fun restoreBackup(jsonString: String) {
        logDebug("Restoring backup")
        restoreJob?.cancel()
        _state.update { it.copy(restoreResult = RestoreOperationResult.Loading) }
        val restoreStartTime = System.currentTimeMillis()

        val payloadToRestore =
            if (BackupPayloadCipher.isEncryptedPayload(jsonString)) {
                runCatching { BackupPayloadCipher.decrypt(jsonString) }
                    .onFailure { error ->
                        // ✅ Log API level info for diagnostics
                        logError("Decryption failed on API ${Build.VERSION.SDK_INT}: ${error.message}")
                        // Track decryption error
                        val errorCode =
                            when (error) {
                                is javax.crypto.BadPaddingException -> "wrong_password"
                                is java.security.InvalidKeyException -> "invalid_key"
                                is IllegalArgumentException -> "invalid_payload"
                                else -> "decryption_failed"
                            }
                        errorTracker.trackSyncError("restore_local", errorCode)
                    }.getOrElse { error ->
                        // ✅ Enhanced error message mapping
                        val message =
                            when (error) {
                                is IllegalArgumentException -> {
                                    when {
                                        error.message?.contains("another device") == true -> {
                                            "Questo backup è stato creato su un altro dispositivo. " +
                                                "I backup con crittografia device-bound non possono essere ripristinati su telefoni diversi. " +
                                                "Usa backup con password protetta (v1.8+) per trasferimenti tra dispositivi."
                                        }

                                        error.message?.contains("password-based") == true -> {
                                            "Questo backup richiede una password. Aggiorna all'app v1.8+ per ripristinare backup con password."
                                        }

                                        else -> "Payload di backup invalido o danneggiato"
                                    }
                                }

                                is javax.crypto.BadPaddingException -> {
                                    "Chiave di crittografia non corrisponde - password errata?"
                                }

                                is java.security.InvalidKeyException -> {
                                    "Chiave di crittografia non valida"
                                }

                                else -> {
                                    error.message ?: SettingsDataConstant.UNKNOWN_ERROR
                                }
                            }
                        _state.update {
                            it.copy(
                                restoreResult = RestoreOperationResult.Error(message),
                                restoreErrorMessage = message,
                                showRestoreErrorDialog = true,
                            )
                        }
                        return
                    }
            } else {
                jsonString
            }

        restoreJob = viewModelScope.launch {
            withMinimumLoadingDuration { restoreBackupUseCase(payloadToRestore) }
                .onSuccess { result ->
                    val duration = System.currentTimeMillis() - restoreStartTime
                    val fileSizeMb = payloadToRestore.length.toDouble() / (1024 * 1024)
                    performanceTracker.trackBackupRestoreDuration(duration, fileSizeMb, operation = "restore")

                    _state.update {
                        it.copy(
                            restoreResult =
                                RestoreOperationResult.Success(
                                    transactions = result.transactionsRestored,
                                    categories = result.categoriesRestored,
                                ),
                            restoreSuccessInfo =
                                RestoreSuccessInfo(
                                    transactions = result.transactionsRestored,
                                    categories = result.categoriesRestored,
                                ),
                            showRestoreSuccessDialog = true,
                        )
                    }
                    settingsRepositoryRef.setLastRestoreTimestamp(System.currentTimeMillis())
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                    val errorCode =
                        when {
                            error.message?.contains("permission") == true -> "permission_denied"
                            error.message?.contains("invalid") == true -> "invalid_data"
                            error.message?.contains("schema") == true -> "schema_mismatch"
                            error.message?.contains("database") == true -> "database_error"
                            else -> "restore_failed"
                        }
                    errorTracker.trackSyncError("restore_local", errorCode)
                    val message = error.message ?: SettingsDataConstant.UNKNOWN_ERROR
                    _state.update {
                        it.copy(
                            restoreResult = RestoreOperationResult.Error(message),
                            restoreErrorMessage = message,
                            showRestoreErrorDialog = true,
                        )
                    }
                }
        }.also { job ->
            job.invokeOnCompletion { cause ->
                if (cause is CancellationException && restoreJob === job) {
                    _state.update { it.copy(restoreResult = RestoreOperationResult.Idle) }
                }
            }
        }
    }

    private fun resetAllPreferences() {
        logDebug("Resetting all preferences")
        viewModelScope.launch {
            settingsRepositoryRef.resetAllPreferences()
            _state.update { it.copy(showResetPreferencesDialog = false) }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Google Drive Backup (Phase 2)
    // ─────────────────────────────────────────────────────────────────────────────

    /**
     * Cambia la destinazione del backup automatico (LOCAL ↔ GOOGLE_DRIVE).
     *
     * **Logica**:
     * - Se cambio a GOOGLE_DRIVE e l'utente non è loggato, mostra il dialog di sign-in
     * - Se cambio a LOCAL, disabilita il dialog di sign-in
     * - Persiste la destinazione in SettingsRepository
     */
    private fun setAutoBackupDestination(destination: BackupDestination) {
        analyticsManager.logEvent(Events.AUTO_BACKUP_DESTINATION_CHANGED, Bundle().apply { putString(Params.DESTINATION, destination.name) })
        logDebug("Setting auto backup destination: $destination")
        viewModelScope.launch {
            when (destination) {
                BackupDestination.LOCAL -> {
                    // Seleziona LOCAL: persisti e chiudi dialog se aperto
                    settingsRepositoryRef.setAutoBackupDestination(BackupDestination.LOCAL)
                    _state.update { it.copy(showGoogleSignInDialog = false) }
                }

                BackupDestination.GOOGLE_DRIVE -> {
                    if (!isDriveAvailableUseCase().getOrThrow()) {
                        logDebug("Google Drive not available in this build — keeping LOCAL")
                        return@launch
                    }
                    // Seleziona GOOGLE_DRIVE: verifica se già autorizzato
                    val isSignedIn = isDriveConnectedUseCase().getOrThrow()
                    if (!isSignedIn) {
                        // Non loggato: mostra dialog di sign-in
                        logDebug("User not signed in with Google — showing sign-in dialog")
                        _state.update { it.copy(showGoogleSignInDialog = true) }
                    } else {
                        // Già loggato: persisti subito
                        logDebug("User already signed in — setting destination to GOOGLE_DRIVE")
                        settingsRepositoryRef.setAutoBackupDestination(BackupDestination.GOOGLE_DRIVE)
                    }
                }
            }
        }
    }

    /**
     * Avvia l'autorizzazione a Google Drive (solo scope `drive.file`).
     *
     * Se serve il consenso, il PendingIntent va in [SettingsDataState.pendingDriveConsent]:
     * la UI lo lancia e il risultato torna con [SettingsDataEvent.DriveConsentResultEvent].
     */
    private fun initiateGoogleSignIn() {
        logDebug("Initiating Google Drive authorization")
        _state.update { it.copy(googleDriveSignInLoading = true) }
        viewModelScope.launch {
            try {
                handleAuthOutcome(authorizeDriveUseCase().getOrThrow())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleGoogleSignInError(e)
            }
        }
    }

    /** Completa il consenso Drive con il risultato dell'Activity di consenso. */
    private fun completeDriveConsent(data: Intent?) {
        _state.update { it.copy(pendingDriveConsent = null, googleDriveSignInLoading = true) }
        viewModelScope.launch {
            try {
                handleAuthOutcome(completeDriveConsentUseCase(data).getOrThrow())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleGoogleSignInError(e)
            }
        }
    }

    private suspend fun handleAuthOutcome(outcome: DriveAuthOutcome) {
        when (outcome) {
            is DriveAuthOutcome.Authorized -> handleGoogleSignInSuccess()
            is DriveAuthOutcome.ConsentRequired ->
                _state.update {
                    it.copy(pendingDriveConsent = outcome.pendingIntent, googleDriveSignInLoading = false)
                }
            is DriveAuthOutcome.Failed -> handleGoogleSignInError(Exception(outcome.message))
        }
    }

    /**
     * Autorizzazione riuscita: imposta la destinazione a GOOGLE_DRIVE, chiude il dialog
     * e riprogramma il backup automatico se attivo.
     */
    private suspend fun handleGoogleSignInSuccess() {
        analyticsManager.logEvent(Events.GOOGLE_DRIVE_SIGNED_IN)
        logDebug("Google Drive authorization successful")
        try {
            settingsRepositoryRef.setAutoBackupDestination(BackupDestination.GOOGLE_DRIVE)
            _state.update {
                it.copy(
                    isGoogleDriveSignedIn = true,
                    autoBackupDestination = BackupDestination.GOOGLE_DRIVE,
                    showGoogleSignInDialog = false,
                    googleDriveSignInLoading = false,
                    pendingDriveConsent = null,
                )
            }
            if (_state.value.autoBackupEnabled) {
                scheduleAutoBackupUseCase(_state.value.autoBackupFrequency.intervalDays).getOrThrow()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logError("Error handling Drive authorization: ${e.message}", e)
            handleGoogleSignInError(e)
        }
    }

    /** Autorizzazione fallita: torna su LOCAL e chiude il dialog (l'utente può ritentare). */
    private suspend fun handleGoogleSignInError(error: Exception) {
        logError("Google Drive authorization error: ${error.message}", error)
        _state.update {
            it.copy(
                autoBackupDestination = BackupDestination.LOCAL,
                showGoogleSignInDialog = false,
                googleDriveSignInLoading = false,
                pendingDriveConsent = null,
            )
        }
    }

    /**
     * Disconnette Google Drive: cancella il token locale e ripristina la destinazione LOCAL.
     */
    private fun signOutFromGoogle() {
        logDebug("Disconnecting Google Drive")
        viewModelScope.launch {
            try {
                disconnectDriveUseCase().getOrThrow()
                settingsRepositoryRef.setAutoBackupDestination(BackupDestination.LOCAL)
                _state.update {
                    it.copy(
                        isGoogleDriveSignedIn = false,
                        autoBackupDestination = BackupDestination.LOCAL,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError("Error disconnecting Google Drive: ${e.message}", e)
            }
        }
    }

    /** Chiude il dialog di autorizzazione senza azioni; la destinazione resta LOCAL. */
    private fun dismissGoogleSignInDialog() {
        logDebug("Dismissing Google Drive dialog")
        _state.update {
            it.copy(
                showGoogleSignInDialog = false,
                googleDriveSignInLoading = false,
                pendingDriveConsent = null,
                autoBackupDestination = BackupDestination.LOCAL,
            )
        }
    }
}
