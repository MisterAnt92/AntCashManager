package com.antcashmanager.android.ui.screen.settings.dataManagement.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

@Preview(showBackground = true)
@Preview(showBackground = true, name = "SettingsDataScreen - 7 inch", widthDp = 600, heightDp = 960)
@Preview(
    showBackground = true,
    name = "SettingsDataScreen - 10 inch",
    widthDp = 840,
    heightDp = 1280,
)
@Composable
private fun SettingsDataContentPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SettingsDataContent()
    }
}
