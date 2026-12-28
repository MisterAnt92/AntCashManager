package com.antcashmanager.android.ui.theme

import com.antcashmanager.architecture.UIState
import com.antcashmanager.domain.model.AppTheme

/** Stato del tema e delle preferenze di accessibilità, letto dalla [AppThemeProvider]. */
data class ThemeState(
    val appTheme: AppTheme = ThemeConstants.DEFAULT_THEME,
    val highContrast: Boolean = ThemeConstants.DEFAULT_HIGH_CONTRAST,
    val largeText: Boolean = ThemeConstants.DEFAULT_LARGE_TEXT,
    val reduceMotion: Boolean = ThemeConstants.DEFAULT_REDUCE_MOTION,
) : UIState()
