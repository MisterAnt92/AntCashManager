package com.antcashmanager.android.ui.screen.importWithAI

import com.antcashmanager.architecture.UIEvent

/**
 * UDF Pattern: Events for the "Importa dati con AI" screen.
 */
sealed class ImportWithAIEvent : UIEvent() {
    data object DownloadStructureFileEvent : ImportWithAIEvent()

    data object OnStructureFileSavedEvent : ImportWithAIEvent()

    data class OnStructureFileSaveErrorEvent(
        val message: String,
    ) : ImportWithAIEvent()

    data object ClearPendingStructureFileRequestEvent : ImportWithAIEvent()

    data object DismissSaveResultEvent : ImportWithAIEvent()
}
