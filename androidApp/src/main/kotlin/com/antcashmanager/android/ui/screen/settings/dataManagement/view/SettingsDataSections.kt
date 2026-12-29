package com.antcashmanager.android.ui.screen.settings.dataManagement.view

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestorePage
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.card.AppCard
import com.antcashmanager.android.ui.components.card.AppCardSectionHeader
import com.antcashmanager.android.ui.components.common.AppListItem
import com.antcashmanager.android.ui.components.common.AppRadioButton
import com.antcashmanager.android.ui.components.common.AppSwitch
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataConstant
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.BackupDestination
import com.antcashmanager.domain.model.BackupFrequency
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException

@Composable
internal fun DataManagementSection(
    lastBackupTimestamp: Long?,
    lastRestoreTimestamp: Long?,
    onCreateBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onShowResetPreferencesDialog: () -> Unit,
    onShowDeleteConfirmDialog: () -> Unit,
    autoBackupEnabled: Boolean = false,
    autoBackupFolderUri: String? = null,
    autoBackupDestination: BackupDestination = BackupDestination.LOCAL,
    autoBackupFrequency: BackupFrequency = BackupFrequency.WEEKLY,
    googleDriveFolderId: String? = null,
    isGoogleDriveSignedIn: Boolean = false,
    onAutoBackupEnabledChange: (Boolean) -> Unit = {},
    onAutoBackupDestinationChange: (BackupDestination) -> Unit = {},
    onAutoBackupFrequencyChange: (BackupFrequency) -> Unit = {},
    onGoogleSignInClick: () -> Unit = {},
    onGoogleSignOutClick: () -> Unit = {},
    onSelectBackupPathAction: () -> Unit = {},
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_data_management))
    VerticalSpacer(SpacingSize.XS)
    Column(verticalArrangement = Arrangement.spacedBy(SettingsDataConstant.CARD_SPACING_DP.dp)) {
        AppCard(
            title = stringResource(R.string.settings_backup),
            subtitle = stringResource(R.string.settings_backup_subtitle),
            leadingIcon = Icons.Default.Backup,
            iconBackgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
            onClick = onCreateBackup,
        )
        LastOperationLabel(
            timestamp = lastBackupTimestamp,
            labelRes = R.string.settings_last_backup_label,
            neverRes = R.string.settings_last_backup_never,
        )
        AppCard(
            title = stringResource(R.string.settings_restore),
            subtitle = stringResource(R.string.settings_restore_subtitle),
            leadingIcon = Icons.Default.RestorePage,
            iconBackgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
            onClick = onRestoreBackup,
        )
        LastOperationLabel(
            timestamp = lastRestoreTimestamp,
            labelRes = R.string.settings_last_restore_label,
            neverRes = R.string.settings_last_restore_never,
        )

        // ── Automatic Backup Card ──
        AppCard(
            title = stringResource(R.string.settings_auto_backup),
            subtitle = stringResource(R.string.settings_auto_backup_subtitle),
            leadingIcon = Icons.Default.Schedule,
            iconBackgroundColor = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            trailingContent = {
                AppSwitch(
                    checked = autoBackupEnabled,
                    onCheckedChange = onAutoBackupEnabledChange,
                )
            },
            onClick = { onAutoBackupEnabledChange(!autoBackupEnabled) },
        )

        // Frequency selector (only when enabled)
        if (autoBackupEnabled) {
            VerticalSpacer(SpacingSize.XXXS)
            AppText(
                text = stringResource(R.string.settings_auto_backup_frequency_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )
            BackupFrequency.entries.forEach { freq ->
                AppListItem(
                    headlineContent = { AppText(stringResource(freq.labelResId())) },
                    leadingContent = {
                        AppRadioButton(
                            selected = autoBackupFrequency == freq,
                            onClick = { onAutoBackupFrequencyChange(freq) },
                        )
                    },
                    modifier = Modifier.clickable {
                        onAutoBackupFrequencyChange(freq)
                    },
                )
            }
            VerticalSpacer(SpacingSize.XS)
        }

        // Backup Path section (only when enabled)
        if (autoBackupEnabled) {
            AutoBackupPathSection(
                destination = autoBackupDestination,
                autoBackupFolderUri = autoBackupFolderUri,
                googleDriveFolderId = googleDriveFolderId,
                isGoogleDriveConnected = isGoogleDriveSignedIn,
                onSelectBackupPath = onSelectBackupPathAction,
            )

            // Google Drive status section (only when Google Drive is configured)
            if (autoBackupDestination == BackupDestination.GOOGLE_DRIVE && isGoogleDriveSignedIn) {
                VerticalSpacer(SpacingSize.XS)
                AutoBackupGoogleDriveStatusSection()
            }
        }

        AppCard(
            title = stringResource(R.string.settings_reset_preferences),
            subtitle = stringResource(R.string.settings_reset_preferences_subtitle),
            leadingIcon = Icons.Default.Refresh,
            iconBackgroundColor = MaterialTheme.colorScheme.errorContainer,
            iconTint = MaterialTheme.colorScheme.onErrorContainer,
            showChevron = false,
            onClick = onShowResetPreferencesDialog,
        )
        AppCard(
            title = stringResource(R.string.settings_delete_all),
            subtitle = stringResource(R.string.settings_delete_all_subtitle),
            leadingIcon = Icons.Default.Delete,
            iconBackgroundColor = MaterialTheme.colorScheme.errorContainer,
            iconTint = MaterialTheme.colorScheme.onErrorContainer,
            showChevron = false,
            onClick = onShowDeleteConfirmDialog,
        )
    }
}

