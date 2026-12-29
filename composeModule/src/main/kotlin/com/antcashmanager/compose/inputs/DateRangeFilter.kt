package com.antcashmanager.compose.inputs

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.compose.R
import com.antcashmanager.compose.foundation.SpacingSize
import com.antcashmanager.compose.foundation.VerticalSpacer
import com.antcashmanager.compose.foundation.AppText
import com.antcashmanager.compose.theme.AntCashManagerTheme
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Componente collapsibile per filtrare per intervallo di date.
 * Mostra preset e picker personalizzati con stato di espansione persistente.
 *
 * @param expanded Stato di espansione del componente
 * @param onExpandedChange Callback quando lo stato di espansione cambia
 */
@Composable
fun DateRangeFilter(
    selectedPresetIndex: Int,
    presets: List<Pair<Int, String>>,
    displayText: String,
    dateRangeFrom: Long,
    dateRangeTo: Long,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onPresetSelected: (Int) -> Unit,
    onFromDateEdit: () -> Unit,
    onToDateEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormat = SimpleDateFormat("dd MMM", LocalLocale.current.platformLocale)
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300),
        label = "chevron_rotation",
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header - Collapsible trigger
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(
                            enabled = true,
                            onClickLabel =
                                if (expanded) {
                                    stringResource(R.string.common_collapse)
                                } else {
                                    stringResource(
                                        R.string.common_expand,
                                    )
                                },
                        ) { onExpandedChange(!expanded) }
                        .semantics {
                            contentDescription =
                                if (expanded) {
                                    "Filtro date espanso, tocca per comprimere"
                                } else {
                                    "Filtro date compresso, tocca per espandere"
                                }
                        }
                        .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AppText(
                    text = displayText,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription =
                        if (expanded) {
                            stringResource(R.string.common_collapse)
                        } else {
                            stringResource(
                                R.string.common_expand,
                            )
                        },
                    tint = MaterialTheme.colorScheme.primary,
                    modifier =
                        Modifier
                            .graphicsLayer(rotationZ = rotationAngle)
                            .size(24.dp),
                )
            }

            // Expandable content
            if (expanded) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    // Preset chips - scrollabili orizzontalmente, colorate
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        presets.forEachIndexed { index, (labelRes, _) ->
                            FilterChip(
                                selected = selectedPresetIndex == index,
                                onClick = { onPresetSelected(index) },
                                label = {
                                    AppText(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors =
                                    androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                            )
                        }
                    }

                    VerticalSpacer(SpacingSize.XS)

                    // Custom date range
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AppText(
                            text =
                                stringResource(
                                    R.string.charts_from,
                                    dateFormat.format(Date(dateRangeFrom)),
                                ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        val editStartDateDesc =
                            stringResource(R.string.date_range_start_desc, dateFormat.format(Date(dateRangeFrom)))
                        IconButton(
                            onClick = onFromDateEdit,
                            modifier =
                                Modifier
                                    .size(48.dp)
                                    .semantics {
                                        contentDescription = editStartDateDesc
                                    },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }

                        AppText(
                            text =
                                stringResource(
                                    R.string.charts_to,
                                    dateFormat.format(Date(dateRangeTo)),
                                ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onToDateEdit,
                            modifier =
                                Modifier
                                    .size(48.dp)
                                    .semantics {
                                        contentDescription =
                                            "Modifica data fine: ${dateFormat.format(Date(dateRangeTo))}"
                                    },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    VerticalSpacer(SpacingSize.XS)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DateRangeFilterPreview() {
    AntCashManagerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            // Today preset - collapsed
            DateRangeFilter(
                selectedPresetIndex = 0,
                presets =
                    listOf(
                        R.string.range_label_today to "today",
                        R.string.range_week to "week",
                        R.string.range_month to "month",
                        R.string.range_year to "year",
                    ),
                displayText = "Today",
                dateRangeFrom = System.currentTimeMillis() - (24 * 60 * 60 * 1000),
                dateRangeTo = System.currentTimeMillis(),
                expanded = false,
                onExpandedChange = {},
                onPresetSelected = {},
                onFromDateEdit = {},
                onToDateEdit = {},
            )

            VerticalSpacer(SpacingSize.MD)

            // Week preset - collapsed
            DateRangeFilter(
                selectedPresetIndex = 1,
                presets =
                    listOf(
                        R.string.range_label_today to "today",
                        R.string.range_week to "week",
                        R.string.range_month to "month",
                        R.string.range_year to "year",
                    ),
                displayText = "This week",
                dateRangeFrom = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000),
                dateRangeTo = System.currentTimeMillis(),
                expanded = false,
                onExpandedChange = {},
                onPresetSelected = {},
                onFromDateEdit = {},
                onToDateEdit = {},
            )

            VerticalSpacer(SpacingSize.MD)

            // Custom range - collapsed
            DateRangeFilter(
                selectedPresetIndex = 1, // But with different dates to show custom
                presets =
                    listOf(
                        R.string.range_label_today to "today",
                        R.string.range_week to "week",
                        R.string.range_month to "month",
                        R.string.range_year to "year",
                    ),
                displayText = "Custom: 10 Nov-15 Nov",
                dateRangeFrom = System.currentTimeMillis() - (15 * 24 * 60 * 60 * 1000), // 15 days ago
                dateRangeTo = System.currentTimeMillis() - (5 * 24 * 60 * 60 * 1000), // 5 days ago
                expanded = false,
                onExpandedChange = {},
                onPresetSelected = {},
                onFromDateEdit = {},
                onToDateEdit = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DateRangeFilterExpandedPreview() {
    AntCashManagerTheme {
        DateRangeFilter(
            selectedPresetIndex = 2,
            presets =
                listOf(
                    R.string.range_label_today to "today",
                    R.string.range_week to "week",
                    R.string.range_month to "month",
                    R.string.range_year to "year",
                ),
            displayText = "This month",
            dateRangeFrom = System.currentTimeMillis() - (30 * 24 * 60 * 60 * 1000),
            dateRangeTo = System.currentTimeMillis(),
            expanded = true,
            onExpandedChange = {},
            onPresetSelected = {},
            onFromDateEdit = {},
            onToDateEdit = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(
    name = "DateRangeFilter - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun DateRangeFilterPreviewDark() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        DateRangeFilter(
            selectedPresetIndex = 1,
            presets =
                listOf(
                    R.string.range_label_today to "today",
                    R.string.range_week to "week",
                    R.string.range_month to "month",
                    R.string.range_year to "year",
                ),
            displayText = "This week",
            dateRangeFrom = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000),
            dateRangeTo = System.currentTimeMillis(),
            expanded = true,
            onExpandedChange = {},
            onPresetSelected = {},
            onFromDateEdit = {},
            onToDateEdit = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(name = "DateRangeFilter - Accessibility", showBackground = true, fontScale = 1.5f)
@Composable
private fun DateRangeFilterPreviewAccessibility() {
    DateRangeFilterPreview()
}
