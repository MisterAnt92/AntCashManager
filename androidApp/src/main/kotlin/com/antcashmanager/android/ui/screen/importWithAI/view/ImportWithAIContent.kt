package com.antcashmanager.android.ui.screen.importWithAI.view

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.button.AppButton
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.importWithAI.ImportWithAIConstant
import com.antcashmanager.android.ui.screen.importWithAI.ImportWithAIState
import com.antcashmanager.android.ui.screen.importWithAI.StructureSaveResult
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ImportWithAIContent(
    state: ImportWithAIState = ImportWithAIState(),
    onDownloadStructureFile: () -> Unit = {},
    onStructureFileSaved: () -> Unit = {},
    onStructureFileSaveError: (String) -> Unit = {},
    onClearPendingStructureFileRequest: () -> Unit = {},
    onDismissSaveResult: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val snackbarHostState = remember { SnackbarHostState() }
    val filePickerUnavailableMessage = stringResource(R.string.settings_data_file_picker_unavailable)
    val saveSuccessMessage = stringResource(R.string.import_ai_save_success)

    val structureFileLauncher =
        if (isPreview) {
            null
        } else {
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json"),
            ) { uri ->
                if (uri == null) {
                    onClearPendingStructureFileRequest()
                    return@rememberLauncherForActivityResult
                }

                val jsonData = state.pendingStructureFileData
                if (jsonData.isNullOrBlank()) {
                    onStructureFileSaveError(ImportWithAIConstant.UNKNOWN_ERROR)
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

                    onStructureFileSaved()
                } catch (e: CancellationException) {
                    throw e
                } catch (error: Exception) {
                    onStructureFileSaveError(error.message ?: ImportWithAIConstant.UNKNOWN_ERROR)
                }
            }
        }

    LaunchedEffect(state.pendingStructureFileName) {
        state.pendingStructureFileName?.let { fileName ->
            if (structureFileLauncher != null) {
                structureFileLauncher.launch(fileName)
            } else {
                onStructureFileSaveError(filePickerUnavailableMessage)
            }
        }
    }

    LaunchedEffect(state.saveResult) {
        when (val result = state.saveResult) {
            is StructureSaveResult.Success -> {
                snackbarHostState.showSnackbar(saveSuccessMessage)
                onDismissSaveResult()
            }

            is StructureSaveResult.Error -> {
                snackbarHostState.showSnackbar(result.message)
                onDismissSaveResult()
            }

            StructureSaveResult.Idle -> Unit
        }
    }

    Scaffold(
        modifier = Modifier.testTag("import_with_ai_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { AppText(stringResource(R.string.settings_data_ai_import_title)) },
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
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(snackbarData = data)
            }
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = ImportWithAIConstant.CONTENT_HORIZONTAL_PADDING_DP.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VerticalSpacer(SpacingSize.XL)

            Box(
                modifier =
                    Modifier
                        .size(ImportWithAIConstant.HERO_ICON_CONTAINER_SIZE_DP.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(ImportWithAIConstant.HERO_ICON_SIZE_DP.dp),
                )
            }

            VerticalSpacer(SpacingSize.LG)

            AppText(
                text = stringResource(R.string.settings_data_ai_import_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )

            VerticalSpacer(SpacingSize.SM)

            AppText(
                text = stringResource(R.string.import_ai_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            VerticalSpacer(SpacingSize.XL)

            AppButton(
                onClick = onDownloadStructureFile,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    AppText(text = stringResource(R.string.import_ai_download_button))
                }
            }

            VerticalSpacer(SpacingSize.LG)
        }
    }
}

@Preview(showBackground = true, name = "ImportWithAIContent - Light")
@Composable
private fun ImportWithAIContentLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ImportWithAIContent()
    }
}

@Preview(showBackground = true, name = "ImportWithAIContent - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ImportWithAIContentDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ImportWithAIContent()
    }
}

@Preview(showBackground = true, name = "ImportWithAIContent - 2x", fontScale = 2.0f)
@Composable
private fun ImportWithAIContentLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ImportWithAIContent()
    }
}
