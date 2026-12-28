package com.antcashmanager.android.ui.components.festive

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antcashmanager.android.ui.theme.AntCashManagerTheme
import com.antcashmanager.android.ui.theme.ExpenseRed
import com.antcashmanager.android.ui.theme.IncomeGreen
import kotlinx.coroutines.delay

/**
 * A gift box that pops in, then its lid lifts off and confetti bursts out.
 *
 * Drawn entirely with [Canvas]: no bitmaps. The lid position is driven by [Animatable], so the
 * sequence is scale-in -> lid lift -> confetti. Purely decorative.
 */
@Composable
fun GiftBox(modifier: Modifier = Modifier) {
    val scale = remember { Animatable(0.2f) }
    val lift = remember { Animatable(0f) }
    var opened by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(durationMillis = 500, easing = FastOutSlowInEasing))
        delay(400)
        lift.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
        opened = true
    }

    val bodyColor = IncomeGreen
    val ribbonColor = ExpenseRed
    val lidColor = MaterialTheme.colorScheme.primary

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(160.dp)) {
            drawGiftBox(
                scale = scale.value,
                lift = lift.value,
                bodyColor = bodyColor,
                ribbonColor = ribbonColor,
                lidColor = lidColor,
            )
        }
        if (opened) {
            SnowFall(
                particleCount = 80,
                colors = listOf(bodyColor, ribbonColor, lidColor),
                durationMillis = 2500,
            )
        }
    }
}

/** Draws the box centred in the canvas; [lift] in 0..1 raises the lid above the body. */
private fun DrawScope.drawGiftBox(
    scale: Float,
    lift: Float,
    bodyColor: Color,
    ribbonColor: Color,
    lidColor: Color,
) {
    val w = size.width * 0.7f * scale
    val h = size.height * 0.45f * scale
    val left = (size.width - w) / 2f
    val bodyTop = size.height / 2f - h / 2f + h * 0.2f
    val lidHeight = h * 0.22f
    val lidTop = bodyTop - lidHeight - lift * h * 0.9f
    val ribbonWidth = w * 0.16f
    val radius = CornerRadius(w * 0.03f)

    // Body
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(left, bodyTop),
        size = Size(w, h),
        cornerRadius = radius,
    )
    // Lid
    drawRoundRect(
        color = lidColor,
        topLeft = Offset(left - w * 0.04f, lidTop),
        size = Size(w * 1.08f, lidHeight),
        cornerRadius = radius,
    )
    // Vertical ribbon on body and lid
    drawRect(
        color = ribbonColor,
        topLeft = Offset(size.width / 2f - ribbonWidth / 2f, bodyTop),
        size = Size(ribbonWidth, h),
    )
    drawRect(
        color = ribbonColor,
        topLeft = Offset(size.width / 2f - ribbonWidth / 2f - w * 0.04f, lidTop),
        size = Size(ribbonWidth + w * 0.08f, lidHeight),
    )
    // Bow: two loops above the lid
    val bowY = lidTop - w * 0.1f
    drawCircle(color = ribbonColor, radius = w * 0.13f, center = Offset(size.width / 2f - w * 0.12f, bowY))
    drawCircle(color = ribbonColor, radius = w * 0.13f, center = Offset(size.width / 2f + w * 0.12f, bowY))
}

@Preview(showBackground = true, name = "GiftBox - Light")
@Composable
private fun GiftBoxLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 320.dp)) {
            GiftBox()
        }
    }
}

@Preview(showBackground = true, name = "GiftBox - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GiftBoxDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 320.dp)) {
            GiftBox()
        }
    }
}

@Preview(showBackground = true, name = "GiftBox - 2x", fontScale = 2.0f)
@Composable
private fun GiftBoxLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        Box(modifier = Modifier.size(320.dp, 320.dp)) {
            GiftBox()
        }
    }
}
