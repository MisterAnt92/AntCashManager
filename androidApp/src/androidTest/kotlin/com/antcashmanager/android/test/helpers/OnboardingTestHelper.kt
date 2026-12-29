package com.antcashmanager.android.test.helpers

import com.antcashmanager.domain.repository.SettingsRepository
import kotlinx.coroutines.runBlocking
import org.koin.core.context.GlobalContext

/**
 * Porta lo stato di onboarding del device a "completato", così né il prompt funzionalità né il
 * dialog di consenso GDPR (modale, copre la barra di navigazione) bloccano i test di navigazione.
 *
 * ⚠️ Scrive nelle preferenze REALI dell'app installata sul device. Il consenso analytics
 * viene impostato a `false` (scelta conservativa: non si concede consenso a nome dell'utente).
 */
fun completeOnboardingPreferences() {
    val settingsRepository = GlobalContext.get().get<SettingsRepository>()
    runBlocking {
        settingsRepository.setHasSeenFunctionalityPrompt(true)
        settingsRepository.setAnalyticsConsent(false)
    }
}
