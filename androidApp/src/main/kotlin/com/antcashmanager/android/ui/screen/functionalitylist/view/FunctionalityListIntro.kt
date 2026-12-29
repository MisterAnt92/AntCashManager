package com.antcashmanager.android.ui.screen.functionalitylist.view

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

/**
 * Intestazione della schermata "App functionality": icona dell'app e una riga che spiega
 * che è gratuita e che i dati restano in locale sul dispositivo. Primo elemento della lista
 * scrollabile, subito prima delle categorie.
 */
@Composable
internal fun FunctionalityListIntro(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_ant_mascot),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
        )
        AppText(
            text = stringResource(R.string.functionality_list_intro_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        AppText(
            text = stringResource(R.string.functionality_list_intro_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// PREVIEWS — FunctionalityListIntro
// ══════════════════════════════════════════════════════════════════════════════

@Preview(showBackground = true, name = "FunctionalityListIntro - Light")
@Composable
private fun FunctionalityListIntroLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityListIntro()
    }
}

@Preview(showBackground = true, name = "FunctionalityListIntro - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FunctionalityListIntroDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        FunctionalityListIntro()
    }
}

@Preview(showBackground = true, name = "FunctionalityListIntro - 2x", fontScale = 2.0f)
@Composable
private fun FunctionalityListIntroLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        FunctionalityListIntro()
    }
}
