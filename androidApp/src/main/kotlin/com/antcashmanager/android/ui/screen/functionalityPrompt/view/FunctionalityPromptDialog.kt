package com.antcashmanager.android.ui.screen.functionalityPrompt.view

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

/**
 * One-time dialog shown on first launch, asking whether to view the app functionality list.
 *
 * @param onAccept Called when the user wants to view the app functionality list.
 * @param onDismiss Called when the user declines or dismisses the dialog.
 */
@Composable
fun FunctionalityPromptDialog(
    onAccept: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Image(
                painter = painterResource(id = R.drawable.ic_ant_mascot),
                contentDescription = null,
                modifier = Modifier.size(64.dp),
            )
        },
        title = { AppText(text = stringResource(R.string.functionality_prompt_title)) },
        text = { AppText(text = stringResource(R.string.functionality_prompt_message)) },
        confirmButton = {
            TextButton(onClick = onAccept) {
                AppText(text = stringResource(R.string.functionality_prompt_accept))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                AppText(text = stringResource(R.string.functionality_prompt_dismiss))
            }
        },
    )
}

@Preview(name = "FunctionalityPromptDialog - Light", showBackground = true)
@Composable
private fun previewFunctionalityPromptDialogLight() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityPromptDialog(onAccept = {}, onDismiss = {})
    }
}

@Preview(
    name = "FunctionalityPromptDialog - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun previewFunctionalityPromptDialogDark() {
    AntCashManagerTheme(dynamicColor = false, darkTheme = true) {
        FunctionalityPromptDialog(onAccept = {}, onDismiss = {})
    }
}

@Preview(name = "FunctionalityPromptDialog - Large Font", showBackground = true, fontScale = 2.0f)
@Composable
private fun previewFunctionalityPromptDialogLargeFont() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityPromptDialog(onAccept = {}, onDismiss = {})
    }
}
