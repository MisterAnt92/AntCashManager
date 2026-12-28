package com.antcashmanager.android.domain.usecase.backup

import com.antcashmanager.android.work.AutoBackupScheduler
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Annulla il backup automatico periodico pianificato.
 */
class CancelAutoBackupUseCase(
    private val autoBackupScheduler: AutoBackupScheduler,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Unit>(dispatcher) {
    override suspend fun execute(params: Unit) {
        autoBackupScheduler.cancel()
    }
}
