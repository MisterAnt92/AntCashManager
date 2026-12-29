package com.antcashmanager.android.ui.theme

import androidx.compose.ui.graphics.Color
import com.antcashmanager.compose.theme.AnnaAccentScales
import com.antcashmanager.compose.theme.DefaultAccentScales
import com.antcashmanager.domain.model.AppTheme

/** Tono M3 usato per le anteprime del selettore: chiaro 40, scuro 80. */
private const val SWATCH_TONE_LIGHT = 40
private const val SWATCH_TONE_DARK = 80

/**
 * Colori di anteprima (primario, secondario, terziario) di un tema.
 * Usati dal selettore del tema per mostrare la palette senza applicarla.
 * ANNA usa la palette verde/rossa; gli altri temi la palette arancio di default.
 * SYSTEM segue [darkTheme], cioè la modalità attiva del dispositivo.
 */
internal fun AppTheme.swatchColors(darkTheme: Boolean): List<Color> {
    val scales = if (this == AppTheme.ANNA) AnnaAccentScales else DefaultAccentScales
    val tone =
        when (this) {
            AppTheme.DARK -> SWATCH_TONE_DARK
            AppTheme.ANNA -> SWATCH_TONE_LIGHT
            AppTheme.LIGHT -> SWATCH_TONE_LIGHT
            AppTheme.SYSTEM -> if (darkTheme) SWATCH_TONE_DARK else SWATCH_TONE_LIGHT
        }
    return listOf(scales.primary[tone], scales.secondary[tone], scales.tertiary[tone])
}
