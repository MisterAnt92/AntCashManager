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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** How each falling particle is drawn. */
enum class FlakeShape {
    /** A simple round flake (also used for confetti). */
    DOT,

    /** A six-armed ice crystal that slowly rotates while it falls. */
    CRYSTAL,
}

/** One falling particle. Speeds and wobble frequencies are integers so every loop is seamless. */
private data class FallingParticle(
    val startX: Float,
    val startY: Float,
    val cycles: Int,
    val sizeDp: Float,
    val alpha: Float,
    val phase: Float,
    val wobbleAmp: Float,
    val wobbleCycles: Int,
    val colorIndex: Int,
)

private fun randomParticle(colorCount: Int, shape: FlakeShape): FallingParticle =
    FallingParticle(
        startX = Random.nextFloat(),
        startY = Random.nextFloat(),
        cycles = Random.nextInt(1, 3),
        // Crystals are drawn larger than round flakes so their arms stay readable.
        sizeDp = if (shape == FlakeShape.CRYSTAL) 5f + Random.nextFloat() * 3f else 1.5f + Random.nextFloat() * 2.5f,
        alpha = 0.5f + Random.nextFloat() * 0.5f,
        phase = Random.nextFloat(),
        wobbleAmp = 0.01f + Random.nextFloat() * 0.02f,
        wobbleCycles = Random.nextInt(1, 3),
        colorIndex = Random.nextInt(colorCount),
    )

/** Dark halo drawn under each flake so white flakes stay visible on light backgrounds. */
private val FlakeOutline = Color.Black.copy(alpha = 0.25f)

/**
 * Falling particles: white round flakes by default ([FlakeShape.DOT]), or rotating ice crystals
 * ([FlakeShape.CRYSTAL]). Also reusable for confetti (see [GiftBox]).
 *
 * Particles are generated once and positioned from a single looping animation progress, so there
 * are no per-frame allocations beyond the draw calls. Purely decorative: it does not consume touches.
 */
@Composable
fun SnowFall(
    modifier: Modifier = Modifier,
    particleCount: Int = 60,
    colors: List<Color> = listOf(Color.White),
    durationMillis: Int = 6000,
    shape: FlakeShape = FlakeShape.DOT,
) {
    val particles = remember(particleCount, colors.size, shape) {
        List(particleCount) { randomParticle(colors.size, shape) }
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
            val center = Offset(x, y)
            val color = colors[particle.colorIndex].copy(alpha = particle.alpha)
            val sizePx = particle.sizeDp.dp.toPx()
            when (shape) {
                FlakeShape.DOT -> {
                    drawCircle(color = FlakeOutline, radius = sizePx + 1.dp.toPx(), center = center)
                    drawCircle(color = color, radius = sizePx, center = center)
                }
                FlakeShape.CRYSTAL -> {
                    // Full turn over one loop, offset by phase: integer cycles keep the loop seamless.
                    val angle = (particle.phase + progress * particle.cycles) * 2 * PI.toFloat()
                    drawIceCrystal(center, sizePx, angle, FlakeOutline, strokeWidth = 2.5.dp.toPx())
                    drawIceCrystal(center, sizePx, angle, color, strokeWidth = 1.2.dp.toPx())
                }
            }
        }
    }
}

/**
 * Six arms from [center] with one pair of short branches per arm, rotated by [angle].
 * Drawn as strokes only, so it is cheap enough for dozens of particles per frame.
 */
private fun DrawScope.drawIceCrystal(
    center: Offset,
    radius: Float,
    angle: Float,
    color: Color,
    strokeWidth: Float,
) {
    // No per-call collections: this runs for every crystal on every frame.
    val branchLength = radius * 0.35f
    for (arm in 0 until 6) {
        val a = angle + arm * PI.toFloat() / 3f
        val dirX = cos(a)
        val dirY = sin(a)
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x + dirX * radius, center.y + dirY * radius),
            strokeWidth = strokeWidth,
        )

        // One branch pair near the tip of each arm.
        val branchStart = Offset(center.x + dirX * radius * 0.6f, center.y + dirY * radius * 0.6f)
        val leftAngle = a - PI.toFloat() / 4f
        val rightAngle = a + PI.toFloat() / 4f
        drawLine(
            color = color,
            start = branchStart,
            end = Offset(branchStart.x + cos(leftAngle) * branchLength, branchStart.y + sin(leftAngle) * branchLength),
            strokeWidth = strokeWidth,
        )
        drawLine(
            color = color,
            start = branchStart,
            end = Offset(branchStart.x + cos(rightAngle) * branchLength, branchStart.y + sin(rightAngle) * branchLength),
            strokeWidth = strokeWidth,
        )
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
            SnowFall(shape = FlakeShape.CRYSTAL, particleCount = 30)
        }
    }
}
