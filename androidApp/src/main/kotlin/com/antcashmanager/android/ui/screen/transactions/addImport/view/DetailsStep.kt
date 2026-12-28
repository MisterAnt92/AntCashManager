package com.antcashmanager.android.ui.screen.transactions.addImport.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.button.AppButton
import com.antcashmanager.android.ui.components.input.AutocompleteTextField
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.transactions.addImport.AddTransactionState
import com.antcashmanager.android.ui.screen.transactions.addImport.event.AddTransactionEvent
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.TransactionType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun DetailsStep(
    state: AddTransactionState,
    onEvent: (AddTransactionEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val setRecurring: (Boolean) -> Unit = { recurring ->
        onEvent(AddTransactionEvent.SetRecurringEvent(recurring))
    }
    val isMealVouchersPayment = state.isMealVouchersPayment

    // ── Dialog: Categoria ──
    if (state.showCategoryDialog) {
        CategorySelectionDialog(
            categories = state.categories,
            selectedCategory = state.selectedCategory,
            onSelectCategory = { onEvent(AddTransactionEvent.SelectCategoryEvent(it)) },
            onDismiss = { onEvent(AddTransactionEvent.DismissCategoryDialogEvent) },
        )
    }

    // ── Dialog: Tipo ──
    if (state.showTypeDialog) {
        TypeSelectionDialog(
            selectedType = state.selectedType,
            onSelectType = { onEvent(AddTransactionEvent.SelectTypeEvent(it)) },
            onDismiss = { onEvent(AddTransactionEvent.DismissTypeDialogEvent) },
        )
    }

    // ── Dialog: Data ──
    if (state.showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.timestamp)
        DatePickerDialog(
            onDismissRequest = { onEvent(AddTransactionEvent.DismissDatePickerEvent) },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { date ->
                            onEvent(AddTransactionEvent.UpdateTimestampEvent(date))
                        }
                        onEvent(AddTransactionEvent.DismissDatePickerEvent)
                    },
                ) {
                    AppText(stringResource(R.string.common_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(AddTransactionEvent.DismissDatePickerEvent) }) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // ── Dialog: Tipo di Pagamento ──
    if (state.showPaymentTypeDialog) {
        PaymentTypeSelectionDialog(
            selectedPaymentType = state.selectedPaymentType,
            onSelectPaymentType = { onEvent(AddTransactionEvent.SelectPaymentTypeEvent(it)) },
            onDismiss = { onEvent(AddTransactionEvent.DismissPaymentTypeDialogEvent) },
        )
    }

    // ── Dialog: Conferma eliminazione ──
    if (state.showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(AddTransactionEvent.DismissDeleteConfirmDialogEvent) },
            title = {
                AppText(
                    text = stringResource(R.string.dialog_delete),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                AppText(
                    text = stringResource(R.string.add_transaction_delete_confirm_msg),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(AddTransactionEvent.ConfirmDeleteEvent)
                    },
                ) {
                    AppText(
                        stringResource(R.string.dialog_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(AddTransactionEvent.DismissDeleteConfirmDialogEvent) }) {
                    AppText(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    AppText(
                        if (state.isModifying) {
                            stringResource(R.string.edit_transaction_title)
                        } else {
                            stringResource(R.string.add_transaction_details)
                        },
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.common_back),
                        )
                    }
                },
                actions = {
                    // Pulsante elimina (solo in modalità modifica)
                    if (state.isModifying) {
                        IconButton(
                            onClick = { onEvent(AddTransactionEvent.ShowDeleteConfirmDialogEvent) },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.dialog_delete),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        start = innerPadding.calculateStartPadding(LayoutDirection.Ltr) + 16.dp,
                        top = innerPadding.calculateTopPadding() + 12.dp,
                        end = innerPadding.calculateEndPadding(LayoutDirection.Ltr) + 16.dp,
                        bottom = innerPadding.calculateBottomPadding(),
                    )
                    .verticalScroll(rememberScrollState()),
        ) {
            // ── Categoria, Tipo, Data, Payment Type ──
            DetailsCategoryTypeSection(
                selectedCategory = state.selectedCategory,
                selectedType = state.selectedType,
                selectedPaymentType = state.selectedPaymentType,
                timestamp = state.timestamp,
                onEditCategory = { onEvent(AddTransactionEvent.EditCategoryEvent) },
                onEditType = { onEvent(AddTransactionEvent.EditTypeEvent) },
                onEditDate = { onEvent(AddTransactionEvent.EditDateEvent) },
                onEditPaymentType = { onEvent(AddTransactionEvent.EditPaymentTypeEvent) },
            )

            // ── Titolo ──
            AutocompleteTextField(
                value = state.title,
                onValueChange = { onEvent(AddTransactionEvent.UpdateTitleEvent(it)) },
                suggestions = state.titleSuggestions,
                label = stringResource(R.string.add_transaction_title_required),
                modifier = Modifier.fillMaxWidth(),
                onSuggestionSelected = { suggestion ->
                    onEvent(AddTransactionEvent.TitleSuggestionAcceptedEvent(suggestion.length))
                },
            )
            VerticalSpacer(SpacingSize.SM)

            // ── Importo ──
            DetailsAmountField(
                amount = state.amount,
                onAmountChanged = { onEvent(AddTransactionEvent.UpdateAmountEvent(it)) },
                isMealVouchersPayment = state.isMealVouchersPayment,
                selectedCategoryName = state.selectedCategory?.name,
                selectedType = state.selectedType,
                modifier = Modifier.fillMaxWidth(),
            )
            if (!state.isMealVouchersPayment) {
                VerticalSpacer(SpacingSize.SM)
            }

            // ── Note, Payee, Location ──
            DetailsOptionalFieldsSection(
                notes = state.notes,
                payee = state.payee,
                location = state.location,
                notesSuggestions = state.notesSuggestions,
                payeeSuggestions = state.payeeSuggestions,
                locationSuggestions = state.locationSuggestions,
                onNotesChanged = { onEvent(AddTransactionEvent.UpdateNotesEvent(it)) },
                onPayeeChanged = { onEvent(AddTransactionEvent.UpdatePayeeEvent(it)) },
                onLocationChanged = { onEvent(AddTransactionEvent.UpdateLocationEvent(it)) },
            )
            VerticalSpacer(SpacingSize.SM)

            // ── Buoni Pasto ──
            DetailsMealVoucherSection(
                mealVoucherCount = state.mealVoucherCount,
                mealVoucherValue = state.mealVoucherValue,
                mealVoucherDifference = state.mealVoucherDifference,
                totalAmount = String.format("%.2f", state.totalAmount),
                onMealVoucherCountChanged = { onEvent(AddTransactionEvent.UpdateMealVoucherCountEvent(it)) },
                onMealVoucherDifferenceChanged = { onEvent(AddTransactionEvent.UpdateMealVoucherDifferenceEvent(it)) },
                mealVoucherDifferencePaymentType = state.mealVoucherDifferencePaymentType,
                onMealVoucherDifferencePaymentTypeChanged = {
                    onEvent(AddTransactionEvent.UpdateMealVoucherDifferencePaymentTypeEvent(it))
                },
                isMealVouchersPayment = isMealVouchersPayment,
                isExpenseType = state.selectedType == TransactionType.EXPENSE,
            )
            if (isMealVouchersPayment) {
                VerticalSpacer(SpacingSize.SM)
            }

            // ── Tags – Improved management with chips ──
            DetailsTagsSection(
                tags = state.tags,
                onTagsChange = { onEvent(AddTransactionEvent.UpdateTagsEvent(it)) },
                suggestions = state.tagsSuggestions,
            )
            VerticalSpacer(SpacingSize.SM)

            // ── Ricorrenza ──
            DetailsRecurrenceSection(
                isRecurring = state.isRecurring,
                recurrenceInterval = state.recurrenceInterval,
                onRecurringChanged = setRecurring,
                onIntervalChanged = { onEvent(AddTransactionEvent.UpdateRecurrenceIntervalEvent(it)) },
            )

            // ── Errore ──
            if (state.error != null) {
                VerticalSpacer(SpacingSize.XS)
                AppText(
                    text = state.error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            VerticalSpacer(SpacingSize.XL)

            // ── Pulsanti azione ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!state.isModifying) {
                    // Nuova transazione: Indietro + Salva
                    AppButton(
                        text = stringResource(R.string.add_transaction_previous),
                        modifier = Modifier.weight(1f),
                        onClick = { onEvent(AddTransactionEvent.PreviousStepEvent) },
                    )
                }
                AppButton(
                    text =
                        if (state.isModifying) {
                            stringResource(R.string.add_transaction_update)
                        } else {
                            stringResource(R.string.add_transaction_save)
                        },
                    modifier =
                        if (state.isModifying) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier.weight(
                                1f,
                            )
                        },
                    enabled = state.isFormValid,
                    onClick = { onEvent(AddTransactionEvent.SubmitEvent) },
                )
            }
            VerticalSpacer(SpacingSize.MD)
        }
    }
}

@Preview(showBackground = true, name = "DetailsStep - Light")
@Composable
private fun DetailsStepLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DetailsStep(
            state = AddTransactionState(
                selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false),
                selectedType = TransactionType.EXPENSE,
                title = "Cena",
                amount = "42.50",
            ),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}

@Preview(showBackground = true, name = "DetailsStep - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailsStepDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DetailsStep(
            state = AddTransactionState(
                selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false),
                selectedType = TransactionType.EXPENSE,
                title = "Cena",
                amount = "42.50",
            ),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}

@Preview(showBackground = true, name = "DetailsStep - 2x", fontScale = 2.0f)
@Composable
private fun DetailsStepLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DetailsStep(
            state = AddTransactionState(
                selectedCategory = Category(id = 1L, name = "Spesa", icon = "🛒", color = 0xFF4CAF50L, type = "EXPENSE", isDefault = true, sortOrder = 1, isHidden = false),
                selectedType = TransactionType.EXPENSE,
                title = "Cena",
                amount = "42.50",
            ),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}
