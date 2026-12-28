package com.antcashmanager.android.ui.screen.settings.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TextFields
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
fun SeparatorDialog(
    title: String,
    options: List<Pair<String, String>>,
    currentValue: String,
    onSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.TextFields,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { AppText(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    AppListItem(
                        headlineContent = { AppText(label) },
                        leadingContent = {
                            AppRadioButton(
                                selected = value == currentValue,
                                onClick = { onSelected(value) },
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

@Preview(showBackground = true, name = "SeparatorDialog - Light")
@Composable
private fun SeparatorDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SeparatorDialog(
            title = "Separatore decimali",
            options = listOf("," to "Virgola (,)", "." to "Punto (.)"),
            currentValue = ",",
            onSelected = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "SeparatorDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeparatorDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SeparatorDialog(
            title = "Separatore decimali",
            options = listOf("," to "Virgola (,)", "." to "Punto (.)"),
            currentValue = ",",
            onSelected = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "SeparatorDialog - 2x", fontScale = 2.0f)
@Composable
private fun SeparatorDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SeparatorDialog(
            title = "Separatore decimali",
            options = listOf("," to "Virgola (,)", "." to "Punto (.)"),
            currentValue = ",",
            onSelected = {},
            onDismiss = {},
        )
    }
}
