/**
 * Color definitions for AntCashManager Material 3 theme.
 *
 * Supports 3 themes:
 * 1. Default (Light & Dark) - System colors
 * 2. Anna Theme - Alternative palette with warmer tones
 * 3. Semantic colors - IncomeGreen, ExpenseRed for transaction states
 *
 * See: theme/README.md for usage guidelines
 */
package com.antcashmanager.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// Primary palette — Vibrant Orange/Coral tones


// Secondary palette — Vibrant Pink/Magenta


// Tertiary palette — Vibrant Teal / Cyan accent


// Error palette
val ErrorLight = Color(0xFFD32F2F)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDEDE)
val OnErrorContainerLight = Color(0xFF410E0B)

val ErrorDark = Color(0xFFFF8A80)
val OnErrorDark = Color(0xFF8B0000)
val ErrorContainerDark = Color(0xFFB71C1C)
val OnErrorContainerDark = Color(0xFFFFDEDE)

// Neutral palette - Light backgrounds
val BackgroundLight = Color(0xFFFAFAFA)
val OnBackgroundLight = Color(0xFF1C1B1F)
val SurfaceLight = Color(0xFFFFFBFE)
val OnSurfaceLight = Color(0xFF1C1B1F)
val SurfaceVariantLight = Color(0xFFE7E0EC)
val OnSurfaceVariantLight = Color(0xFF49454F)
val OutlineLight = Color(0xFF79747E)
val OutlineVariantLight = Color(0xFFCAC7D0)
val ScrimLight = Color(0xFF000000)
val InverseSurfaceLight = Color(0xFF313033)
val InverseOnSurfaceLight = Color(0xFFF5EFF7)
val SurfaceDimLight = Color(0xFFDDD7E0)
val SurfaceBrightLight = Color(0xFFFAFAFA)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF7F2FA)
val SurfaceContainerLight = Color(0xFFF3EDF7)
val SurfaceContainerHighLight = Color(0xFFEDE7F1)
val SurfaceContainerHighestLight = Color(0xFFE8E1EB)

// Neutral palette - Dark backgrounds
val BackgroundDark = Color(0xFF1C1B1F)
val OnBackgroundDark = Color(0xFFE7E1E6)
val SurfaceDark = Color(0xFF1C1B1F)
val OnSurfaceDark = Color(0xFFE7E1E6)
val SurfaceVariantDark = Color(0xFF49454F)
val OnSurfaceVariantDark = Color(0xFFCAC7D0)
val OutlineDark = Color(0xFF938F99)
val OutlineVariantDark = Color(0xFF49454F)
val ScrimDark = Color(0xFF000000)
val InverseSurfaceDark = Color(0xFFE7E1E6)
val InverseOnSurfaceDark = Color(0xFF313033)
val SurfaceDimDark = Color(0xFF1C1B1F)
val SurfaceBrightDark = Color(0xFF423E43)
val SurfaceContainerLowestDark = Color(0xFF0F0E13)
val SurfaceContainerLowDark = Color(0xFF251F26)
val SurfaceContainerDark = Color(0xFF2C272D)
val SurfaceContainerHighDark = Color(0xFF373238)
val SurfaceContainerHighestDark = Color(0xFF423E43)

// Semantic colors for income/expense - More vibrant
val IncomeGreen = Color(0xFF00B341)
val ExpenseRed = Color(0xFFFF3B30)
val IncomeGreenDark = Color(0xFF66BB6A)
val ExpenseRedDark = Color(0xFFFF8A80)

@Composable
@ReadOnlyComposable
fun incomeColor(): Color = if (isSystemInDarkTheme()) IncomeGreenDark else IncomeGreen

@Composable
@ReadOnlyComposable
fun expenseColor(): Color = if (isSystemInDarkTheme()) ExpenseRedDark else ExpenseRed

// Categorical palette for charts (pie/bar category colors) — single source, do not duplicate locally
val ChartCategoryColors: List<Color> =
    listOf(
        Color(0xFFE57373),
        Color(0xFF81C784),
        Color(0xFF64B5F6),
        Color(0xFFFFB74D),
        Color(0xFFBA68C8),
        Color(0xFF4FC3F7),
        Color(0xFFF06292),
        Color(0xFFDCE775),
        Color(0xFF4DB6AC),
        Color(0xFF7986CB),
        Color(0xFFA1887F),
        Color(0xFF90A4AE),
    )

// Anna accents are read from ColorScales.kt (AnnaPrimary, AnnaSecondary, AnnaTertiary)

// Anna Light

// Anna Dark

// ── High-contrast overrides ──

val HighContrastPrimaryLight = Color(0xFFD84315)
val HighContrastOnPrimaryLight = Color(0xFFFFFFFF)
val HighContrastPrimaryContainerLight = Color(0xFFFF7043)
val HighContrastOnPrimaryContainerLight = Color(0xFF1A0E00)
val HighContrastBackgroundLight = Color(0xFFFFFFFF)
val HighContrastOnBackgroundLight = Color(0xFF000000)
val HighContrastSurfaceLight = Color(0xFFFFFFFF)
val HighContrastOnSurfaceLight = Color(0xFF000000)
val HighContrastOutlineLight = Color(0xFF000000)

val HighContrastPrimaryDark = Color(0xFFFFD54F)
val HighContrastOnPrimaryDark = Color(0xFF000000)
val HighContrastPrimaryContainerDark = Color(0xFFFFBF45)
val HighContrastOnPrimaryContainerDark = Color(0xFF000000)
val HighContrastBackgroundDark = Color(0xFF000000)
val HighContrastOnBackgroundDark = Color(0xFFFFFFFF)
val HighContrastSurfaceDark = Color(0xFF000000)
val HighContrastOnSurfaceDark = Color(0xFFFFFFFF)
val HighContrastOutlineDark = Color(0xFFFFFFFF)
