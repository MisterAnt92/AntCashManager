package com.antcashmanager.android.ui.screen.charts.view

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.dialog.AppHelpDialog
import com.antcashmanager.android.ui.components.dialog.HelpDialogFeatureSpec
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

@Composable
internal fun HelpDialog(onDismiss: () -> Unit) {
    val helpFeatures =
        listOf(
            HelpDialogFeatureSpec(
                titleResId = R.string.help_charts_feature_visualization_title,
                descriptionResId = R.string.help_charts_feature_visualization_desc,
                icon = Icons.Default.BarChart,
            ),
            HelpDialogFeatureSpec(
                titleResId = R.string.help_charts_feature_filters_title,
                descriptionResId = R.string.help_charts_feature_filters_desc,
                icon = Icons.Default.CalendarMonth,
            ),
            HelpDialogFeatureSpec(
                titleResId = R.string.help_charts_feature_analysis_title,
                descriptionResId = R.string.help_charts_feature_analysis_desc,
                icon = Icons.AutoMirrored.Default.TrendingUp,
            ),
        )

    AppHelpDialog(
        titleResId = R.string.help_charts_title,
        descriptionResId = R.string.help_charts_desc,
        features = helpFeatures,
        onDismiss = onDismiss,
    )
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
