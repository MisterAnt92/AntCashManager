package com.antcashmanager.android.ui.screen.importWithAI

import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.domain.usecase.backup.GenerateImportStructureTemplateUseCase
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel per la schermata "Importa dati con AI": genera il file di struttura dati che
 * l'utente fornirà, insieme ai propri dati da importare, a un assistente AI esterno.
 */
class ImportWithAIViewModel(
    private val generateImportStructureTemplateUseCase: GenerateImportStructureTemplateUseCase,
    private val analyticsManager: AnalyticsManager,
) : AndroidBaseViewModel<ImportWithAIEvent, ImportWithAIState>(ImportWithAIState()) {
    override fun handleEvent(event: ImportWithAIEvent) {
        when (event) {
            is ImportWithAIEvent.DownloadStructureFileEvent -> downloadStructureFile()
            is ImportWithAIEvent.OnStructureFileSavedEvent -> onStructureFileSaved()
            is ImportWithAIEvent.OnStructureFileSaveErrorEvent -> onStructureFileSaveError(event.message)
            is ImportWithAIEvent.ClearPendingStructureFileRequestEvent -> clearPendingStructureFileRequest()
            is ImportWithAIEvent.DismissSaveResultEvent -> dismissSaveResult()
        }
    }

    private fun downloadStructureFile() {
        logDebug("Generating import structure template")
        viewModelScope.launch {
            generateImportStructureTemplateUseCase()
                .onSuccess { templateJson ->
                    val timestamp =
                        SimpleDateFormat(
                            ImportWithAIConstant.STRUCTURE_FILE_TIMESTAMP_PATTERN,
                            Locale.getDefault(),
                        ).format(Date())
                    _state.update {
                        it.copy(
                            pendingStructureFileData = templateJson,
                            pendingStructureFileName =
                                "${ImportWithAIConstant.STRUCTURE_FILE_PREFIX}$timestamp" +
                                    ImportWithAIConstant.STRUCTURE_FILE_SUFFIX,
                        )
                    }
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                    logError("Failed to generate import structure template: ${error.message}")
                    onStructureFileSaveError(error.message ?: "Unknown error")
                }
        }
    }

    private fun onStructureFileSaved() {
        analyticsManager.logEvent(Events.AI_IMPORT_STRUCTURE_DOWNLOADED)
        _state.update {
            it.copy(
                pendingStructureFileData = null,
                pendingStructureFileName = null,
                saveResult = StructureSaveResult.Success,
            )
        }
    }

    private fun onStructureFileSaveError(message: String) {
        analyticsManager.logEvent(Events.AI_IMPORT_STRUCTURE_DOWNLOAD_ERROR)
        _state.update {
            it.copy(
                pendingStructureFileData = null,
                pendingStructureFileName = null,
                saveResult = StructureSaveResult.Error(message),
            )
        }
    }

    private fun clearPendingStructureFileRequest() {
        _state.update {
            it.copy(
                pendingStructureFileData = null,
                pendingStructureFileName = null,
            )
        }
    }

    private fun dismissSaveResult() {
        _state.update { it.copy(saveResult = StructureSaveResult.Idle) }
    }
}