/**
 * Piccola label mostrata sotto le card di backup/ripristino con la data dell'ultima
 * operazione effettuata su questo device, o un messaggio "mai effettuato" se [timestamp] è null.
 */
@Composable
internal fun LastOperationLabel(
    timestamp: Long?,
    @StringRes labelRes: Int,
    @StringRes neverRes: Int,
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val text =
        if (timestamp != null) {
            stringResource(labelRes, dateFormat.format(Date(timestamp)))
        } else {
            stringResource(neverRes)
        }
    AppText(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 4.dp),
    )
}

@Composable
internal fun SecuritySection(
    dataEncryptionEnabled: Boolean,
    onDataEncryptionEnabledChange: (Boolean) -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_security))
    VerticalSpacer(SpacingSize.XS)
    AppCard(
        title = stringResource(R.string.settings_security_data_encryption),
        subtitle = stringResource(R.string.settings_security_data_encryption_subtitle),
        leadingIcon = Icons.Default.Refresh,
        trailingContent = {
            AppSwitch(
                checked = dataEncryptionEnabled,
                onCheckedChange = onDataEncryptionEnabledChange,
            )
        },
        onClick = { onDataEncryptionEnabledChange(!dataEncryptionEnabled) },
    )
}

@Composable
internal fun SuggestionsSection(
    suggestionsEnabled: Boolean,
    onSuggestionsEnabledChange: (Boolean) -> Unit,
    onShowDeleteSuggestionsDialog: () -> Unit,
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_suggestions))
    VerticalSpacer(SpacingSize.XS)
    Column(verticalArrangement = Arrangement.spacedBy(SettingsDataConstant.CARD_SPACING_DP.dp)) {
        AppCard(
            title = stringResource(R.string.settings_suggestions_enable),
            subtitle = stringResource(R.string.settings_suggestions_enable_subtitle),
            leadingIcon = Icons.Default.Lightbulb,
            trailingContent = {
                AppSwitch(
                    checked = suggestionsEnabled,
                    onCheckedChange = onSuggestionsEnabledChange,
                )
            },
            onClick = { onSuggestionsEnabledChange(!suggestionsEnabled) },
        )
        AppCard(
            title = stringResource(R.string.settings_suggestions_delete_all),
            subtitle = stringResource(R.string.settings_suggestions_delete_all_subtitle),
            leadingIcon = Icons.Default.DeleteSweep,
            iconBackgroundColor = MaterialTheme.colorScheme.errorContainer,
            iconTint = MaterialTheme.colorScheme.onErrorContainer,
            showChevron = false,
            onClick = onShowDeleteSuggestionsDialog,
        )
    }
}

/**
 * Sezione "Importa dati con AI": una singola card che apre la schermata dedicata, dove
 * l'utente può scaricare il file di struttura dati da fornire a un assistente AI esterno.
 */
