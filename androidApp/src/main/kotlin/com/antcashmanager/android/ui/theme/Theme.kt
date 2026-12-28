/**
 * Material 3 theme implementation for AntCashManager.
 *
 * Features:
 * - Dynamic color support (Material You on Android 12+)
 * - Dark mode and high contrast modes
 * - Accessibility support (large text, reduced motion)
 * - Runtime theme switching via Composition Locals
 * - 3 theme variants: Default (Light/Dark), Anna theme
 *
 * Usage:
 *   AntCashManagerTheme(darkTheme = isSystemDarkMode) {
 *       MyScreen()
 *   }
 *
 * See: theme/README.md for full documentation
 */
package com.antcashmanager.android.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** Palette d'accento di un tema: tre scale tonali (primario, secondario, terziario). */
internal class AccentScales(
    val primary: TonalScale,
    val secondary: TonalScale,
    val tertiary: TonalScale,
)

/** Toni M3 dei ruoli d'accento per light e dark, letti dalle scale. */
private class AccentTones(
    val main: Int,
    val on: Int,
    val container: Int,
    val onContainer: Int,
    val inversePrimary: Int,
)

private val LightAccentTones = AccentTones(main = 40, on = 100, container = 90, onContainer = 10, inversePrimary = 80)
private val DarkAccentTones = AccentTones(main = 80, on = 20, container = 30, onContainer = 90, inversePrimary = 40)

internal val DefaultAccentScales =
    AccentScales(
        primary = ColorScales.DefaultPrimary,
        secondary = ColorScales.DefaultSecondary,
        tertiary = ColorScales.DefaultTertiary,
    )

internal val AnnaAccentScales =
    AccentScales(
        primary = ColorScales.AnnaPrimary,
        secondary = ColorScales.AnnaSecondary,
        tertiary = ColorScales.AnnaTertiary,
    )

/** Costruisce lo schema di un tema: accenti dalle scale, neutri ed errori invariati. */
private fun buildColorScheme(
    dark: Boolean,
    scales: AccentScales,
): ColorScheme {
    val t = if (dark) DarkAccentTones else LightAccentTones
    val primary = scales.primary[t.main]
    val onPrimary = scales.primary[t.on]
    val primaryContainer = scales.primary[t.container]
    val onPrimaryContainer = scales.primary[t.onContainer]
    val secondary = scales.secondary[t.main]
    val onSecondary = scales.secondary[t.on]
    val secondaryContainer = scales.secondary[t.container]
    val onSecondaryContainer = scales.secondary[t.onContainer]
    val tertiary = scales.tertiary[t.main]
    val onTertiary = scales.tertiary[t.on]
    val tertiaryContainer = scales.tertiary[t.container]
    val onTertiaryContainer = scales.tertiary[t.onContainer]
    val inversePrimary = scales.primary[t.inversePrimary]
    return if (dark) {
        darkColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
            secondary = secondary, onSecondary = onSecondary,
            secondaryContainer = secondaryContainer, onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary, onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer, onTertiaryContainer = onTertiaryContainer,
            inversePrimary = inversePrimary,
            error = ErrorDark, onError = OnErrorDark,
            errorContainer = ErrorContainerDark, onErrorContainer = OnErrorContainerDark,
            background = BackgroundDark, onBackground = OnBackgroundDark,
            surface = SurfaceDark, onSurface = OnSurfaceDark,
            surfaceVariant = SurfaceVariantDark, onSurfaceVariant = OnSurfaceVariantDark,
            outline = OutlineDark, outlineVariant = OutlineVariantDark,
            scrim = ScrimDark,
            inverseSurface = InverseSurfaceDark, inverseOnSurface = InverseOnSurfaceDark,
            surfaceDim = SurfaceDimDark, surfaceBright = SurfaceBrightDark,
            surfaceContainerLowest = SurfaceContainerLowestDark, surfaceContainerLow = SurfaceContainerLowDark,
            surfaceContainer = SurfaceContainerDark, surfaceContainerHigh = SurfaceContainerHighDark,
            surfaceContainerHighest = SurfaceContainerHighestDark,
        )
    } else {
        lightColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
            secondary = secondary, onSecondary = onSecondary,
            secondaryContainer = secondaryContainer, onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary, onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer, onTertiaryContainer = onTertiaryContainer,
            inversePrimary = inversePrimary,
            error = ErrorLight, onError = OnErrorLight,
            errorContainer = ErrorContainerLight, onErrorContainer = OnErrorContainerLight,
            background = BackgroundLight, onBackground = OnBackgroundLight,
            surface = SurfaceLight, onSurface = OnSurfaceLight,
            surfaceVariant = SurfaceVariantLight, onSurfaceVariant = OnSurfaceVariantLight,
            outline = OutlineLight, outlineVariant = OutlineVariantLight,
            scrim = ScrimLight,
            inverseSurface = InverseSurfaceLight, inverseOnSurface = InverseOnSurfaceLight,
            surfaceDim = SurfaceDimLight, surfaceBright = SurfaceBrightLight,
            surfaceContainerLowest = SurfaceContainerLowestLight, surfaceContainerLow = SurfaceContainerLowLight,
            surfaceContainer = SurfaceContainerLight, surfaceContainerHigh = SurfaceContainerHighLight,
            surfaceContainerHighest = SurfaceContainerHighestLight,
        )
    }
}

