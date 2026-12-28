package com.antcashmanager.android.domain.usecase.widget

import com.antcashmanager.domain.model.AppLanguage
import com.antcashmanager.domain.model.CurrencyFormat
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first

/** Preferenze necessarie al rendering dei widget, lette in un'unica chiamata. */
data class WidgetSettings(
    val language: AppLanguage,
    val currencyFormat: CurrencyFormat,
    val backgroundColor: Long,
    val opacity: Int,
)

/**
 * Legge lingua, formato valuta e colore/opacità dello sfondo per i widget.
 * La risoluzione dei colori resta nel livello UI (`WidgetPalette`).
 */
class LoadWidgetSettingsUseCase(
    private val settingsRepository: SettingsRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<WidgetSettings>(dispatcher) {
    override suspend fun execute(params: Unit): WidgetSettings =
        WidgetSettings(
            language = settingsRepository.getLanguage().first(),
            currencyFormat =
                CurrencyFormat(
                    currencySymbol = settingsRepository.getCurrencySymbol().first(),
                    decimalDigits = settingsRepository.getDecimalDigits().first(),
                    decimalSeparator = settingsRepository.getDecimalSeparator().first(),
                    thousandsSeparator = settingsRepository.getThousandsSeparator().first(),
                ),
            backgroundColor = settingsRepository.getWidgetBackgroundColor().first(),
            opacity = settingsRepository.getWidgetOpacity().first(),
        )
}
