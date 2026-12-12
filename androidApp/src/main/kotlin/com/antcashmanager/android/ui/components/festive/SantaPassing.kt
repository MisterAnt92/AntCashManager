package com.antcashmanager.android.ui.components.festive

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.theme.AntCashManagerTheme

private val SantaSuitRed = Color(0xFFD32F2F)
private val SantaFur = Color(0xFFFFFFFF)
private val SantaSkin = Color(0xFFF2C6A0)
private val SantaBelt = Color(0xFF212121)
private val SantaBuckle = Color(0xFFFFC107)
private val SantaSackBrown = Color(0xFF8D6E63)
private val SantaSackTie = Color(0xFFD32F2F)
private val SantaBoot = Color(0xFF3E2723)

/**
 * Santa flies across the screen from left to right, a gift sack over his shoulder.
 *
 * Horizontal position goes from just off the left edge to just off the right edge over
 * [durationMillis]; a gentle vertical bob makes it look like flight. Drawn only with [Canvas]
 * primitives (no bitmaps). Purely decorative: it does not consume touches.
 */
@Composable
fun SantaPassing(
    modifier: Modifier = Modifier,
    durationMillis: Long = 5000L,
) {
    val xFraction = remember { Animatable(-0.2f) }
    LaunchedEffect(Unit) {
        // tween takes an Int: clamp so very long durations (e.g. previews) cannot overflow.
        val crossingMillis = durationMillis.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
        xFraction.animateTo(1.2f, tween(crossingMillis, easing = LinearEasing))
    }
    val bob by rememberInfiniteTransition(label = "santaBob").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "santaBobProgress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawSantaWithSack(
            centerX = xFraction.value * size.width,
            centerY = size.height * 0.38f + bob * size.height * 0.02f,
            unit = size.width * 0.2f,
        )
    }
}

/**
 * Draws Santa centred on ([centerX], [centerY]) with [unit] as the scale reference.
 * Order matters: the sack and boots are drawn first so the body overlaps them.
 */
private fun DrawScope.drawSantaWithSack(centerX: Float, centerY: Float, unit: Float) {
    val s = unit

    // Sack slung over the left shoulder (behind Santa), with a red tie at the neck.
    val sack =
        Path().apply {
            moveTo(centerX - s * 0.25f, centerY - s * 0.15f)
            quadraticTo(centerX - s * 1.0f, centerY - s * 0.55f, centerX - s * 0.85f, centerY + s * 0.35f)
            lineTo(centerX - s * 0.2f, centerY + s * 0.45f)
            quadraticTo(centerX - s * 0.1f, centerY + s * 0.05f, centerX - s * 0.25f, centerY - s * 0.15f)
            close()
        }
    drawPath(path = sack, color = SantaSackBrown)
    drawRoundRect(
        color = SantaSackTie,
        topLeft = Offset(centerX - s * 0.42f, centerY - s * 0.24f),
        size = Size(s * 0.2f, s * 0.12f),
        cornerRadius = CornerRadius(s * 0.04f),
    )

    // Boots
    drawOval(color = SantaBoot, topLeft = Offset(centerX - s * 0.38f, centerY + s * 0.7f), size = Size(s * 0.3f, s * 0.18f))
    drawOval(color = SantaBoot, topLeft = Offset(centerX + s * 0.02f, centerY + s * 0.7f), size = Size(s * 0.3f, s * 0.18f))

    // Body (suit) and belt
    drawRoundRect(
        color = SantaSuitRed,
        topLeft = Offset(centerX - s * 0.35f, centerY - s * 0.1f),
        size = Size(s * 0.7f, s * 0.9f),
        cornerRadius = CornerRadius(s * 0.3f),
    )
    drawRect(
        color = SantaBelt,
        topLeft = Offset(centerX - s * 0.36f, centerY + s * 0.42f),
        size = Size(s * 0.72f, s * 0.1f),
    )
    drawRect(
        color = SantaBuckle,
        topLeft = Offset(centerX - s * 0.08f, centerY + s * 0.4f),
        size = Size(s * 0.16f, s * 0.14f),
    )

    // Beard (under the face) and face
    drawOval(color = SantaFur, topLeft = Offset(centerX - s * 0.22f, centerY - s * 0.25f), size = Size(s * 0.44f, s * 0.4f))
    drawCircle(color = SantaSkin, radius = s * 0.18f, center = Offset(centerX, centerY - s * 0.3f))

    // Hat: red cone tilted to the right, white brim and pom-pom
    val tip = Offset(centerX + s * 0.35f, centerY - s * 0.85f)
    val hat =
        Path().apply {
            moveTo(centerX - s * 0.22f, centerY - s * 0.42f)
            quadraticTo(centerX + s * 0.1f, centerY - s * 0.7f, tip.x, tip.y)
            quadraticTo(centerX + s * 0.05f, centerY - s * 0.55f, centerX + s * 0.22f, centerY - s * 0.42f)
            close()
        }
    drawPath(path = hat, color = SantaSuitRed)
    drawRoundRect(
        color = SantaFur,
        topLeft = Offset(centerX - s * 0.26f, centerY - s * 0.46f),
        size = Size(s * 0.52f, s * 0.12f),
        cornerRadius = CornerRadius(s * 0.06f),
    )
    drawCircle(color = SantaFur, radius = s * 0.09f, center = tip)
}

@Preview(showBackground = true, name = "SantaPassing - Light")
@Composable
private fun SantaPassingLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            SantaPassing(durationMillis = Long.MAX_VALUE)
        }
    }
}

@Preview(showBackground = true, name = "SantaPassing - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SantaPassingDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            SantaPassing(durationMillis = Long.MAX_VALUE)
        }
    }
}

@Preview(showBackground = true, name = "SantaPassing - 2x", fontScale = 2.0f)
@Composable
private fun SantaPassingLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 480.dp)) {
            SantaPassing(durationMillis = Long.MAX_VALUE)
        }
    }
}
