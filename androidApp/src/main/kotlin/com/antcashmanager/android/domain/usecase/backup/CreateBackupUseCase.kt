package com.antcashmanager.android.domain.usecase.backup

import com.antcashmanager.android.data.backup.BackupService
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Crea il payload JSON del backup locale.
 * Restituisce il JSON come valore di successo; l'errore del servizio viene propagato come eccezione.
 */
class CreateBackupUseCase(
    private val backupService: BackupService,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<String>(dispatcher) {
    override suspend fun execute(params: Unit): String = backupService.createBackup().getOrThrow()
}
