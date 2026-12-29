package com.antcashmanager.android.ui.screen.importWithAI

import com.antcashmanager.architecture.UIState

/**
 * Stato UI per la schermata "Importa dati con AI".
 */
data class ImportWithAIState(
    val pendingStructureFileData: String? = null,
    val pendingStructureFileName: String? = null,
    val saveResult: StructureSaveResult = StructureSaveResult.Idle,
) : UIState()

sealed interface StructureSaveResult {
    data object Idle : StructureSaveResult

    data object Success : StructureSaveResult

    data class Error(
        val message: String,
    ) : StructureSaveResult
}
