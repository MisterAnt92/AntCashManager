package com.antcashmanager.android.ui.screen.functionalityList.view

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityCategorySpec
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityItemSpec
import com.antcashmanager.android.ui.screen.functionalityList.FunctionalityListConstant
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

/**
 * Riga espandibile per una categoria di funzionalità: tap sull'intestazione mostra/nasconde
 * l'elenco delle funzionalità della categoria.
 */
@Composable
internal fun FunctionalityCategoryCard(
    category: FunctionalityCategorySpec,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300),
        label = "functionality_chevron_rotation",
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        enabled = true,
                        onClick = onToggle,
                        interactionSource = remember { MutableInteractionSource() },
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                AppText(
                    text = stringResource(category.titleResId),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(rotationAngle),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    category.items.forEach { item ->
                        FunctionalityItemRow(item)
                    }
                    FunctionalityExampleBox(exampleResId = category.exampleResId)
                }
            }
        }
    }
}

/** Riquadro "esempio" in fondo alla categoria espansa: una frase concreta e colloquiale. */
@Composable
private fun FunctionalityExampleBox(exampleResId: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        AppText(
            text = stringResource(exampleResId),
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FunctionalityItemRow(item: FunctionalityItemSpec) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column {
            AppText(
                text = stringResource(item.titleResId),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            AppText(
                text = stringResource(item.descriptionResId),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — FunctionalityCategoryCard
// ══════════════════════════════════════════════════════════════════════════════

private val previewCategory = FunctionalityListConstant.categories.first()

@Preview(showBackground = true, name = "FunctionalityCategoryCard - Light")
@Composable
private fun FunctionalityCategoryCardLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityCategoryCard(category = previewCategory, expanded = true, onToggle = {})
    }
}

@Preview(showBackground = true, name = "FunctionalityCategoryCard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FunctionalityCategoryCardDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        FunctionalityCategoryCard(category = previewCategory, expanded = false, onToggle = {})
    }
}

@Preview(showBackground = true, name = "FunctionalityCategoryCard - 2x", fontScale = 2.0f)
@Composable
private fun FunctionalityCategoryCardLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityCategoryCard(category = previewCategory, expanded = true, onToggle = {})
    }
}
