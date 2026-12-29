package com.antcashmanager.android.ui.screen.settings.dataManagement.view

import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestorePage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.dialog.BlockingProgressDialog
import com.antcashmanager.android.ui.components.layout.rememberAdaptiveLayoutInfo
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.settings.dataManagement.BackupResult
import com.antcashmanager.android.ui.screen.settings.dataManagement.RestoreOperationResult
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataConstant
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataEvent
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataState
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.BackupDestination
import com.antcashmanager.domain.model.BackupFrequency
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsDataContent(
    state: SettingsDataState = SettingsDataState(),
    onDeleteAllData: () -> Unit = {},
    onCreateBackup: () -> Unit = {},
    onRestoreBackup: (String) -> Unit = {},
    onResetAllPreferences: () -> Unit = {},
    onShowDeleteConfirmDialog: () -> Unit = {},
    onDismissDeleteConfirmDialog: () -> Unit = {},
    onDismissDeleteSuccessDialog: () -> Unit = {},
    onShowResetPreferencesDialog: () -> Unit = {},
    onDismissResetPreferencesDialog: () -> Unit = {},
    onDismissBackupSuccessDialog: () -> Unit = {},
    onDismissBackupErrorDialog: () -> Unit = {},
    onDismissRestoreSuccessDialog: () -> Unit = {},
    onDismissRestoreErrorDialog: () -> Unit = {},
    onBackupFileSaved: () -> Unit = {},
    onBackupFileSaveError: (String) -> Unit = {},
    onRestoreFileReadError: (String) -> Unit = {},
    onClearPendingBackupRequest: () -> Unit = {},
    onDataEncryptionEnabledChange: (Boolean) -> Unit = {},
    onSuggestionsEnabledChange: (Boolean) -> Unit = {},
    onShowDeleteSuggestionsDialog: () -> Unit = {},
    onDismissDeleteSuggestionsDialog: () -> Unit = {},
    onDeleteAllSuggestions: () -> Unit = {},
    onAutoBackupEnabledChange: (Boolean) -> Unit = {},
    onAutoBackupFolderSelected: (String) -> Unit = {},
    onSelectBackupPath: () -> Unit = {},
    autoBackupEnabled: Boolean = false,
    autoBackupFolderUri: String? = null,
    autoBackupDestination: BackupDestination = BackupDestination.LOCAL,
    autoBackupFrequency: BackupFrequency = BackupFrequency.WEEKLY,
    isGoogleDriveSignedIn: Boolean = false,
    showGoogleSignInDialog: Boolean = false,
    googleDriveSignInLoading: Boolean = false,
    onAutoBackupDestinationChange: (BackupDestination) -> Unit = {},
    onAutoBackupFrequencyChange: (BackupFrequency) -> Unit = {},
    onGoogleSignInClick: () -> Unit = {},
    onGoogleSignOutClick: () -> Unit = {},
    onDismissGoogleSignInDialog: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onNavigateToImportWithAI: () -> Unit = {},
    onLogAiImportOpened: () -> Unit = {},
    onEvent: (SettingsDataEvent) -> Unit = {},
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val filePickerUnavailableMessage =
        stringResource(R.string.settings_data_file_picker_unavailable)
    val adaptiveLayoutInfo = rememberAdaptiveLayoutInfo()
    val handleDataEncryptionEnabledChange: (Boolean) -> Unit = { enabled ->
        onDataEncryptionEnabledChange(enabled)
    }
    val handleSuggestionsEnabledChange: (Boolean) -> Unit = { enabled ->
        onSuggestionsEnabledChange(enabled)
    }
    val backupLauncher =
        if (isPreview) {
            null
        } else {
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json"),
            ) { uri ->
                if (uri == null) {
                    onClearPendingBackupRequest()
                    return@rememberLauncherForActivityResult
                }

                val jsonData = state.pendingBackupData
                if (jsonData.isNullOrBlank()) {
                    onBackupFileSaveError(SettingsDataConstant.UNKNOWN_ERROR)
                    return@rememberLauncherForActivityResult
                }

                try {
                    val outputStream =
                        context.contentResolver.openOutputStream(uri)
                            ?: throw IllegalStateException("Unable to open destination file")

                    outputStream.use { stream ->
                        stream.write(jsonData.toByteArray(StandardCharsets.UTF_8))
                        stream.flush()
                    }

                    onBackupFileSaved()
                } catch (e: CancellationException) {
                    throw e
                } catch (error: Exception) {
                    onBackupFileSaveError(error.message ?: SettingsDataConstant.UNKNOWN_ERROR)
                }
            }
        }

    LaunchedEffect(state.pendingBackupFileName) {
        state.pendingBackupFileName?.let { fileName ->
            if (backupLauncher != null) {
                backupLauncher.launch(fileName)
            } else {
                onBackupFileSaveError(filePickerUnavailableMessage)
            }
        }
    }

    // Helper function to read backup file with charset fallback
    fun readBackupFileContent(
        inputStream: java.io.InputStream,
        fileName: String?,
    ): String? =
        try {
            // Attempt 1: UTF-8 (standard)
            inputStream.bufferedReader(StandardCharsets.UTF_8).use { reader ->
                reader.readText()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Attempt 2: ISO-8859-1 (fallback for legacy files)
            try {
                inputStream.bufferedReader(StandardCharsets.ISO_8859_1).use { reader ->
                    reader.readText()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (iso8859e: Exception) {
                // Attempt 3: System default charset (last resort)
                try {
                    inputStream.bufferedReader().use { reader ->
                        reader.readText()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (fallbackError: Exception) {
                    onEvent(SettingsDataEvent.LogBackupFileReadCharsetErrorEvent)
                    onRestoreFileReadError(
                        "Impossibile leggere il file: ${fallbackError.message ?: "Charset error"}",
                    )
                    null
                }
            }
        }

    val restoreLauncher =
        if (isPreview) {
            null
        } else {
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument(),
            ) { uri ->
                if (uri == null) return@rememberLauncherForActivityResult
                onEvent(SettingsDataEvent.LogRestoreFileSelectedEvent)

                try {
                    val inputStream =
                        context.contentResolver.openInputStream(uri)
                            ?: throw IllegalStateException("Unable to open selected backup file")

                    // ✅ Use new function with charset fallback
                    val payload =
                        readBackupFileContent(inputStream, uri.lastPathSegment)
                            ?: return@rememberLauncherForActivityResult

                    if (payload.isBlank()) {
                        throw IllegalArgumentException("Selected backup file is empty")
                    }

                    onRestoreBackup(payload)
                } catch (e: CancellationException) {
                    throw e
                } catch (error: Exception) {
                    onRestoreFileReadError(error.message ?: SettingsDataConstant.UNKNOWN_ERROR)
                }
            }
        }

    // Launcher per il permesso POST_NOTIFICATIONS (API 33+) — dichiarare prima del folderPickerLauncher
    val notificationPermissionLauncher =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPreview) {
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { isGranted ->
                // L'esito è ignorato: il backup funziona comunque, le notifiche di fallimento
                // degenerano gracefully se il permesso non è concesso
                if (isGranted) {
                    onEvent(SettingsDataEvent.LogNotificationPermissionGrantedEvent)
                }
            }
        } else {
            null
        }

    // Launcher per il picker della cartella di backup automatico (SAF)
    val folderPickerLauncher =
        if (isPreview) {
            null
        } else {
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocumentTree(),
            ) { uri ->
                if (uri == null) {
                    // Utente ha annullato: il toggle rimane OFF, niente viene persistito
                    return@rememberLauncherForActivityResult
                }

                // Utente ha selezionato una cartella: persisti il permesso e il URI
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Se takePersistableUriPermission fallisce, continua comunque
                    // (il permesso potrebbe non essere necessario su alcuni device)
                }

                onAutoBackupFolderSelected(uri.toString())
                onEvent(SettingsDataEvent.LogAutoBackupFolderSelectedEvent)

                // Opzionale: richiedi il permesso POST_NOTIFICATIONS su API 33+ dopo il folder
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher?.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

    // Logica per gestire il toggle del backup automatico
    val handleAutoBackupToggle: (Boolean) -> Unit = { enabled ->
        if (enabled && autoBackupFolderUri.isNullOrBlank()) {
            // Se abilita senza URI: apri il folder picker
            folderPickerLauncher?.launch(null)
        } else {
            // Se disabilita o URI già esiste: applica direttamente
            onAutoBackupEnabledChange(enabled)
        }
    }

    Scaffold(
        modifier = Modifier.testTag("settings_data_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { AppText(stringResource(R.string.settings_data_management)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (adaptiveLayoutInfo.isCompact) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start =
                            innerPadding.calculateStartPadding(LayoutDirection.Ltr) +
                                SettingsDataConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                        top = innerPadding.calculateTopPadding() + SettingsDataConstant.CONTENT_TOP_PADDING_DP.dp,
                        end =
                            innerPadding.calculateEndPadding(LayoutDirection.Ltr) +
                                SettingsDataConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                        bottom =
                            innerPadding.calculateBottomPadding() + SettingsDataConstant.CONTENT_BOTTOM_PADDING_DP.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(SettingsDataConstant.CARD_SPACING_DP.dp),
            ) {
                item {
                    DataManagementSection(
                        lastBackupTimestamp = state.lastBackupTimestamp,
                        lastRestoreTimestamp = state.lastRestoreTimestamp,
                        onCreateBackup = {
                            onEvent(SettingsDataEvent.LogBackupCreateRequestedEvent)
                            onCreateBackup()
                        },
                        onRestoreBackup = {
                            if (restoreLauncher != null) {
                                onEvent(SettingsDataEvent.LogRestoreOpenRequestedEvent)
                                restoreLauncher.launch(
                                    arrayOf(
                                        "application/json", // Standard JSON
                                        "application/backup", // Custom MIME type for .backup
                                        "text/plain", // Generic text file
                                        "text/json", // JSON as text
                                        "*/*", // Fallback: accept any file type
                                    ),
                                )
                            } else {
                                onRestoreFileReadError(filePickerUnavailableMessage)
                            }
                        },
                        onShowResetPreferencesDialog = onShowResetPreferencesDialog,
                        onShowDeleteConfirmDialog = onShowDeleteConfirmDialog,
                        autoBackupEnabled = state.autoBackupEnabled,
                        autoBackupFolderUri = state.autoBackupFolderUri,
                        autoBackupDestination = autoBackupDestination,
                        autoBackupFrequency = autoBackupFrequency,
                        googleDriveFolderId = state.googleDriveFolderId,
                        isGoogleDriveSignedIn = isGoogleDriveSignedIn,
                        onAutoBackupEnabledChange = handleAutoBackupToggle,
                        onAutoBackupDestinationChange = onAutoBackupDestinationChange,
                        onAutoBackupFrequencyChange = onAutoBackupFrequencyChange,
                        onGoogleSignInClick = onGoogleSignInClick,
                        onGoogleSignOutClick = onGoogleSignOutClick,
                        onSelectBackupPathAction = {
                            onSelectBackupPath()
                            folderPickerLauncher?.launch(null)
                        },
                    )
                }

                item {
                    SecuritySection(
                        dataEncryptionEnabled = state.dataEncryptionEnabled,
                        onDataEncryptionEnabledChange = handleDataEncryptionEnabledChange,
                    )
                }

                item {
                    SuggestionsSection(
                        suggestionsEnabled = state.suggestionsEnabled,
                        onSuggestionsEnabledChange = handleSuggestionsEnabledChange,
                        onShowDeleteSuggestionsDialog = onShowDeleteSuggestionsDialog,
                    )
                }

                item {
                    AiImportSection(onNavigateToImportWithAI = onNavigateToImportWithAI, onLogAiImportOpened = onLogAiImportOpened)
                }
            }
        } else {
            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start =
                                innerPadding.calculateStartPadding(LayoutDirection.Ltr) +
                                    SettingsDataConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                            top = innerPadding.calculateTopPadding() + SettingsDataConstant.CONTENT_TOP_PADDING_DP.dp,
                            end =
                                innerPadding.calculateEndPadding(LayoutDirection.Ltr) +
                                    SettingsDataConstant.CONTENT_HORIZONTAL_PADDING_DP.dp,
                            bottom =
                                innerPadding.calculateBottomPadding() +
                                    SettingsDataConstant.CONTENT_BOTTOM_PADDING_DP.dp,
                        )
                        .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(SettingsDataConstant.TABLET_COLUMNS_SPACING_DP.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(SettingsDataConstant.CARD_SPACING_DP.dp),
                ) {
                    DataManagementSection(
                        lastBackupTimestamp = state.lastBackupTimestamp,
                        lastRestoreTimestamp = state.lastRestoreTimestamp,
                        onCreateBackup = {
                            onEvent(SettingsDataEvent.LogBackupCreateRequestedEvent)
                            onCreateBackup()
                        },
                        onRestoreBackup = {
                            if (restoreLauncher != null) {
                                onEvent(SettingsDataEvent.LogRestoreOpenRequestedEvent)
                                restoreLauncher.launch(
                                    arrayOf(
                                        "application/json", // Standard JSON
                                        "application/backup", // Custom MIME type for .backup
                                        "text/plain", // Generic text file
                                        "text/json", // JSON as text
                                        "*/*", // Fallback: accept any file type
                                    ),
                                )
                            } else {
                                onRestoreFileReadError(filePickerUnavailableMessage)
                            }
                        },
                        onShowResetPreferencesDialog = onShowResetPreferencesDialog,
                        onShowDeleteConfirmDialog = onShowDeleteConfirmDialog,
                        autoBackupEnabled = state.autoBackupEnabled,
                        autoBackupFolderUri = state.autoBackupFolderUri,
                        autoBackupDestination = autoBackupDestination,
                        googleDriveFolderId = state.googleDriveFolderId,
                        isGoogleDriveSignedIn = isGoogleDriveSignedIn,
                        onAutoBackupEnabledChange = handleAutoBackupToggle,
                        onAutoBackupDestinationChange = onAutoBackupDestinationChange,
                        onGoogleSignInClick = onGoogleSignInClick,
                        onGoogleSignOutClick = onGoogleSignOutClick,
                        onSelectBackupPathAction = {
                            onSelectBackupPath()
                            folderPickerLauncher?.launch(null)
                        },
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(SettingsDataConstant.CARD_SPACING_DP.dp),
                ) {
                    SecuritySection(
                        dataEncryptionEnabled = state.dataEncryptionEnabled,
                        onDataEncryptionEnabledChange = handleDataEncryptionEnabledChange,
                    )
                    SuggestionsSection(
                        suggestionsEnabled = state.suggestionsEnabled,
                        onSuggestionsEnabledChange = handleSuggestionsEnabledChange,
                        onShowDeleteSuggestionsDialog = onShowDeleteSuggestionsDialog,
                    )
                    AiImportSection(onNavigateToImportWithAI = onNavigateToImportWithAI, onLogAiImportOpened = onLogAiImportOpened)
                }
            }
        }
    }

    if (state.showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteConfirmDialog,
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { AppText(stringResource(R.string.dialog_delete_all_title)) },
            text = { AppText(stringResource(R.string.dialog_delete_all_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(SettingsDataEvent.LogDeleteAllDataConfirmedEvent)
                        onDeleteAllData()
                    },
                ) {
                    AppText(
                        stringResource(R.string.dialog_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteConfirmDialog) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    if (state.showDeleteSuccessDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteSuccessDialog,
            title = { AppText(stringResource(R.string.dialog_data_deleted)) },
            text = { AppText(stringResource(R.string.dialog_data_deleted_message)) },
            confirmButton = {
                TextButton(onClick = onDismissDeleteSuccessDialog) {
                    AppText(stringResource(R.string.dialog_ok))
                }
            },
        )
    }

    if (state.showBackupSuccessDialog) {
        AlertDialog(
            onDismissRequest = onDismissBackupSuccessDialog,
            title = { AppText(stringResource(R.string.backup_success_title)) },
            text = { AppText(stringResource(R.string.backup_success_message)) },
            confirmButton = {
                TextButton(onClick = onDismissBackupSuccessDialog) {
                    AppText(stringResource(R.string.dialog_ok))
                }
            },
        )
    }

    if (state.showBackupErrorDialog) {
        AlertDialog(
            onDismissRequest = onDismissBackupErrorDialog,
            title = { AppText(stringResource(R.string.backup_error_title)) },
            text = {
                AppText(
                    stringResource(
                        R.string.backup_error_message,
                        state.backupErrorMessage,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissBackupErrorDialog) {
                    AppText(stringResource(R.string.dialog_ok))
                }
            },
        )
    }

    if (state.showRestoreSuccessDialog) {
        AlertDialog(
            onDismissRequest = onDismissRestoreSuccessDialog,
            title = { AppText(stringResource(R.string.restore_success_title)) },
            text = {
                state.restoreSuccessInfo?.let { info ->
                    AppText(
                        stringResource(
                            R.string.restore_success_message,
                            info.transactions,
                            info.categories,
                        ),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissRestoreSuccessDialog) {
                    AppText(stringResource(R.string.dialog_ok))
                }
            },
        )
    }

    if (state.showRestoreErrorDialog) {
        AlertDialog(
            onDismissRequest = onDismissRestoreErrorDialog,
            title = { AppText(stringResource(R.string.restore_error_title)) },
            text = {
                AppText(
                    stringResource(
                        R.string.restore_error_message,
                        state.restoreErrorMessage,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissRestoreErrorDialog) {
                    AppText(stringResource(R.string.dialog_ok))
                }
            },
        )
    }

    if (state.showResetPreferencesDialog) {
        AlertDialog(
            onDismissRequest = onDismissResetPreferencesDialog,
            icon = {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { AppText(stringResource(R.string.dialog_reset_preferences_title)) },
            text = {
                AppText(
                    stringResource(R.string.dialog_reset_preferences_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(SettingsDataEvent.LogResetPreferencesConfirmedEvent)
                        onResetAllPreferences()
                    },
                ) {
                    AppText(
                        stringResource(R.string.dialog_reset),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissResetPreferencesDialog) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    if (state.showDeleteSuggestionsDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteSuggestionsDialog,
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { AppText(stringResource(R.string.dialog_delete_suggestions_title)) },
            text = {
                AppText(
                    stringResource(R.string.dialog_delete_suggestions_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(SettingsDataEvent.LogDeleteSuggestionsConfirmedEvent)
                        onDeleteAllSuggestions()
                    },
                ) {
                    AppText(
                        stringResource(R.string.dialog_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteSuggestionsDialog) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    if (state.backupResult is BackupResult.Loading) {
        BlockingProgressDialog(
            message = stringResource(R.string.backup_in_progress_message),
            icon = Icons.Default.Backup,
        )
    }

    if (state.restoreResult is RestoreOperationResult.Loading) {
        BlockingProgressDialog(
            message = stringResource(R.string.restore_in_progress_message),
            icon = Icons.Default.RestorePage,
        )
    }

    // ── Google Sign-In Dialog ──
    if (showGoogleSignInDialog) {
        AlertDialog(
            onDismissRequest = onDismissGoogleSignInDialog,
            icon = {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            title = { AppText(stringResource(R.string.settings_auto_backup_google_drive_sign_in_title)) },
            text = { AppText(stringResource(R.string.settings_auto_backup_google_drive_sign_in_message)) },
            confirmButton = {
                TextButton(onClick = onGoogleSignInClick) {
                    AppText(stringResource(R.string.settings_auto_backup_google_drive_sign_in))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissGoogleSignInDialog) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    // ── Google Sign-In Loading ──
    if (googleDriveSignInLoading) {
        BlockingProgressDialog(
            message = stringResource(R.string.settings_auto_backup_google_drive_signing_in),
            icon = Icons.Default.CloudUpload,
        )
    }
}

@Preview(showBackground = true, name = "SettingsDataContent - Light")
@Composable
private fun SettingsDataContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SettingsDataContent(
            state = SettingsDataState(autoBackupEnabled = true, dataEncryptionEnabled = true, suggestionsEnabled = true),
        )
    }
}

@Preview(showBackground = true, name = "SettingsDataContent - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsDataContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SettingsDataContent(
            state = SettingsDataState(autoBackupEnabled = true, dataEncryptionEnabled = true, suggestionsEnabled = true),
        )
    }
}

@Preview(showBackground = true, name = "SettingsDataContent - 2x", fontScale = 2.0f)
@Composable
private fun SettingsDataContentLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SettingsDataContent(
            state = SettingsDataState(autoBackupEnabled = true, dataEncryptionEnabled = true, suggestionsEnabled = true),
        )
    }
}