@Composable
internal fun AiImportSection(
    onNavigateToImportWithAI: () -> Unit,
    onLogAiImportOpened: () -> Unit = {},
) {
    AppCardSectionHeader(title = stringResource(R.string.settings_data_ai_import_title))
    VerticalSpacer(SpacingSize.XS)
    AppCard(
        title = stringResource(R.string.settings_data_ai_import_title),
        subtitle = stringResource(R.string.settings_data_ai_import_subtitle),
        leadingIcon = Icons.Default.AutoAwesome,
        iconBackgroundColor = MaterialTheme.colorScheme.secondaryContainer,
        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
        onClick = {
            onLogAiImportOpened()
            onNavigateToImportWithAI()
        },
    )
}

@Composable
internal fun AutoBackupPathSection(
    destination: BackupDestination = BackupDestination.LOCAL,
    autoBackupFolderUri: String? = null,
    googleDriveFolderId: String? = null,
    isGoogleDriveConnected: Boolean = false,
    onSelectBackupPath: () -> Unit = {},
) {
    AppCard(
        title = stringResource(R.string.settings_auto_backup_path_button),
        subtitle = stringResource(R.string.settings_auto_backup_path_subtitle),
        leadingIcon = Icons.Default.FolderOpen,
        iconBackgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
        showChevron = true,
        onClick = onSelectBackupPath,
    )

    // Mostra il percorso selezionato in una label separata
    AutoBackupPathLabel(
        destination = destination,
        localFolderUri = autoBackupFolderUri,
        isGoogleDriveConnected = isGoogleDriveConnected,
    )
}

/**
 * Mostra il percorso selezionato per il backup automatico in una label separata.
 * Visualizza il nome finale della cartella (non l'URI completo) per backup locale,
 * oppure lo stato di connessione per backup su Google Drive.
 *
 * Esempi:
 * - "Percorso selezionato: AntCashManager/Backups" (LOCAL)
 * - "Percorso selezionato: Backup configurato per Google Drive" (GOOGLE_DRIVE)
 * - "Percorso selezionato: Nessuna cartella selezionata" (se null)
 */
@Composable
internal fun AutoBackupPathLabel(
    destination: BackupDestination = BackupDestination.LOCAL,
    localFolderUri: String? = null,
    isGoogleDriveConnected: Boolean = false,
) {
    val selectedPathText =
        formatAutoBackupPath(
            destination = destination,
            localFolderUri = localFolderUri,
            isGoogleDriveConnected = isGoogleDriveConnected,
        )
    val labelText = stringResource(R.string.settings_auto_backup_path_selected, selectedPathText)

    AppText(
        text = labelText,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 4.dp),
    )
}

/**
 * Mostra lo status di Google Drive quando il backup automatico è autorizzato.
 */
@Composable
internal fun AutoBackupGoogleDriveStatusSection() {
    AppCard(
        title = stringResource(R.string.settings_auto_backup_google_drive_configured),
        leadingIcon = Icons.Default.CloudUpload,
        iconBackgroundColor = MaterialTheme.colorScheme.secondaryContainer,
        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
        showChevron = false,
    )
}

/**
 * Estrae il nome della cartella dal SAF URI o dal nome Google Drive per visualizzazione leggibile.
 *
 * Per LOCAL:
 * - Se URI è null/blank → restituisce stringResource(R.string.settings_auto_backup_path_not_selected)
 * - Altrimenti estrae il nome della cartella dal path
 * - Fallback: ultimi 40 caratteri dell'URI se parsing fallisce
 *
 * Per GOOGLE_DRIVE:
 * - Se nome è null/blank → restituisce stringResource(R.string.settings_auto_backup_path_not_selected)
 * - Altrimenti restituisce il nome della cartella con email
 *
 * Esempi:
 * - LOCAL: "content://com.android.externalstorage/tree/primary:AntCashManager/Backups" → "AntCashManager/Backups"
 * - GOOGLE_DRIVE: "AntCashManager/Backups" con "user@gmail.com" → "AntCashManager/Backups (user@gmail.com)"
 * - null → "Nessuna cartella selezionata"
 */
