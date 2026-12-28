package com.antcashmanager.android.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Scale tonali HCT generate offline dai colori seed già presenti in [Color.kt].
 * NON modificare a mano: rigenerare con lo script di calcolo (materialyoucolor, HCT).
 * Ogni scala mantiene tinta e croma del seed e varia solo il tono (0–100).
 */
internal class TonalScale(private val colors: Map<Int, Color>) {
    /** Colore al tono richiesto; il tono deve essere uno di [TONES]. */
    operator fun get(tone: Int): Color = colors.getValue(tone)
}

internal val TONES: List<Int> = listOf(0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 95, 99, 100)

internal object ColorScales {
    val DefaultPrimary = TonalScale(
        mapOf(
            0 to Color(0xFF000000),
            10 to Color(0xFF380D00),
            20 to Color(0xFF5B1B00),
            30 to Color(0xFF802A00),
            40 to Color(0xFFA83900),
            50 to Color(0xFFD24900),
            60 to Color(0xFFF95E14),
            70 to Color(0xFFFF8C5F),
            80 to Color(0xFFFFB59A),
            90 to Color(0xFFFFDBCF),
            95 to Color(0xFFFFEDE7),
            99 to Color(0xFFFFFBFF),
            100 to Color(0xFFFFFFFF),
        ),
    )

    val DefaultSecondary = TonalScale(
        mapOf(
            0 to Color(0xFF000000),
            10 to Color(0xFF3E0020),
            20 to Color(0xFF640036),
            30 to Color(0xFF8D004F),
            40 to Color(0xFFB80069),
            50 to Color(0xFFDD2883),
            60 to Color(0xFFFF469D),
            70 to Color(0xFFFF83B3),
            80 to Color(0xFFFFB0CB),
            90 to Color(0xFFFFD9E3),
            95 to Color(0xFFFFECF0),
            99 to Color(0xFFFFFBFF),
            100 to Color(0xFFFFFFFF),
        ),
    )

    val DefaultTertiary = TonalScale(
        mapOf(
            0 to Color(0xFF000000),
            10 to Color(0xFF001E2E),
            20 to Color(0xFF00344C),
            30 to Color(0xFF004C6C),
            40 to Color(0xFF00658E),
            50 to Color(0xFF1F7FAD),
            60 to Color(0xFF4499C9),
            70 to Color(0xFF62B4E5),
            80 to Color(0xFF84CFFF),
            90 to Color(0xFFC7E7FF),
            95 to Color(0xFFE4F3FF),
            99 to Color(0xFFFBFCFF),
            100 to Color(0xFFFFFFFF),
        ),
    )

    val AnnaPrimary = TonalScale(
        mapOf(
            0 to Color(0xFF000000),
            10 to Color(0xFF002108),
            20 to Color(0xFF003912),
            30 to Color(0xFF00531E),
            40 to Color(0xFF006E2A),
            50 to Color(0xFF19893B),
            60 to Color(0xFF3CA452),
            70 to Color(0xFF59C06A),
            80 to Color(0xFF75DC83),
            90 to Color(0xFF91F99D),
            95 to Color(0xFFC6FFC6),
            99 to Color(0xFFF6FFF1),
            100 to Color(0xFFFFFFFF),
        ),
    )

    val AnnaSecondary = TonalScale(
        mapOf(
            0 to Color(0xFF000000),
            10 to Color(0xFF410003),
            20 to Color(0xFF690007),
            30 to Color(0xFF93000E),
            40 to Color(0xFFB91D20),
            50 to Color(0xFFDC3935),
            60 to Color(0xFFFF544D),
            70 to Color(0xFFFF897F),
            80 to Color(0xFFFFB4AC),
            90 to Color(0xFFFFDAD6),
            95 to Color(0xFFFFEDEA),
            99 to Color(0xFFFFFBFF),
            100 to Color(0xFFFFFFFF),
        ),
    )

    val AnnaTertiary = TonalScale(
        mapOf(
            0 to Color(0xFF000000),
            10 to Color(0xFF2D1600),
            20 to Color(0xFF4A2800),
            30 to Color(0xFF6A3B00),
            40 to Color(0xFF8C5000),
            50 to Color(0xFFAD660F),
            60 to Color(0xFFCB7F2A),
            70 to Color(0xFFEB9942),
            80 to Color(0xFFFFB873),
            90 to Color(0xFFFFDCBF),
            95 to Color(0xFFFFEEE1),
            99 to Color(0xFFFFFBFF),
            100 to Color(0xFFFFFFFF),
        ),
    )
}
