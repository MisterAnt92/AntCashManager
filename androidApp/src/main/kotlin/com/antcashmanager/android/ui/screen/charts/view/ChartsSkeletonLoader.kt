package com.antcashmanager.android.ui.screen.charts.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.components.animation.SkeletonLoader
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.screen.charts.ChartsConstant
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

/**
 * Placeholder for [ChartsScreen] while chart data loads.
 *
 * Mirrors the real layout: 4dp top inset, 16dp section gaps (MD), 80dp bottom
 * inset, chart heights from [ChartsConstant]. On expanded screens without a fold
 * the three chart cards are laid out in pairs (2-column grid), as in the real screen.
 */
@Composable
internal fun ChartsSkeletonLoader(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    isExpanded: Boolean = false,
) {
    val pieHeight = if (isExpanded) ChartsConstant.PIE_CHART_HEIGHT_TABLET_DP else ChartsConstant.PIE_CHART_HEIGHT_COMPACT_DP
    val barHeight = if (isExpanded) ChartsConstant.BAR_CHART_HEIGHT_TABLET_DP else ChartsConstant.BAR_CHART_HEIGHT_COMPACT_DP
    val topCategoriesHeight = 160

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPadding),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(SpacingSize.MD.dp),
    ) {
        // PeriodFilter chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingSize.XS.dp)) {
                repeat(5) {
                    SkeletonLoader(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        cornerRadius = 18,
                    )
                }
            }
        }

        // SummaryRow: 3 equal cards
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingSize.XS.dp)) {
                repeat(3) {
                    SkeletonLoader(
                        modifier = Modifier
                            .weight(1f)
                            .height(88.dp),
                        cornerRadius = 16,
                    )
                }
            }
        }

        if (isExpanded) {
            // 2-column grid: pie + bar, then top categories alone
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingSize.MD.dp)) {
                    SkeletonLoader(
                        modifier = Modifier.weight(1f).height(pieHeight.dp),
                        cornerRadius = 16,
                    )
                    SkeletonLoader(
                        modifier = Modifier.weight(1f).height(barHeight.dp),
                        cornerRadius = 16,
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingSize.MD.dp)) {
                    SkeletonLoader(
                        modifier = Modifier.weight(1f).height(topCategoriesHeight.dp),
                        cornerRadius = 16,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        } else {
            // ChartCard 1 — pie chart placeholder
            item {
                SkeletonLoader(
                    modifier = Modifier.fillMaxWidth(),
                    height = pieHeight.dp,
                    cornerRadius = 16,
                )
            }

            // ChartCard 2 — bar chart placeholder
            item {
                SkeletonLoader(
                    modifier = Modifier.fillMaxWidth(),
                    height = barHeight.dp,
                    cornerRadius = 16,
                )
            }

            // ChartCard 3 — top categories placeholder
            item {
                SkeletonLoader(
                    modifier = Modifier.fillMaxWidth(),
                    height = topCategoriesHeight.dp,
                    cornerRadius = 16,
                )
            }
        }
    }
}

@Preview(name = "ChartsSkeletonLoader - Light", showBackground = true)
@Composable
private fun ChartsSkeletonLoaderPreviewLight() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsSkeletonLoader()
    }
}

@Preview(
    name = "ChartsSkeletonLoader - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ChartsSkeletonLoaderPreviewDark() {
    AntCashManagerTheme(dynamicColor = false, darkTheme = true) {
        ChartsSkeletonLoader()
    }
}

@Preview(
    name = "ChartsSkeletonLoader - 2x Font",
    showBackground = true,
    fontScale = 2.0f,
)
@Composable
private fun ChartsSkeletonLoaderPreview2xFont() {
    AntCashManagerTheme(dynamicColor = false) {
        ChartsSkeletonLoader()
    }
}