@Composable
internal fun formatAutoBackupPath(
    destination: BackupDestination = BackupDestination.LOCAL,
    localFolderUri: String? = null,
    isGoogleDriveConnected: Boolean = false,
): String =
    when (destination) {
        BackupDestination.LOCAL -> {
            if (localFolderUri.isNullOrBlank()) {
                stringResource(R.string.settings_auto_backup_path_not_selected)
            } else {
                try {
                    val uri = android.net.Uri.parse(localFolderUri)
                    val path = uri.path ?: localFolderUri
                    path.substringAfterLast("/").takeIf { it.isNotEmpty() }
                        ?: localFolderUri.takeLast(40)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    localFolderUri.takeLast(40)
                }
            }
        }

        BackupDestination.GOOGLE_DRIVE -> {
            if (isGoogleDriveConnected) {
                stringResource(R.string.settings_auto_backup_google_drive_configured)
            } else {
                stringResource(R.string.settings_auto_backup_path_not_selected)
            }
        }
    }

internal fun BackupFrequency.labelResId(): Int =
    when (this) {
        BackupFrequency.WEEKLY -> R.string.settings_backup_frequency_weekly
        BackupFrequency.BIWEEKLY -> R.string.settings_backup_frequency_biweekly
        BackupFrequency.MONTHLY -> R.string.settings_backup_frequency_monthly
    }

@Preview(showBackground = true, name = "DataManagementSection - Light")
@Composable
private fun DataManagementSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DataManagementSection(
            lastBackupTimestamp = 1_700_000_000_000L,
            lastRestoreTimestamp = null,
            onCreateBackup = {},
            onRestoreBackup = {},
            onShowResetPreferencesDialog = {},
            onShowDeleteConfirmDialog = {},
            autoBackupEnabled = true,
            autoBackupFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
            autoBackupDestination = BackupDestination.LOCAL,
            autoBackupFrequency = BackupFrequency.WEEKLY,
        )
    }
}

@Preview(showBackground = true, name = "DataManagementSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DataManagementSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DataManagementSection(
            lastBackupTimestamp = 1_700_000_000_000L,
            lastRestoreTimestamp = null,
            onCreateBackup = {},
            onRestoreBackup = {},
            onShowResetPreferencesDialog = {},
            onShowDeleteConfirmDialog = {},
            autoBackupEnabled = true,
            autoBackupFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
            autoBackupDestination = BackupDestination.LOCAL,
            autoBackupFrequency = BackupFrequency.WEEKLY,
        )
    }
}

@Preview(showBackground = true, name = "DataManagementSection - 2x", fontScale = 2.0f)
@Composable
private fun DataManagementSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DataManagementSection(
            lastBackupTimestamp = 1_700_000_000_000L,
            lastRestoreTimestamp = null,
            onCreateBackup = {},
            onRestoreBackup = {},
            onShowResetPreferencesDialog = {},
            onShowDeleteConfirmDialog = {},
            autoBackupEnabled = true,
            autoBackupFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
            autoBackupDestination = BackupDestination.LOCAL,
            autoBackupFrequency = BackupFrequency.WEEKLY,
        )
    }
}

@Preview(showBackground = true, name = "LastOperationLabel - Light")
@Composable
private fun LastOperationLabelLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        LastOperationLabel(
            timestamp = 1_700_000_000_000L,
            labelRes = R.string.settings_last_backup_label,
            neverRes = R.string.settings_last_backup_never,
        )
    }
}

@Preview(showBackground = true, name = "LastOperationLabel - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LastOperationLabelDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        LastOperationLabel(
            timestamp = 1_700_000_000_000L,
            labelRes = R.string.settings_last_backup_label,
            neverRes = R.string.settings_last_backup_never,
        )
    }
}

@Preview(showBackground = true, name = "LastOperationLabel - 2x", fontScale = 2.0f)
@Composable
private fun LastOperationLabelLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        LastOperationLabel(
            timestamp = 1_700_000_000_000L,
            labelRes = R.string.settings_last_backup_label,
            neverRes = R.string.settings_last_backup_never,
        )
    }
}

@Preview(showBackground = true, name = "SecuritySection - Light")
@Composable
private fun SecuritySectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SecuritySection(dataEncryptionEnabled = true, onDataEncryptionEnabledChange = {})
    }
}

@Preview(showBackground = true, name = "SecuritySection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SecuritySectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SecuritySection(dataEncryptionEnabled = true, onDataEncryptionEnabledChange = {})
    }
}

@Preview(showBackground = true, name = "SecuritySection - 2x", fontScale = 2.0f)
@Composable
private fun SecuritySectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SecuritySection(dataEncryptionEnabled = true, onDataEncryptionEnabledChange = {})
    }
}

