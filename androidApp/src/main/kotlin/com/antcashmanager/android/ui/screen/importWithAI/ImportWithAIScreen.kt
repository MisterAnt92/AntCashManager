package com.antcashmanager.android.ui.screen.importWithAI

import android.content.res.Configuration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.screen.importWithAI.view.ImportWithAIContent
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import org.koin.androidx.compose.koinViewModel

/**
 * Route: binds [ImportWithAIViewModel] from Koin. Forwards state and events to
 * [ImportWithAIScreen].
 */
@Composable
fun ImportWithAIRoute(navController: NavController) {
    val viewModel: ImportWithAIViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    ImportWithAIScreen(state = state, onEvent = viewModel::emitEvent, navController = navController)
}

/** Stateless "Importa dati con AI" screen: all data comes from [state], all actions go to [onEvent]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ImportWithAIScreen(
    state: ImportWithAIState,
    onEvent: (ImportWithAIEvent) -> Unit,
    navController: NavController,
) {
    ImportWithAIContent(
        state = state,
        onDownloadStructureFile = { onEvent(ImportWithAIEvent.DownloadStructureFileEvent) },
        onStructureFileSaved = { onEvent(ImportWithAIEvent.OnStructureFileSavedEvent) },
        onStructureFileSaveError = { message -> onEvent(ImportWithAIEvent.OnStructureFileSaveErrorEvent(message)) },
        onClearPendingStructureFileRequest = { onEvent(ImportWithAIEvent.ClearPendingStructureFileRequestEvent) },
        onDismissSaveResult = { onEvent(ImportWithAIEvent.DismissSaveResultEvent) },
        onNavigateBack = { navController.safePopBackStack() },
    )
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — ImportWithAIScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "ImportWithAIScreen - Light")
@Composable
private fun ImportWithAIScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ImportWithAIScreen(state = ImportWithAIState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "ImportWithAIScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ImportWithAIScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ImportWithAIScreen(state = ImportWithAIState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "ImportWithAIScreen - 2x", fontScale = 2.0f)
@Composable
private fun ImportWithAIScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ImportWithAIScreen(state = ImportWithAIState(), onEvent = {}, navController = rememberNavController())
    }
}
