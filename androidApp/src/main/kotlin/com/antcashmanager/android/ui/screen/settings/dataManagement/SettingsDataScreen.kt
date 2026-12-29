package com.antcashmanager.android.ui.screen.settings.dataManagement

import androidx.compose.ui.tooling.preview.Preview
import android.content.res.Configuration
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.antcashmanager.android.navigation.navigateToImportWithAI
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.screen.settings.dataManagement.view.SettingsDataContent
import org.koin.androidx.compose.koinViewModel
import androidx.navigation.compose.rememberNavController

/**
 * Route: binds [SettingsDataViewModel] from Koin and owns the Google Drive consent launcher,
 * which is an Activity concern. Forwards state and events to [SettingsDataScreen].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDataRoute(navController: NavController) {
    val viewModel: SettingsDataViewModel = koinViewModel()

    val state by viewModel.state.collectAsStateWithLifecycle()

    val onEvent = viewModel::emitEvent

    // Consenso Google Drive: il ViewModel fornisce il PendingIntent, il risultato torna come evento
    val driveConsentLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            onEvent(SettingsDataEvent.DriveConsentResultEvent(result.data))
        }
    LaunchedEffect(state.pendingDriveConsent) {
        state.pendingDriveConsent?.let { pending ->
            driveConsentLauncher.launch(IntentSenderRequest.Builder(pending.intentSender).build())
        }
    }

    SettingsDataScreen(state = state, onEvent = onEvent, navController = navController)
}

/** Stateless data management screen: all data comes from [state], all actions go to [onEvent]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsDataScreen(
    state: SettingsDataState,
    onEvent: (SettingsDataEvent) -> Unit,
    navController: NavController,
) {
    SettingsDataContent(
        state = state,
        onDeleteAllData = { onEvent(SettingsDataEvent.DeleteAllDataEvent) },
        onCreateBackup = { onEvent(SettingsDataEvent.CreateBackupEvent) },
        onRestoreBackup = { json -> onEvent(SettingsDataEvent.RestoreBackupEvent(json)) },
        onResetAllPreferences = { onEvent(SettingsDataEvent.ResetAllPreferencesEvent) },
        onShowDeleteConfirmDialog = { onEvent(SettingsDataEvent.ShowDeleteConfirmDialogEvent) },
        onDismissDeleteConfirmDialog = { onEvent(SettingsDataEvent.DismissDeleteConfirmDialogEvent) },
        onDismissDeleteSuccessDialog = { onEvent(SettingsDataEvent.DismissDeleteSuccessDialogEvent) },
        onShowResetPreferencesDialog = { onEvent(SettingsDataEvent.ShowResetPreferencesDialogEvent) },
        onDismissResetPreferencesDialog = { onEvent(SettingsDataEvent.DismissResetPreferencesDialogEvent) },
        onDismissBackupSuccessDialog = { onEvent(SettingsDataEvent.DismissBackupSuccessDialogEvent) },
        onDismissBackupErrorDialog = { onEvent(SettingsDataEvent.DismissBackupErrorDialogEvent) },
        onDismissRestoreSuccessDialog = { onEvent(SettingsDataEvent.DismissRestoreSuccessDialogEvent) },
        onDismissRestoreErrorDialog = { onEvent(SettingsDataEvent.DismissRestoreErrorDialogEvent) },
        onBackupFileSaved = { onEvent(SettingsDataEvent.OnBackupFileSavedEvent) },
        onBackupFileSaveError = { msg -> onEvent(SettingsDataEvent.OnBackupFileSaveErrorEvent(msg)) },
        onRestoreFileReadError = { msg -> onEvent(SettingsDataEvent.OnRestoreFileReadErrorEvent(msg)) },
        onClearPendingBackupRequest = { onEvent(SettingsDataEvent.ClearPendingBackupRequestEvent) },
        onDataEncryptionEnabledChange = { v -> onEvent(SettingsDataEvent.SetDataEncryptionEnabledEvent(v)) },
        onSuggestionsEnabledChange = { v -> onEvent(SettingsDataEvent.SetSuggestionsEnabledEvent(v)) },
        onShowDeleteSuggestionsDialog = { onEvent(SettingsDataEvent.ShowDeleteSuggestionsDialogEvent) },
        onDismissDeleteSuggestionsDialog = { onEvent(SettingsDataEvent.DismissDeleteSuggestionsDialogEvent) },
        onDeleteAllSuggestions = { onEvent(SettingsDataEvent.DeleteAllSuggestionsEvent) },
        onAutoBackupEnabledChange = { v -> onEvent(SettingsDataEvent.SetAutoBackupEnabledEvent(v)) },
        onAutoBackupFolderSelected = { uri -> onEvent(SettingsDataEvent.OnAutoBackupFolderSelectedEvent(uri)) },
        onSelectBackupPath = {},
        autoBackupEnabled = state.autoBackupEnabled,
        autoBackupFolderUri = state.autoBackupFolderUri,
        autoBackupDestination = state.autoBackupDestination,
        autoBackupFrequency = state.autoBackupFrequency,
        isGoogleDriveSignedIn = state.isGoogleDriveSignedIn,
        showGoogleSignInDialog = state.showGoogleSignInDialog,
        googleDriveSignInLoading = state.googleDriveSignInLoading,
        onAutoBackupDestinationChange = { d -> onEvent(SettingsDataEvent.SetAutoBackupDestinationEvent(d)) },
        onAutoBackupFrequencyChange = { f -> onEvent(SettingsDataEvent.SetBackupFrequencyEvent(f)) },
        onGoogleSignInClick = { onEvent(SettingsDataEvent.InitiateGoogleSignInEvent) },
        onGoogleSignOutClick = { onEvent(SettingsDataEvent.SignOutFromGoogleEvent) },
        onDismissGoogleSignInDialog = { onEvent(SettingsDataEvent.DismissGoogleSignInDialogEvent) },
        onNavigateBack = { navController.safePopBackStack() },
        onNavigateToImportWithAI = { navController.navigateToImportWithAI() },
        onLogAiImportOpened = { onEvent(SettingsDataEvent.LogAiImportSectionOpenedEvent) },
        onEvent = onEvent,
    )
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — SettingsDataScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "SettingsDataScreen - Light")
@Composable
private fun SettingsDataScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SettingsDataScreen(state = SettingsDataState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "SettingsDataScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsDataScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SettingsDataScreen(state = SettingsDataState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "SettingsDataScreen - 2x", fontScale = 2.0f)
@Composable
private fun SettingsDataScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SettingsDataScreen(state = SettingsDataState(), onEvent = {}, navController = rememberNavController())
    }
}
