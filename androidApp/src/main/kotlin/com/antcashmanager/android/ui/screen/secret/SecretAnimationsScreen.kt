package com.antcashmanager.android.ui.screen.secret

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.antcashmanager.android.BuildConfig
import com.antcashmanager.android.R
import com.antcashmanager.android.navigation.safePopBackStack
import com.antcashmanager.android.ui.components.animation.AntEasterEggAnimation
import com.antcashmanager.android.ui.components.animation.AntSplashScreen
import com.antcashmanager.android.ui.components.animation.TransactionSkeletonLoader
import com.antcashmanager.android.ui.components.button.AppButton
import com.antcashmanager.android.ui.components.festive.FestiveOverlay
import com.antcashmanager.android.ui.components.text.AppText
import com.antcashmanager.android.ui.festive.FestiveVariant
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import kotlinx.coroutines.delay

/** Animations that can be replayed from the hidden section. */
enum class SecretAnimation(val labelRes: Int) {
    SNOW(R.string.secret_animations_button_snow),
    ICE(R.string.secret_animations_button_ice),
    GIFT(R.string.secret_animations_button_gift),
    SANTA(R.string.secret_animations_button_santa),
    EASTER_EGG(R.string.secret_animations_button_easter_egg),
    SPLASH(R.string.secret_animations_button_splash),
    SKELETON(R.string.secret_animations_button_skeleton),
}

/** Hidden section, opened by 7 taps on the version in the drawer. Replays every animation on demand. */
@Composable
fun SecretAnimationsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    SecretAnimationsContent(
        onBack = { navController.safePopBackStack() },
        modifier = modifier,
    )
}

@Composable
internal fun SecretAnimationsContent(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Only one animation plays at a time.
    var playing by remember { mutableStateOf<SecretAnimation?>(null) }
    // The hat demo shows the hat on a sample label for a few seconds. Each tap bumps the id, so a
    // second tap restarts the timer instead of being ignored while the hat is already visible.
    var hatDemoId by remember { mutableIntStateOf(0) }
    var showHat by remember { mutableStateOf(false) }

    LaunchedEffect(hatDemoId) {
        if (hatDemoId > 0) {
            showHat = true
            delay(HAT_DEMO_MILLIS)
            showHat = false
        }
    }
    LaunchedEffect(playing) {
        if (playing == SecretAnimation.SKELETON) {
            delay(SKELETON_DEMO_MILLIS)
            playing = null
        }
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.common_back),
                    )
                }
                AppText(
                    text = stringResource(R.string.secret_animations_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            AppText(
                text = stringResource(R.string.secret_animations_hat_sample),
                style = MaterialTheme.typography.titleLarge,
                forceFestiveHat = showHat,
            )
            AppButton(
                text = stringResource(R.string.secret_animations_button_hat),
                modifier = Modifier.fillMaxWidth(),
                onClick = { hatDemoId++ },
            )

            SecretAnimation.entries.forEach { animation ->
                AppButton(
                    text = stringResource(animation.labelRes),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { playing = animation },
                )
            }
        }

        when (playing) {
            SecretAnimation.SNOW -> FestiveOverlay(variant = FestiveVariant.SNOW, onFinished = { playing = null })
            SecretAnimation.ICE -> FestiveOverlay(variant = FestiveVariant.ICE, onFinished = { playing = null })
            SecretAnimation.GIFT -> FestiveOverlay(variant = FestiveVariant.GIFT, onFinished = { playing = null })
            SecretAnimation.SANTA -> FestiveOverlay(variant = FestiveVariant.SANTA, onFinished = { playing = null })
            SecretAnimation.EASTER_EGG ->
                AntEasterEggAnimation(
                    versionName = BuildConfig.VERSION_NAME,
                    onDismiss = { playing = null },
                )
            SecretAnimation.SPLASH -> AntSplashScreen(onAnimationFinished = { playing = null })
            SecretAnimation.SKELETON ->
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .clickable { playing = null },
                ) {
                    TransactionSkeletonLoader()
                }
            null -> Unit
        }
    }
}

private const val HAT_DEMO_MILLIS = 3_000L
private const val SKELETON_DEMO_MILLIS = 2_500L

@Preview(showBackground = true, name = "SecretAnimationsScreen - Light")
@Composable
private fun SecretAnimationsScreenLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SecretAnimationsScreen(navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "SecretAnimationsScreen - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SecretAnimationsScreenDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SecretAnimationsScreen(navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "SecretAnimationsScreen - 2x", fontScale = 2.0f)
@Composable
private fun SecretAnimationsScreenLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SecretAnimationsScreen(navController = rememberNavController())
    }
}

@Preview(showBackground = true, name = "SecretAnimations - Light")
@Composable
private fun SecretAnimationsLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SecretAnimationsContent(onBack = {})
    }
}

@Preview(showBackground = true, name = "SecretAnimations - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SecretAnimationsDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SecretAnimationsContent(onBack = {})
    }
}

@Preview(showBackground = true, name = "SecretAnimations - 2x", fontScale = 2.0f)
@Composable
private fun SecretAnimationsLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SecretAnimationsContent(onBack = {})
    }
}