@Preview(showBackground = true, name = "SuggestionsSection - Light")
@Composable
private fun SuggestionsSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SuggestionsSection(
            suggestionsEnabled = true,
            onSuggestionsEnabledChange = {},
            onShowDeleteSuggestionsDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "SuggestionsSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SuggestionsSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SuggestionsSection(
            suggestionsEnabled = true,
            onSuggestionsEnabledChange = {},
            onShowDeleteSuggestionsDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "SuggestionsSection - 2x", fontScale = 2.0f)
@Composable
private fun SuggestionsSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SuggestionsSection(
            suggestionsEnabled = true,
            onSuggestionsEnabledChange = {},
            onShowDeleteSuggestionsDialog = {},
        )
    }
}

@Preview(showBackground = true, name = "AiImportSection - Light")
@Composable
private fun AiImportSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AiImportSection(onNavigateToImportWithAI = {})
    }
}

@Preview(showBackground = true, name = "AiImportSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AiImportSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        AiImportSection(onNavigateToImportWithAI = {})
    }
}

@Preview(showBackground = true, name = "AiImportSection - 2x", fontScale = 2.0f)
@Composable
private fun AiImportSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AiImportSection(onNavigateToImportWithAI = {})
    }
}

@Preview(showBackground = true, name = "AutoBackupPathSection - Light")
@Composable
private fun AutoBackupPathSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AutoBackupPathSection(
            destination = BackupDestination.LOCAL,
            autoBackupFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
        )
    }
}

@Preview(showBackground = true, name = "AutoBackupPathSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AutoBackupPathSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        AutoBackupPathSection(
            destination = BackupDestination.LOCAL,
            autoBackupFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
        )
    }
}

@Preview(showBackground = true, name = "AutoBackupPathSection - 2x", fontScale = 2.0f)
@Composable
private fun AutoBackupPathSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AutoBackupPathSection(
            destination = BackupDestination.LOCAL,
            autoBackupFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
        )
    }
}

@Preview(showBackground = true, name = "AutoBackupPathLabel - Light")
@Composable
private fun AutoBackupPathLabelLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AutoBackupPathLabel(
            destination = BackupDestination.GOOGLE_DRIVE,
            isGoogleDriveConnected = true,
        )
    }
}

@Preview(showBackground = true, name = "AutoBackupPathLabel - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AutoBackupPathLabelDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        AutoBackupPathLabel(
            destination = BackupDestination.GOOGLE_DRIVE,
            isGoogleDriveConnected = true,
        )
    }
}

@Preview(showBackground = true, name = "AutoBackupPathLabel - 2x", fontScale = 2.0f)
@Composable
private fun AutoBackupPathLabelLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AutoBackupPathLabel(
            destination = BackupDestination.GOOGLE_DRIVE,
            isGoogleDriveConnected = true,
        )
    }
}

@Preview(showBackground = true, name = "AutoBackupGoogleDriveStatusSection - Light")
@Composable
private fun AutoBackupGoogleDriveStatusSectionLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AutoBackupGoogleDriveStatusSection()
    }
}

@Preview(showBackground = true, name = "AutoBackupGoogleDriveStatusSection - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AutoBackupGoogleDriveStatusSectionDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        AutoBackupGoogleDriveStatusSection()
    }
}

@Preview(showBackground = true, name = "AutoBackupGoogleDriveStatusSection - 2x", fontScale = 2.0f)
@Composable
private fun AutoBackupGoogleDriveStatusSectionLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AutoBackupGoogleDriveStatusSection()
    }
}

@Preview(showBackground = true, name = "formatAutoBackupPath - Light")
@Composable
private fun formatAutoBackupPathLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Text(
            formatAutoBackupPath(
                destination = BackupDestination.LOCAL,
                localFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
            ),
        )
    }
}

@Preview(showBackground = true, name = "formatAutoBackupPath - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun formatAutoBackupPathDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Text(
            formatAutoBackupPath(
                destination = BackupDestination.LOCAL,
                localFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
            ),
        )
    }
}

@Preview(showBackground = true, name = "formatAutoBackupPath - 2x", fontScale = 2.0f)
@Composable
private fun formatAutoBackupPathLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Text(
            formatAutoBackupPath(
                destination = BackupDestination.LOCAL,
                localFolderUri = "content://com.android.externalstorage/tree/primary:AntCashManager/Backups",
            ),
        )
    }
}
