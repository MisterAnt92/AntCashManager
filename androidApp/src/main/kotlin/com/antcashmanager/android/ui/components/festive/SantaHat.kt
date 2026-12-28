package com.antcashmanager.android.ui.components.festive

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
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

private val SantaRed = Color(0xFFD32F2F)
private val SantaWhite = Color(0xFFFFFFFF)

/**
 * Draws a small Santa hat sitting on a letter.
 *
 * [letterTopLeft] is the top-left of the letter's bounding box and [letterWidth] its width.
 * The hat is sized from the letter width, so it scales with the text (including font scale).
 * Drawing only: it never changes layout.
 */
fun DrawScope.drawSantaHat(letterTopLeft: Offset, letterWidth: Float) {
    val hatWidth = letterWidth * 1.3f
    val hatHeight = hatWidth * 0.95f
    // Brim overlaps the top of the letter slightly so the hat looks worn, not floating.
    val baseY = letterTopLeft.y + hatHeight * 0.25f
    val centerX = letterTopLeft.x + letterWidth / 2f
    val left = centerX - hatWidth / 2f
    val right = centerX + hatWidth / 2f
    val tip = Offset(centerX + hatWidth * 0.35f, baseY - hatHeight)

    // Cone: from left base, curved up to the tip, back down to the right base.
    val cone =
        Path().apply {
            moveTo(left + hatWidth * 0.1f, baseY)
            lineTo(right - hatWidth * 0.1f, baseY)
            quadraticTo(right, baseY - hatHeight * 0.4f, tip.x, tip.y)
            quadraticTo(left + hatWidth * 0.3f, baseY - hatHeight * 0.6f, left + hatWidth * 0.1f, baseY)
            close()
        }
    drawPath(path = cone, color = SantaRed)

    // White brim
    drawRoundRect(
        color = SantaWhite,
        topLeft = Offset(left, baseY - hatHeight * 0.12f),
        size = Size(hatWidth, hatHeight * 0.22f),
        cornerRadius = CornerRadius(hatHeight * 0.11f),
    )

    // Pom-pom at the tip
    drawCircle(color = SantaWhite, radius = hatWidth * 0.12f, center = tip)
}

@Composable
private fun SantaHatSample() {
    Box(modifier = Modifier.size(120.dp, 120.dp)) {
        Canvas(modifier = Modifier.size(120.dp, 120.dp)) {
            drawSantaHat(letterTopLeft = Offset(size.width * 0.35f, size.height * 0.45f), letterWidth = size.width * 0.3f)
        }
    }
}

@Preview(showBackground = true, name = "SantaHat - Light")
@Composable
private fun SantaHatLightPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SantaHatSample()
    }
}

@Preview(showBackground = true, name = "SantaHat - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SantaHatDarkPreview() {
    AntCashManagerTheme(darkTheme = true, dynamicColor = false) {
        SantaHatSample()
    }
}

@Preview(showBackground = true, name = "SantaHat - 2x", fontScale = 2.0f)
@Composable
private fun SantaHatLargeTextPreview() {
    AntCashManagerTheme(dynamicColor = false) {
        SantaHatSample()
    }
}
