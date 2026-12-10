package com.antcashmanager.android.ui.components.festive

import android.content.res.Configuration
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.festive.FestiveVariant
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.android.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

/**
 * Full-screen festive animation shown once per cold start during December.
 *
 * Picks one [FestiveVariant] at random (snow, ice crystals, gift box or Santa with his sack) and
 * calls [onFinished] after [durationMillis], or immediately on tap. The duration defaults per
 * variant (Santa needs longer to cross the screen). When "reduce motion" is enabled the animation
 * is skipped entirely and [onFinished] is called right away.
 */
@Composable
fun FestiveOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    variant: FestiveVariant = remember { FestiveVariant.entries.random() },
    durationMillis: Long? = null,
    dismissOnTap: Boolean = true,
) {
    val reduceMotion = LocalReduceMotion.current
    val currentOnFinished by rememberUpdatedState(onFinished)
    val duration = durationMillis ?: if (variant == FestiveVariant.SANTA) SANTA_DURATION_MILLIS else DEFAULT_DURATION_MILLIS

    LaunchedEffect(reduceMotion, duration) {
        if (reduceMotion) {
            currentOnFinished()
        } else {
            delay(duration)
            currentOnFinished()
        }
    }

    if (reduceMotion) return

    Box(
        modifier =
            modifier
                .fillMaxSize()
                // When dismissOnTap is false the overlay must not consume touches (e.g. inside a dialog).
                .then(
                    if (dismissOnTap) {
                        Modifier.pointerInput(Unit) { detectTapGestures { currentOnFinished() } }
                    } else {
                        Modifier
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        when (variant) {
            FestiveVariant.SNOW -> SnowFall(particleCount = 70, shape = FlakeShape.DOT)
            FestiveVariant.ICE -> SnowFall(particleCount = 30, shape = FlakeShape.CRYSTAL)
            FestiveVariant.GIFT -> GiftBox()
            FestiveVariant.SANTA -> SantaPassing(durationMillis = duration.toInt())
        }
    }
}

private const val DEFAULT_DURATION_MILLIS = 4000L
private const val SANTA_DURATION_MILLIS = 5000L

@Preview(showBackground = true, name = "FestiveOverlay - Light")
@Composable
private fun FestiveOverlayLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            FestiveOverlay(onFinished = {}, variant = FestiveVariant.GIFT, durationMillis = Long.MAX_VALUE)
        }
    }
}

@Preview(showBackground = true, name = "FestiveOverlay - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FestiveOverlayDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            FestiveOverlay(onFinished = {}, variant = FestiveVariant.SNOW, durationMillis = Long.MAX_VALUE)
        }
    }
}

@Preview(showBackground = true, name = "FestiveOverlay - 2x", fontScale = 2.0f)
@Composable
private fun FestiveOverlayLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            FestiveOverlay(onFinished = {}, variant = FestiveVariant.SNOW, durationMillis = Long.MAX_VALUE)
        }
    }
}
