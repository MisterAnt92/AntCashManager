package com.antcashmanager.android.ui.components.festive

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** One falling particle. Speeds and wobble frequencies are integers so every loop is seamless. */
private data class FallingParticle(
    val startX: Float,
    val startY: Float,
    val cycles: Int,
    val radiusDp: Float,
    val alpha: Float,
    val phase: Float,
    val wobbleAmp: Float,
    val wobbleCycles: Int,
    val colorIndex: Int,
)

private fun randomParticle(colorCount: Int): FallingParticle =
    FallingParticle(
        startX = Random.nextFloat(),
        startY = Random.nextFloat(),
        cycles = Random.nextInt(1, 3),
        radiusDp = 1.5f + Random.nextFloat() * 2.5f,
        alpha = 0.5f + Random.nextFloat() * 0.5f,
        phase = Random.nextFloat(),
        wobbleAmp = 0.01f + Random.nextFloat() * 0.02f,
        wobbleCycles = Random.nextInt(1, 3),
        colorIndex = Random.nextInt(colorCount),
    )

/**
 * Falling particles (snowflakes by default, reusable for confetti).
 *
 * Particles are generated once and positioned from a single looping animation progress, so there
 * are no per-frame allocations beyond the draw calls. Purely decorative: it does not consume touches.
 */
@Composable
fun SnowFall(
    modifier: Modifier = Modifier,
    particleCount: Int = 60,
    colors: List<Color> = listOf(MaterialTheme.colorScheme.onSurfaceVariant),
    durationMillis: Int = 6000,
) {
    val particles = remember(particleCount, colors.size) {
        List(particleCount) { randomParticle(colors.size) }
    }
    val progress by rememberInfiniteTransition(label = "snowFall").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing)),
        label = "snowFallProgress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val wobble = sin((progress * particle.wobbleCycles + particle.phase) * 2 * PI.toFloat()) * particle.wobbleAmp
            val x = (((particle.startX + wobble) % 1f) + 1f) % 1f * size.width
            val y = ((particle.startY + progress * particle.cycles) % 1f) * size.height
            drawCircle(
                color = colors[particle.colorIndex].copy(alpha = particle.alpha),
                radius = particle.radiusDp.dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}

@Preview(showBackground = true, name = "SnowFall - Light")
@Composable
private fun SnowFallLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            SnowFall()
        }
    }
}

@Preview(showBackground = true, name = "SnowFall - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SnowFallDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            SnowFall()
        }
    }
}

@Preview(showBackground = true, name = "SnowFall - 2x", fontScale = 2.0f)
@Composable
private fun SnowFallLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            SnowFall()
        }
    }
}
