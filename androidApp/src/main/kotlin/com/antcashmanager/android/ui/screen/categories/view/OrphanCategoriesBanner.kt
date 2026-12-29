package com.antcashmanager.android.ui.screen.categories.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.surfaces.AppCategoryCard
import com.antcashmanager.compose.theme.AntCashManagerTheme
import com.antcashmanager.domain.model.Category
import com.antcashmanager.domain.model.OrphanCategory

/**
 * Banner che segnala le categorie orfane: nomi di categoria usati da transazioni ma assenti
 * dall'elenco categorie attuale (es. dopo un vecchio rename, o importate da un backup).
 * Nullo/vuoto -> non renderizza nulla.
 */
@Composable
fun OrphanCategoriesBanner(
    orphanCategories: List<OrphanCategory>,
    onReassignClick: (OrphanCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (orphanCategories.isEmpty()) return

    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
                AppText(
                    text = stringResource(R.string.categories_orphan_banner_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            VerticalSpacer(SpacingSize.SM)
            orphanCategories.forEach { orphan ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        AppText(
                            text = orphan.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        AppText(
                            text =
                                stringResource(
                                    R.string.categories_orphan_item_subtitle,
                                    orphan.transactionCount,
                                ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                    TextButton(onClick = { onReassignClick(orphan) }) {
                        AppText(
                            text = stringResource(R.string.categories_orphan_reassign_action),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }
    }
}

/** Dialog per scegliere la categoria esistente a cui riassegnare le transazioni di [orphan]. */
@Composable
fun ReassignOrphanCategoryDialog(
    orphan: OrphanCategory,
    categories: List<Category>,
    onSelectCategory: (Category) -> Unit,
    onDismiss: () -> Unit,
) {
    val candidateCategories = categories.filter { it.type == orphan.type }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                AppText(
                    text = stringResource(R.string.categories_orphan_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                AppText(
                    text = orphan.name,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(candidateCategories, key = { it.id }) { category ->
                    AppCategoryCard(
                        name = category.name,
                        icon = categoryIconMap[category.icon],
                        colorValue = category.color,
                        isSelected = false,
                        onClick = { onSelectCategory(category) },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                AppText(stringResource(R.string.common_cancel))
            }
        },
    )
}

@Preview(showBackground = true, name = "OrphanCategoriesBanner - Light")
@Composable
private fun OrphanCategoriesBannerLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        OrphanCategoriesBanner(
            orphanCategories =
                listOf(
                    OrphanCategory("Pranzi / Cenette fuori", "EXPENSE", 10),
                    OrphanCategory("Shopping", "EXPENSE", 1),
                ),
            onReassignClick = {},
        )
    }
}

@Preview(showBackground = true, name = "OrphanCategoriesBanner - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OrphanCategoriesBannerDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        OrphanCategoriesBanner(
            orphanCategories = listOf(OrphanCategory("Divertimento & Spettacolo", "EXPENSE", 2)),
            onReassignClick = {},
        )
    }
}

@Preview(showBackground = true, name = "OrphanCategoriesBanner - 2x", fontScale = 2.0f)
@Composable
private fun OrphanCategoriesBannerLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        OrphanCategoriesBanner(
            orphanCategories = listOf(OrphanCategory("Shopping", "EXPENSE", 1)),
            onReassignClick = {},
        )
    }
}

@Preview(showBackground = true, name = "ReassignOrphanCategoryDialog - Light")
@Composable
private fun ReassignOrphanCategoryDialogLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ReassignOrphanCategoryDialog(
            orphan = OrphanCategory("Pranzi / Cenette fuori", "EXPENSE", 10),
            categories =
                listOf(
                    Category(id = 1, name = "Cibo", icon = "restaurant", color = 0xFFFF6B6B, type = "EXPENSE"),
                    Category(id = 2, name = "Casa", icon = "home", color = 0xFF42A5F5, type = "EXPENSE"),
                ),
            onSelectCategory = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "ReassignOrphanCategoryDialog - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReassignOrphanCategoryDialogDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        ReassignOrphanCategoryDialog(
            orphan = OrphanCategory("Pranzi / Cenette fuori", "EXPENSE", 10),
            categories =
                listOf(
                    Category(id = 1, name = "Cibo", icon = "restaurant", color = 0xFFFF6B6B, type = "EXPENSE"),
                ),
            onSelectCategory = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, name = "ReassignOrphanCategoryDialog - 2x", fontScale = 2.0f)
@Composable
private fun ReassignOrphanCategoryDialogLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        ReassignOrphanCategoryDialog(
            orphan = OrphanCategory("Pranzi / Cenette fuori", "EXPENSE", 10),
            categories =
                listOf(
                    Category(id = 1, name = "Cibo", icon = "restaurant", color = 0xFFFF6B6B, type = "EXPENSE"),
                ),
            onSelectCategory = {},
            onDismiss = {},
        )
    }
}
