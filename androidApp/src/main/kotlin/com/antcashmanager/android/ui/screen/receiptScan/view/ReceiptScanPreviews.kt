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
import com.antcashmanager.android.ui.components.button.AppButton
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.selection.AppSelectionItemCard
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanEvent
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanState
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanStep
import com.antcashmanager.android.ui.screen.receiptScan.ReceiptScanViewModel
import com.antcashmanager.android.ui.screen.transactions.addImport.view.CategorySelectionDialog
import com.antcashmanager.android.ui.screen.transactions.addImport.view.PaymentTypeSelectionDialog
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.android.util.ImageCompressionHelper
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.io.File
import com.antcashmanager.domain.model.ReceiptData

@Preview(showBackground = true)
@Preview(showBackground = true, name = "ReceiptScanScreen - 7 inch", widthDp = 600, heightDp = 960)
@Preview(
    showBackground = true,
    name = "ReceiptScanScreen - 10 inch",
    widthDp = 840,
    heightDp = 1280,
)
@Composable
fun ReceiptScanCapturePreview() {
    AntCashManagerTheme {
        ReceiptScanContent(
            state = ReceiptScanState(step = ReceiptScanStep.CAPTURE),
            onImageBytes = {},
            onUpdateTitle = {},
            onUpdatePayee = {},
            onUpdateLocation = {},
            onUpdateNotes = {},
            onUpdateAmount = {},
            onSelectCategory = {},
            onShowCategoryDialog = {},
            onDismissCategoryDialog = {},
            onSelectPaymentType = {},
            onShowPaymentTypeDialog = {},
            onDismissPaymentTypeDialog = {},
            onRetry = {},
            onSave = {},
            onClearError = {},
            onNavigateBack = {},
            modifier = Modifier,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ReceiptScanReviewPreview() {
    AntCashManagerTheme {
        val category =
            Category(name = "Alimentari", type = "EXPENSE", icon = "🛒", color = 0xFF4CAF50)
        ReceiptScanContent(
            state =
                ReceiptScanState(
                    step = ReceiptScanStep.REVIEW,
                    title = "Esselunga",
                    payee = "Esselunga S.p.A.",
                    location = "Via Roma 1, Milano",
                    vatNote = "IVA 22%: €12.50",
                    selectedCategory = category,
                    selectedPaymentType = PaymentType.ELECTRONIC,
                    categories = listOf(category),
                    receiptData =
                        ReceiptData(
                            totalAmount = 68.90,
                            vatRate = 22.0,
                            vatAmount = 12.50,
                            payee = "Esselunga S.p.A.",
                            location = "Via Roma 1, Milano",
                            paymentType = PaymentType.ELECTRONIC,
                        ),
                ),
            onImageBytes = {},
            onUpdateTitle = {},
            onUpdatePayee = {},
            onUpdateLocation = {},
            onUpdateNotes = {},
            onUpdateAmount = {},
            onSelectCategory = {},
            onShowCategoryDialog = {},
            onDismissCategoryDialog = {},
            onSelectPaymentType = {},
            onShowPaymentTypeDialog = {},
            onDismissPaymentTypeDialog = {},
            onRetry = {},
            onSave = {},
            onClearError = {},
            onNavigateBack = {},
            modifier = Modifier,
        )
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — ReceiptScanScreen (stateless)
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "ReceiptScanScreen - Light")
@Composable
private fun ReceiptScanScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ReceiptScanScreen(state = ReceiptScanState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "ReceiptScanScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReceiptScanScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ReceiptScanScreen(state = ReceiptScanState(), onEvent = {}, navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "ReceiptScanScreen - 2x", fontScale = 2.0f)
@Composable
private fun ReceiptScanScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ReceiptScanScreen(state = ReceiptScanState(), onEvent = {}, navController = rememberNavController())
    }
}
