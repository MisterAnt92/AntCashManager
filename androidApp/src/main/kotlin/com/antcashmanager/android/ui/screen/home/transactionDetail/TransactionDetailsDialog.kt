package com.antcashmanager.android.ui.screen.home.transactionDetail

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.res.Configuration
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.mapper.recurrenceIntervalLabelRes
import com.antcashmanager.android.ui.screen.home.transactionDetail.view.TransactionDetailRow
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.android.util.LocalAmountsMasked
import com.antcashmanager.android.util.isProtectedSalaryTransaction
import com.antcashmanager.android.util.isValidNote
import com.antcashmanager.android.util.maskDigits
import com.antcashmanager.domain.model.PaymentType
import com.antcashmanager.domain.model.Transaction
import com.antcashmanager.domain.model.TransactionType
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

/**
 * Route: binds [TransactionDetailsViewModel] from Koin and forwards state to [TransactionDetailsDialog].
 * Glue only, no UI of its own.
 */
@Composable
fun TransactionDetailsRoute(
    transaction: Transaction,
    onDismiss: () -> Unit,
) {
    val viewModel: TransactionDetailsViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    TransactionDetailsDialog(
        transaction = transaction,
        state = state,
        onEvent = viewModel::emitEvent,
        onDismiss = onDismiss,
    )
}

