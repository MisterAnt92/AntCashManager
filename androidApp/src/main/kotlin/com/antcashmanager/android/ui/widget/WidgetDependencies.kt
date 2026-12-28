package com.antcashmanager.android.ui.widget

import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider
import com.antcashmanager.android.domain.usecase.widget.LoadWidgetSettingsUseCase
import com.antcashmanager.android.domain.usecase.widget.TrackWidgetTapUseCase
import com.antcashmanager.android.domain.usecase.widget.WidgetSettings
import com.antcashmanager.domain.usecase.transaction.GetTransactionsByDateRangeUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import org.koin.core.context.GlobalContext

/**
 * I widget Glance sono istanziati dal sistema, non da Koin: recuperano le dipendenze dal
 * container globale già avviato in `AntCashManagerApp`.
 */
internal object WidgetDependencies {
    val getTransactionsUseCase: GetTransactionsUseCase
        get() = safeGet()

    val getTransactionsByDateRangeUseCase: GetTransactionsByDateRangeUseCase
        get() = safeGet()

    val loadWidgetSettingsUseCase: LoadWidgetSettingsUseCase
        get() = safeGet()

    val trackWidgetTapUseCase: TrackWidgetTapUseCase
        get() = safeGet()

    private inline fun <reified T : Any> safeGet(): T =
        try {
            GlobalContext.get().get()
        } catch (e: Exception) {
            // Se Koin non è inizializzato (raro in questo processo ma possibile in race conditions)
            // rilanciamo un'eccezione specifica che cattureremo nel widget per mostrare uno stato di errore
            // invece di far crashare l'intero provider del launcher.
            throw IllegalStateException("Koin not initialized or dependency not found: ${T::class.simpleName}", e)
        }
}

/**
 * Palette risolta per il rendering dei widget, calcolata dallo sfondo/opacità scelti
 * dall'utente. Il testo si adatta alla luminanza dello sfondo per restare leggibile.
 */
internal data class WidgetPalette(
    val background: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val trackBackground: Color,
)

internal fun WidgetSettings.toWidgetPalette(): WidgetPalette {
    val background = Color(backgroundColor).copy(alpha = opacity / 100f)

    val luminance = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
    val isDark = luminance < 0.5f

    return WidgetPalette(
        background = background,
        primaryText = if (isDark) Color(0xFFFFFFFF) else Color(0xFF212121),
        secondaryText = if (isDark) Color(0xFFE0E0E0) else Color(0xFF757575),
        trackBackground = if (isDark) Color(0xFF4A4A4A) else Color(0xFFE0E0E0),
    )
}

internal fun Color.toColorProvider(): ColorProvider = ColorProvider(color = this)
