package com.antcashmanager.android.ui.screen.settings.view

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.dialog.AppHelpDialog
import com.antcashmanager.android.ui.components.dialog.HelpDialogFeatureSpec
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.AppTheme

@Composable
fun ThemeSelectionDialog(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(imageVector = Icons.Default.Palette, contentDescription = null) },
        title = { AppText(stringResource(R.string.dialog_choose_theme)) },
        text = {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement
                        .spacedBy(12.dp),
            ) {
                AppTheme.entries.forEach { theme ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onThemeSelected(theme) },
                    ) {
                        RadioButton(
                            selected = currentTheme == theme,
                            onClick = { onThemeSelected(theme) },
                        )
                        AppText(
                            text =
                                stringResource(
                                    when (theme) {
                                        AppTheme.LIGHT -> R.string.settings_theme_light
                                        AppTheme.DARK -> R.string.settings_theme_dark
                                        AppTheme.SYSTEM -> R.string.settings_theme_system
                                        AppTheme.ANNA -> R.string.settings_theme_anna
                                    },
                                ),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_close))
            }
        },
    )
}

@Composable
fun LanguageSelectionDialog(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(imageVector = Icons.Default.Language, contentDescription = null) },
        title = { AppText(stringResource(R.string.dialog_choose_language)) },
        text = {
            Column(
                modifier =
                    Modifier
                        .padding(top = 12.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement
                        .spacedBy(10.dp),
            ) {
                AppLanguage.entries.forEach { language ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onLanguageSelected(language) }
                                .padding(vertical = 4.dp),
                    ) {
                        RadioButton(
                            selected = currentLanguage == language,
                            onClick = { onLanguageSelected(language) },
                        )
                        AppText(
                            text =
                                stringResource(
                                    when (language) {
                                        AppLanguage.SYSTEM -> R.string.language_system
                                        AppLanguage.ENGLISH -> R.string.language_english
                                        AppLanguage.ITALIAN -> R.string.language_italian
                                        AppLanguage.FRENCH -> R.string.language_french
                                        AppLanguage.GERMAN -> R.string.language_german
                                        AppLanguage.SPANISH -> R.string.language_spanish
                                        AppLanguage.CHINESE_SIMPLIFIED -> R.string.language_chinese_simplified
                                        AppLanguage.CHINESE_TRADITIONAL -> R.string.language_chinese_traditional
                                        AppLanguage.JAPANESE -> R.string.language_japanese
                                        AppLanguage.POLISH -> R.string.language_polish
                                        AppLanguage.HINDI -> R.string.language_hindi
                                        AppLanguage.RUSSIAN -> R.string.language_russian
                                        AppLanguage.UKRAINIAN -> R.string.language_ukrainian
                                        AppLanguage.KOREAN -> R.string.language_korean
                                    },
                                ),
                            modifier = Modifier.padding(start = 8.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_close))
            }
        },
    )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { AppText(stringResource(R.string.privacy_policy_title)) },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
            ) {
                AppText(
                    text = stringResource(R.string.privacy_policy_content),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_close))
            }
        },
    )
}

@Composable
fun ThirdPartyLibrariesDialog(onDismiss: () -> Unit) {
    val libraries =
        listOf(
            "Jetpack Compose" to "Google",
            "Room" to "Google",
            "Coroutines" to "JetBrains",
            "Hilt" to "Google",
            "Timber" to "Jake Wharton",
        )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { AppText(stringResource(R.string.settings_third_party_libraries)) },
        text = {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement
                        .spacedBy(12.dp),
            ) {
                libraries.forEach { (name, author) ->
                    Column {
                        AppText(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        AppText(
                            text = stringResource(R.string.settings_third_party_author, author),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_close))
            }
        },
    )
}

@Composable
fun HelpDialog(onDismiss: () -> Unit) {
    val helpFeatures =
        listOf(
            HelpDialogFeatureSpec(
                titleResId = R.string.help_settings_feature_theme_title,
                descriptionResId = R.string.help_settings_feature_theme_desc,
                icon = Icons.Default.Settings,
            ),
            HelpDialogFeatureSpec(
                titleResId = R.string.help_settings_feature_currency_title,
                descriptionResId = R.string.help_settings_feature_currency_desc,
                icon = Icons.Default.Settings,
            ),
            HelpDialogFeatureSpec(
                titleResId = R.string.help_settings_feature_language_title,
                descriptionResId = R.string.help_settings_feature_language_desc,
                icon = Icons.Default.Settings,
            ),
        )

    AppHelpDialog(
        titleResId = R.string.help_settings_title,
        descriptionResId = R.string.help_settings_desc,
        features = helpFeatures,
        onDismiss = onDismiss,
    )
}

@Preview(showBackground = true, name = "ThemeSelectionDialog - Light")
@Composable
private fun ThemeSelectionDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ThemeSelectionDialog(currentTheme = AppTheme.SYSTEM, onThemeSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "ThemeSelectionDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ThemeSelectionDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ThemeSelectionDialog(currentTheme = AppTheme.SYSTEM, onThemeSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "ThemeSelectionDialog - 2x", fontScale = 2.0f)
@Composable
private fun ThemeSelectionDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ThemeSelectionDialog(currentTheme = AppTheme.SYSTEM, onThemeSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "LanguageSelectionDialog - Light")
@Composable
private fun LanguageSelectionDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        LanguageSelectionDialog(currentLanguage = AppLanguage.ITALIAN, onLanguageSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "LanguageSelectionDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LanguageSelectionDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        LanguageSelectionDialog(currentLanguage = AppLanguage.ITALIAN, onLanguageSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "LanguageSelectionDialog - 2x", fontScale = 2.0f)
@Composable
private fun LanguageSelectionDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        LanguageSelectionDialog(currentLanguage = AppLanguage.ITALIAN, onLanguageSelected = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, name = "PrivacyPolicyDialog - Light")
@Composable
private fun PrivacyPolicyDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PrivacyPolicyDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "PrivacyPolicyDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PrivacyPolicyDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        PrivacyPolicyDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "PrivacyPolicyDialog - 2x", fontScale = 2.0f)
@Composable
private fun PrivacyPolicyDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        PrivacyPolicyDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "ThirdPartyLibrariesDialog - Light")
@Composable
private fun ThirdPartyLibrariesDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ThirdPartyLibrariesDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "ThirdPartyLibrariesDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ThirdPartyLibrariesDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ThirdPartyLibrariesDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "ThirdPartyLibrariesDialog - 2x", fontScale = 2.0f)
@Composable
private fun ThirdPartyLibrariesDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ThirdPartyLibrariesDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "HelpDialog - Light")
@Composable
private fun HelpDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HelpDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "HelpDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HelpDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        HelpDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, name = "HelpDialog - 2x", fontScale = 2.0f)
@Composable
private fun HelpDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        HelpDialog(onDismiss = {})
    }
}
