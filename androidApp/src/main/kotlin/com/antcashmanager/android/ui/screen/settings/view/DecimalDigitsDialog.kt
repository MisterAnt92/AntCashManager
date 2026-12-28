package com.antcashmanager.android.ui.screen.settings.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.common.AppListItem
import com.antcashmanager.android.ui.components.common.AppRadioButton
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

@Composable
fun DecimalDigitsDialog(
    currentDigits: Int,
    onDigitsSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Exposure,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { AppText(stringResource(R.string.dialog_choose_decimal_digits)) },
        text = {
            Column {
                (0..4).forEach { digits ->
                    AppListItem(
                        headlineContent = {
                            AppText(
                                stringResource(
                                    R.string.settings_decimal_digits_subtitle,
                                    digits,
                                ),
                            )
                        },
                        leadingContent = {
                            AppRadioButton(
                                selected = digits == currentDigits,
                                onClick = { onDigitsSelected(digits) },
                            )
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { AppText(stringResource(R.string.common_cancel)) }
        },
    )
}

@Preview(showBackground = true, name = "DecimalDigitsDialog - Light")
@Composable
private fun DecimalDigitsDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DecimalDigitsDialog(currentDigits = 2, onDigitsSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "DecimalDigitsDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DecimalDigitsDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DecimalDigitsDialog(currentDigits = 2, onDigitsSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "DecimalDigitsDialog - 2x", fontScale = 2.0f)
@Composable
private fun DecimalDigitsDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        DecimalDigitsDialog(currentDigits = 2, onDigitsSelected = {}, onDismiss = {})
    }
}