private val LightColorScheme = buildColorScheme(dark = false, scales = DefaultAccentScales)
private val DarkColorScheme = buildColorScheme(dark = true, scales = DefaultAccentScales)
private val AnnaLightColorScheme = buildColorScheme(dark = false, scales = AnnaAccentScales)
private val AnnaDarkColorScheme = buildColorScheme(dark = true, scales = AnnaAccentScales)

private val AppShapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

/** True when the Anna theme is active — read by transaction card composables to apply green/red backgrounds. */
val LocalAnnaTheme = compositionLocalOf { false }

@Composable
fun AntCashManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    highContrast: Boolean = false,
    largeText: Boolean = false,
    reduceMotion: Boolean = false,
    useAnnaTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val baseColorScheme =
        when {
            useAnnaTheme -> if (darkTheme) AnnaDarkColorScheme else AnnaLightColorScheme

            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    // Apply high-contrast overrides when enabled
    val colorScheme =
        if (highContrast) {
            if (darkTheme) {
                baseColorScheme.copy(
                    primary = HighContrastPrimaryDark,
                    onPrimary = HighContrastOnPrimaryDark,
                    primaryContainer = HighContrastPrimaryContainerDark,
                    onPrimaryContainer = HighContrastOnPrimaryContainerDark,
                    background = HighContrastBackgroundDark,
                    onBackground = HighContrastOnBackgroundDark,
                    surface = HighContrastSurfaceDark,
                    onSurface = HighContrastOnSurfaceDark,
                    outline = HighContrastOutlineDark,
                )
            } else {
                baseColorScheme.copy(
                    primary = HighContrastPrimaryLight,
                    onPrimary = HighContrastOnPrimaryLight,
                    primaryContainer = HighContrastPrimaryContainerLight,
                    onPrimaryContainer = HighContrastOnPrimaryContainerLight,
                    background = HighContrastBackgroundLight,
                    onBackground = HighContrastOnBackgroundLight,
                    surface = HighContrastSurfaceLight,
                    onSurface = HighContrastOnSurfaceLight,
                    outline = HighContrastOutlineLight,
                )
            }
        } else {
            baseColorScheme
        }

    val typography = if (largeText) scaledTypography() else AppTypography
    val responsiveTypography = rememberResponsiveTypography()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = AppShapes,
    ) {
        CompositionLocalProvider(
            LocalReduceMotion provides reduceMotion,
            LocalResponsiveTypography provides responsiveTypography,
            LocalAnnaTheme provides useAnnaTheme,
        ) {
            content()
        }
    }
}
