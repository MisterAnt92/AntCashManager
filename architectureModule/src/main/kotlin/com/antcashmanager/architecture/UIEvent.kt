package com.antcashmanager.architecture

import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi

/**
 * Classe base per tutti gli eventi UI dell'applicazione.
 *
 * Ogni istanza porta un [id] univoco generato alla costruzione, usato per
 * logging e tracing per-evento nel consumer del Channel (base Android).
 * Usa `kotlin.concurrent.atomics` anziché `java.util.concurrent`, così il modulo
 * resta platform-free in `commonMain` di :shared.
 */
@OptIn(ExperimentalAtomicApi::class)
public abstract class UIEvent {
    public val id: String = "evt-${sequence.incrementAndGet()}"

    private companion object {
        private val sequence = AtomicLong(0)
    }
}
