package com.antcashmanager.android.ui.components.card

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.components.layout.SpacingSize
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

/**
 * Riga di card affiancate con altezza uniforme: tutte le celle si estendono
 * fino alla più alta. Il gutter è [SpacingSize.MD].
 *
 * Ogni figlio deve usare [equalHeightCell] come modifier, altrimenti non viene
 * esteso in altezza. Con un numero dispari di celle, l'ultima riempie lo spazio
 * rimanente con uno `Spacer(Modifier.weight(1f))`.
 */
@Composable
fun EqualHeightRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(SpacingSize.MD.dp),
        verticalAlignment = Alignment.Top,
        content = content,
    )
}

/**
 * Modifier per una cella di [EqualHeightRow]: occupa la stessa larghezza delle
 * altre celle e si estende all'altezza comune della riga.
 */
fun RowScope.equalHeightCell(modifier: Modifier = Modifier): Modifier =
    modifier.weight(1f).fillMaxHeight()

@Preview(name = "EqualHeightRow - Light", showBackground = true)
@Composable
private fun EqualHeightRowPreviewLight() {
    AntCashManagerTheme(dynamicColor = false) {
        EqualHeightRowPreviewContent()
    }
}

@Preview(name = "EqualHeightRow - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun EqualHeightRowPreviewDark() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        EqualHeightRowPreviewContent()
    }
}

@Preview(name = "EqualHeightRow - FontScale 2x", showBackground = true, fontScale = 2.0f)
@Composable
private fun EqualHeightRowPreviewLargeFont() {
    AntCashManagerTheme(dynamicColor = false) {
        EqualHeightRowPreviewContent()
    }
}

@Composable
private fun EqualHeightRowPreviewContent() {
    EqualHeightRow(modifier = Modifier.padding(SpacingSize.MD.dp)) {
        Card(modifier = equalHeightCell()) {
            Column(modifier = Modifier.padding(SpacingSize.MD.dp)) {
                Text(text = "Entrate", style = MaterialTheme.typography.labelLarge)
                Text(text = "€0,00", style = MaterialTheme.typography.titleMedium)
            }
        }
        Card(modifier = equalHeightCell()) {
            Column(modifier = Modifier.padding(SpacingSize.MD.dp)) {
                Text(text = "Uscite", style = MaterialTheme.typography.labelLarge)
                Text(text = "€300,40", style = MaterialTheme.typography.titleMedium)
                Text(text = "↘ 28%", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
