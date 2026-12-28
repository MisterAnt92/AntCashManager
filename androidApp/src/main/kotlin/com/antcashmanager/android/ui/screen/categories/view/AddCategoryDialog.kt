package com.antcashmanager.android.ui.screen.categories.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.common.AppSwitch
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.components.layout.VerticalSpacer
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Category

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCategoryDialog(
    categoryToEdit: Category? = null,
    onConfirm: (String, String, Long, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(categoryToEdit?.name ?: "") }
    var selectedColor by remember { mutableLongStateOf(categoryToEdit?.color ?: categoryColors.first()) }
    var selectedIcon by remember { mutableStateOf(categoryToEdit?.icon ?: "category") }
    var isHidden by remember { mutableStateOf(categoryToEdit?.isHidden ?: false) }

    val isEditing = categoryToEdit != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            AppText(
                stringResource(
                    if (isEditing) R.string.profiles_edit_dialog_title else R.string.categories_add,
                ),
            )
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
            ) {
                // Category Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { AppText(stringResource(R.string.categories_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                VerticalSpacer(SpacingSize.MD)

                // Visibility Toggle (solo categorie custom in edit mode)
                if (isEditing && categoryToEdit?.isDefault == false) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppText(
                            text = stringResource(if (isHidden) R.string.categories_show else R.string.categories_hide),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        AppSwitch(
                            checked = isHidden,
                            onCheckedChange = { isHidden = it },
                        )
                    }
                    VerticalSpacer(SpacingSize.MD)
                }

                // Icon Selection
                AppText(
                    text = stringResource(R.string.categories_icon_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                VerticalSpacer(SpacingSize.XS)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    categoryIconMap.forEach { (iconKey, iconVector) ->
                        val isSelected = iconKey == selectedIcon
                        Box(
                            modifier =
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                    )
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                2.dp,
                                                MaterialTheme.colorScheme.primary,
                                                CircleShape,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .selectable(
                                        selected = isSelected,
                                        onClick = { selectedIcon = iconKey },
                                        role = Role.RadioButton,
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = getIconContentDescription(iconKey),
                                tint =
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
                VerticalSpacer(SpacingSize.MD)

                // Color Selection
                AppText(
                    text = stringResource(R.string.categories_color_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                VerticalSpacer(SpacingSize.XS)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categoryColors.forEachIndexed { index, color ->
                        val isSelected = color == selectedColor
                        val colorOptionDesc = stringResource(R.string.categories_color_option_desc, index + 1)
                        Box(
                            modifier =
                                Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(color))
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                3.dp,
                                                MaterialTheme.colorScheme.primary,
                                                CircleShape,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .semantics {
                                        contentDescription = colorOptionDesc
                                    }
                                    .selectable(
                                        selected = isSelected,
                                        onClick = { selectedColor = color },
                                        role = Role.RadioButton,
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = stringResource(R.string.categories_selected),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            name.trim(),
                            selectedIcon,
                            selectedColor,
                            isHidden,
                        )
                    }
                },
                enabled = name.isNotBlank(),
            ) {
                AppText(stringResource(if (isEditing) R.string.add_transaction_save else R.string.dialog_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { AppText(stringResource(R.string.common_cancel)) }
        },
    )
}

@Preview(showBackground = true, name = "AddCategoryDialog - Light")
@Composable
private fun AddCategoryDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AddCategoryDialog(
            onConfirm = { _, _, _, _ -> },
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "AddCategoryDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddCategoryDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        AddCategoryDialog(
            onConfirm = { _, _, _, _ -> },
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "AddCategoryDialog - 2x", fontScale = 2.0f)
@Composable
private fun AddCategoryDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        AddCategoryDialog(
            onConfirm = { _, _, _, _ -> },
            onDismiss = {},
        )
    }
}
