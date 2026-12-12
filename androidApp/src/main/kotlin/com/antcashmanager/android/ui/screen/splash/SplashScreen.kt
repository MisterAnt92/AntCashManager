package com.antcashmanager.android.ui.screen.splash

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
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.R

/**
 * SplashScreen - Placeholder mostrato all'avvio finché `isTutorialCompleted` non è caricato dal DataStore.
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
