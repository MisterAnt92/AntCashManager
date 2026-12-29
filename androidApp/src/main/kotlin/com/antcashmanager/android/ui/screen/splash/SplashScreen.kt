package com.antcashmanager.android.ui.screen.splash

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

/**
 * SplashScreen - Placeholder mostrato all'avvio finché `hasSeenFunctionalityPrompt` non è caricato dal DataStore.
 *
 * Solo l'icona (stessa dell'OS splash, per una transizione continua) su sfondo del tema:
 * nessuno spinner, così appena il flag è pronto compare direttamente lo skeleton della schermata.
 */
@Composable
fun SplashScreen() {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = stringResource(R.string.app_icon_description),
            modifier = Modifier.size(120.dp),
        )
    }
}

@Preview(showBackground = true, name = "SplashScreen - Light")
@Composable
private fun SplashScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SplashScreen()
    }
}

@Preview(showBackground = true, name = "SplashScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SplashScreen()
    }
}

@Preview(showBackground = true, name = "SplashScreen - 2x", fontScale = 2.0f)
@Composable
private fun SplashScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SplashScreen()
    }
}