/** Stateless details dialog: the share chooser is an Activity-level effect driven by [state]. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TransactionDetailsDialog(
    transaction: Transaction,
    state: TransactionDetailsState,
    onEvent: (TransactionDetailsEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    LaunchedEffect(state.pendingShareText) {
        state.pendingShareText?.let { shareText ->
            startShareChooser(context, shareText)
            onEvent(TransactionDetailsEvent.ShareTextConsumedEvent)
        }
    }

    TransactionDetailsDialogContent(
        transaction = transaction,
        onDismiss = onDismiss,
        onShareTransaction = { tx, _ ->
            onEvent(TransactionDetailsEvent.ShareTransactionEvent(tx))
        },
    )
}

@Preview(showBackground = true, name = "TransactionDetailsDialog - Light")
@Composable
private fun TransactionDetailsDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDetailsDialog(
            transaction = previewTransaction(),
            state = TransactionDetailsState(),
            onEvent = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "TransactionDetailsDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionDetailsDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        TransactionDetailsDialog(
            transaction = previewTransaction(),
            state = TransactionDetailsState(),
            onEvent = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "TransactionDetailsDialog - 2x", fontScale = 2.0f)
@Composable
private fun TransactionDetailsDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDetailsDialog(
            transaction = previewTransaction(),
            state = TransactionDetailsState(),
            onEvent = {},
            onDismiss = {},
        )
    }
}

private fun previewTransaction(): Transaction =
    Transaction(
        id = 1,
        title = "Salary Payment",
        amount = 2500.0,
        category = "Work",
        type = TransactionType.INCOME,
        timestamp = System.currentTimeMillis(),
        notes = "Monthly salary",
        payee = "Acme Corp",
        location = "Office",
        isRecurring = true,
        recurrenceInterval = "monthly",
        tags = "salary, income, work",
        paymentType = PaymentType.ELECTRONIC,
    )

private fun startShareChooser(
    context: Context,
    shareText: String,
) {
    val shareIntent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
    context.startActivity(
        Intent.createChooser(shareIntent, context.getString(R.string.transaction_details_share)),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransactionDetailsDialogContent(
    transaction: Transaction,
    onDismiss: () -> Unit,
    onShareTransaction: (Transaction, Context) -> Unit,
) {
    val context = LocalContext.current
    val isIncome = transaction.type == TransactionType.INCOME

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            AppText(
                text = stringResource(R.string.transaction_details_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Title
                TransactionDetailRow(
                    label = stringResource(R.string.transaction_details_title),
                    value = transaction.title,
                )

                // Amount
                val amountText = "${String.format("%.2f", abs(transaction.amount))}€"
                TransactionDetailRow(
                    label = stringResource(R.string.transaction_details_amount),
                    value =
                        if (LocalAmountsMasked.current &&
                            isProtectedSalaryTransaction(
                                transaction,
                            )
                        ) {
                            maskDigits(amountText)
                        } else {
                            amountText
                        },
                )

                // Category
                TransactionDetailRow(
                    label = stringResource(R.string.transaction_details_category),
                    value = transaction.category,
                )

                // Type
                TransactionDetailRow(
                    label = stringResource(R.string.transaction_details_type),
                    value =
                        if (isIncome) {
                            stringResource(R.string.transactions_type_income)
                        } else {
                            stringResource(R.string.transactions_type_expense)
                        },
                )

                // Payment Type
                val isMealVouchers = transaction.paymentType == PaymentType.MEAL_VOUCHERS
                val hasDifference = isMealVouchers && transaction.mealVoucherDifference > 0.001
                // Righe storiche senza metodo salvato: contanti
                val differenceIsElectronic =
                    transaction.mealVoucherDifferencePaymentType == PaymentType.ELECTRONIC

                TransactionDetailRow(
                    label = stringResource(R.string.transaction_details_payment_type),
                    value =
                        when (transaction.paymentType) {
                            PaymentType.ELECTRONIC -> stringResource(R.string.payment_type_electronic)
                            PaymentType.CASH -> stringResource(R.string.payment_type_cash)
                            PaymentType.MEAL_VOUCHERS -> {
                                when {
                                    hasDifference && differenceIsElectronic ->
                                        stringResource(R.string.payment_type_meal_vouchers_with_electronic)
                                    hasDifference -> stringResource(R.string.payment_type_meal_vouchers_with_cash)
                                    else -> stringResource(R.string.payment_type_meal_vouchers)
                                }
                            }
                        },
                )

                // Meal Vouchers Details (if MEAL_VOUCHERS)
                if (isMealVouchers) {
                    if (transaction.mealVoucherCount > 0) {
                        TransactionDetailRow(
                            label = stringResource(R.string.add_transaction_meal_voucher_count),
                            value = "${transaction.mealVoucherCount}",
                        )
                        val totalAbs = abs(transaction.amount)
                        val voucherCoverage = maxOf(0.0, totalAbs - transaction.mealVoucherDifference)
                        TransactionDetailRow(
                            label = stringResource(R.string.transaction_details_meal_vouchers_covered),
                            value = "${String.format(Locale.US, "%.2f", voucherCoverage)}€",
                        )
                    }
                    if (hasDifference) {
                        TransactionDetailRow(
                            label = stringResource(R.string.add_transaction_meal_voucher_difference_paid),
                            value = "${String.format(Locale.US, "%.2f", transaction.mealVoucherDifference)}€",
                        )
                    }
                }

                // Date
                TransactionDetailRow(
                    label = stringResource(R.string.transaction_details_date),
                    value = dateFormat.format(Date(transaction.timestamp)),
                )

                // Time
                TransactionDetailRow(
                    label = stringResource(R.string.transaction_details_time),
                    value = timeFormat.format(Date(transaction.timestamp)),
                )

                // Notes (if not empty)
                if (transaction.notes.isValidNote()) {
                    TransactionDetailRow(
                        label = stringResource(R.string.transaction_details_notes),
                        value = transaction.notes,
                    )
                }

                // Payee (if not empty)
                if (transaction.payee.isNotBlank()) {
                    TransactionDetailRow(
                        label = stringResource(R.string.transaction_details_payee),
                        value = transaction.payee,
                    )
                }

                // Location (if not empty)
                if (transaction.location.isNotBlank()) {
                    TransactionDetailRow(
                        label = stringResource(R.string.transaction_details_location),
                        value = transaction.location,
                    )
                }

                // Recurrence (if enabled)
                if (transaction.isRecurring) {
                    TransactionDetailRow(
                        label = stringResource(R.string.transaction_details_recurrence),
                        value =
                            stringResource(recurrenceIntervalLabelRes(transaction.recurrenceInterval)),
                    )
                }

                // Tags (if not empty) - as colored round chips
                if (transaction.tags.isNotBlank()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppText(
                            text = stringResource(R.string.transaction_details_tags),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val tagsList =
                                transaction.tags
                                    .split(",")
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }
                            tagsList.forEach { tag ->
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        AppText(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Tag,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors =
                                        AssistChipDefaults.assistChipColors(
                                            containerColor =
                                                MaterialTheme.colorScheme.primaryContainer.copy(
                                                    alpha = 0.4f,
                                                ),
                                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        ),
                                    border = null,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                AppText(
                    text = stringResource(R.string.common_close),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onShareTransaction(transaction, context)
                },
            ) {
                AppText(
                    text = stringResource(R.string.transaction_details_share),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true, name = "Transaction Details Dialog - Income")
@Composable
private fun TransactionDetailsDialogIncomePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDetailsDialogContent(
            transaction =
                Transaction(
                    id = 1,
                    title = "Salary Payment",
                    amount = 2500.0,
                    category = "Work",
                    type = TransactionType.INCOME,
                    timestamp = System.currentTimeMillis(),
                    notes = "Monthly salary",
                    payee = "Acme Corp",
                    location = "Office",
                    isRecurring = true,
                    recurrenceInterval = "monthly",
                    tags = "salary, income, work",
                    paymentType = PaymentType.ELECTRONIC,
                ),
            onDismiss = {},
            onShareTransaction = { _, _ -> },
        )
    }
}

@Preview(showBackground = true, name = "Transaction Details Dialog - Expense")
@Composable
private fun TransactionDetailsDialogExpensePreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDetailsDialogContent(
            transaction =
                Transaction(
                    id = 2,
                    title = "Groceries",
                    amount = 85.50,
                    category = "Food",
                    type = TransactionType.EXPENSE,
                    timestamp = System.currentTimeMillis(),
                    notes = "Weekly shopping",
                    tags = "food, groceries, shopping",
                    paymentType = PaymentType.CASH,
                ),
            onDismiss = {},
            onShareTransaction = { _, _ -> },
        )
    }
}

@Preview(showBackground = true, name = "Transaction Details Dialog - Meal Vouchers with Cash Difference")
@Composable
private fun TransactionDetailsDialogMealVoucherPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        TransactionDetailsDialogContent(
            transaction =
                Transaction(
                    id = 3,
                    title = "Pranzo Ristorante",
                    amount = 14.00,
                    category = "Cibo",
                    type = TransactionType.EXPENSE,
                    timestamp = System.currentTimeMillis(),
                    notes = "Pranzo di lavoro con buono e differenza contanti",
                    paymentType = PaymentType.MEAL_VOUCHERS,
                    mealVoucherCount = 2,
                    mealVoucherDifference = 3.42,
                ),
            onDismiss = {},
            onShareTransaction = { _, _ -> },
        )
    }
}
