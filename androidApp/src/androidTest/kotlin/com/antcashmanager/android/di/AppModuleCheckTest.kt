package com.antcashmanager.android.di

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.antcashmanager.android.ui.screen.transactions.addImport.AddTransactionViewModel
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.check.checkModules

/**
 * Verifica che il grafo Koin dell'app (`appModules`) sia risolvibile: ogni definizione
 * ha tutte le dipendenze registrate.
 *
 * Richiede un `Application` reale (Room, DataStore, WorkManager), quindi vive in `androidTest`
 * e non in `src/test` (vedi AGENTS §12). Usa un'istanza Koin locale, non quella globale.
 */
/**
 * Stub di test: in produzione `SavedStateHandle` è fornito dal CreationExtras del ViewModel,
 * non da una definizione Koin. Qui serve solo perché `checkModules` lo risolve fuori dalla creazione.
 */
private val testStubsModule =
    module {
        factory { SavedStateHandle() }
    }

@RunWith(AndroidJUnit4::class)
class AppModuleCheckTest {

    @Test
    fun appModules_shouldResolveAllDefinitions_whenChecked() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application

        koinApplication {
            androidContext(app)
            modules(appModules + testStubsModule)
        }.checkModules {
            // AddTransactionViewModel riceve transactionId: Long? via parametersOf (null = nuova transazione)
            create(AddTransactionViewModel::class) { parametersOf(null) }
        }
    }
}
