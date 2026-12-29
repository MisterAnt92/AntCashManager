package com.antcashmanager.android.ui.screen.receiptScan.view

import android.content.res.Configuration
import androidx.navigation.compose.rememberNavController
import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import co.touchlab.kermit.Logger
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.compose.actions.AppButton
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.lists.AppSelectionItemCard
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanEvent
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanState
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanStep
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanViewModel
import com.antcashmanager.android.ui.screen.transactions.addImport.view.CategorySelectionDialog
import com.antcashmanager.android.ui.screen.transactions.addImport.view.PaymentTypeSelectionDialog
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.android.util.ImageCompressionHelper
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.io.File
import com.antcashmanager.domain.model.ReceiptData

// ══════════════════════════════════════════════════════════════════════════════
// SCREEN ENTRY POINT (FASE 7c: Refactored to remove callbacks)
// ══════════════════════════════════════════════════════════════════════════════

/**
 * Schermata principale per la scansione scontrini.
 * Gestisce il ciclo fotocamera → OCR → revisione → salvataggio transazione EXPENSE.
 * FASE 7c: Refactored to use navController directly instead of callbacks.
 */
/**
 * Route: binds [ReceiptScanViewModel] from Koin and forwards state to [ReceiptScanScreen].
 * Glue only, no UI of its own.
 */

@Composable
fun ReceiptScanRoute(
    navController: NavController? = null,
    modifier: Modifier = Modifier,
) {
    val viewModel: ReceiptScanViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    ReceiptScanScreen(
        state = state,
        onEvent = viewModel::emitEvent,
        navController = navController,
        modifier = modifier,
    )
}

/** Stateless receipt scan screen: all data comes from [state], all actions go to [onEvent]. */
@Composable
internal fun ReceiptScanScreen(
    state: ReceiptScanState,
    onEvent: (ReceiptScanEvent) -> Unit,
    navController: NavController? = null,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.isTransactionSaved) {
        if (state.isTransactionSaved) {
            navController?.safePopBackStack()
        }
    }

    ReceiptScanContent(
        state = state,
        onImageBytes = { onEvent(ReceiptScanEvent.ScanReceiptEvent(it)) },
        onUpdateTitle = { onEvent(ReceiptScanEvent.UpdateTitleEvent(it)) },
        onUpdatePayee = { onEvent(ReceiptScanEvent.UpdatePayeeEvent(it)) },
        onUpdateLocation = { onEvent(ReceiptScanEvent.UpdateLocationEvent(it)) },
        onUpdateNotes = { onEvent(ReceiptScanEvent.UpdateNotesEvent(it)) },
        onUpdateAmount = { onEvent(ReceiptScanEvent.UpdateAmountEvent(it)) },
        onSelectCategory = { onEvent(ReceiptScanEvent.SelectCategoryEvent(it)) },
        onShowCategoryDialog = { onEvent(ReceiptScanEvent.ShowCategoryDialogEvent) },
        onDismissCategoryDialog = { onEvent(ReceiptScanEvent.DismissCategoryDialogEvent) },
        onSelectPaymentType = { onEvent(ReceiptScanEvent.SelectPaymentTypeEvent(it)) },
        onShowPaymentTypeDialog = { onEvent(ReceiptScanEvent.ShowPaymentTypeDialogEvent) },
        onDismissPaymentTypeDialog = { onEvent(ReceiptScanEvent.DismissPaymentTypeDialogEvent) },
        onRetry = { onEvent(ReceiptScanEvent.RetryCaptureEvent) },
        onSave = { onEvent(ReceiptScanEvent.SaveTransactionEvent) },
        onClearError = { onEvent(ReceiptScanEvent.ClearErrorEvent) },
        onNavigateBack = { navController?.safePopBackStack() },
        modifier = modifier,
    )
}

@Preview(showBackground = true, name = "ReceiptScanScreen - Light")
@Composable
private fun ReceiptScanScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ReceiptScanScreen(state = ReceiptScanState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "ReceiptScanScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReceiptScanScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ReceiptScanScreen(state = ReceiptScanState(), onEvent = {})
    }
}

@Preview(showBackground = true, name = "ReceiptScanScreen - 2x", fontScale = 2.0f)
@Composable
private fun ReceiptScanScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ReceiptScanScreen(state = ReceiptScanState(), onEvent = {})
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// CONTENT COMPOSABLE
// ══════════════════════════════════════════════════════════════════════════════
