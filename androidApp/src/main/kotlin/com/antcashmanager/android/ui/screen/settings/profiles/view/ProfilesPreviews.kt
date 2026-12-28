package com.antcashmanager.android.ui.screen.settings.profiles.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Profile

// ─── Previews ───────────────────────────────────────────────────────────────

private val previewProfileActive = Profile(
    id = 1L, name = "Alice", uuid = "preview-1",
    isActive = true, colorArgb = 0xFF6650A4, avatarEmoji = "😊",
)

private val previewProfileInactive = Profile(
    id = 2L, name = "Bob", uuid = "preview-2",
    isActive = false, colorArgb = 0xFF4CAF50, avatarEmoji = "🧑",
    shareTransactions = true,
)

@Preview(showBackground = true, name = "ActiveProfileHeader - Light")
@Composable
private fun ActiveProfileHeaderLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ActiveProfileHeader(profile = previewProfileActive, onEdit = {})
    }
}

@Preview(showBackground = true, name = "ActiveProfileHeader - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ActiveProfileHeaderDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ActiveProfileHeader(profile = previewProfileActive, onEdit = {})
    }
}

@Preview(showBackground = true, name = "ActiveProfileHeader - 2x", fontScale = 2.0f)
@Composable
private fun ActiveProfileHeaderLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ActiveProfileHeader(profile = previewProfileActive, onEdit = {})
    }
}

@Preview(showBackground = true, name = "ProfileItem Active - Light")
@Composable
private fun ProfileItemActiveLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfileItem(
            profile = previewProfileActive,
            isActive = true,
            onSwitch = {}, onEdit = {}, onDelete = {},
        )
    }
}

@Preview(showBackground = true, name = "ProfileItem Active - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileItemActiveDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ProfileItem(
            profile = previewProfileActive,
            isActive = true,
            onSwitch = {}, onEdit = {}, onDelete = {},
        )
    }
}

@Preview(showBackground = true, name = "ProfileItem Inactive - Light")
@Composable
private fun ProfileItemInactiveLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfileItem(
            profile = previewProfileInactive,
            isActive = false,
            onSwitch = {}, onEdit = {}, onDelete = {},
        )
    }
}

@Preview(showBackground = true, name = "ProfileFormDialog Create - Light")
@Composable
private fun ProfileFormDialogCreateLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfileFormDialog(
            initialProfile = null,
            titleRes = R.string.profiles_create_dialog_title,
            onConfirm = { _, _, _, _, _, _ -> },
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "ProfileFormDialog Create - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileFormDialogCreateDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ProfileFormDialog(
            initialProfile = null,
            titleRes = R.string.profiles_create_dialog_title,
            onConfirm = { _, _, _, _, _, _ -> },
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "ProfileFormDialog Edit + Share - Light")
@Composable
private fun ProfileFormDialogEditShareLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ProfileFormDialog(
            initialProfile = previewProfileInactive,
            titleRes = R.string.profiles_edit_dialog_title,
            onConfirm = { _, _, _, _, _, _ -> },
            onDismiss = {},
            onShareTransactionsToggle = {},
        )
    }
}

@Preview(
    showBackground = true,
    name = "ProfileFormDialog Edit + Share - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ProfileFormDialogEditShareDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ProfileFormDialog(
            initialProfile = previewProfileInactive,
            titleRes = R.string.profiles_edit_dialog_title,
            onConfirm = { _, _, _, _, _, _ -> },
            onDismiss = {},
            onShareTransactionsToggle = {},
        )
    }
}

@Preview(showBackground = true, name = "ColorSwatch - Light")
@Composable
private fun ColorSwatchLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            ColorSwatch(colorValue = 0xFF6650A4L, isSelected = true, onClick = {})
            ColorSwatch(colorValue = 0xFF4CAF50L, isSelected = false, onClick = {})
            ColorSwatch(colorValue = 0xFFEF5350L, isSelected = false, onClick = {})
        }
    }
}
