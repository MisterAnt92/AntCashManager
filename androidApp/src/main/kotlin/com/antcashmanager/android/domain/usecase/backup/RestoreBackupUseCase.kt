package com.antcashmanager.android.domain.usecase.backup

import com.antcashmanager.android.data.backup.BackupService
import com.antcashmanager.android.data.backup.RestoreResult
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Ripristina un payload JSON già decifrato; l'esito contiene i conteggi ripristinati. */
class RestoreBackupUseCase(
    private val backupService: BackupService,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<String, RestoreResult>(dispatcher) {
    override suspend fun execute(params: String): RestoreResult = backupService.restoreBackup(params).getOrThrow()
}
