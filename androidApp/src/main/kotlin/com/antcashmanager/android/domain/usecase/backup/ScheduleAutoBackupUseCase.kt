package com.antcashmanager.android.domain.usecase.backup

import com.antcashmanager.android.work.AutoBackupScheduler
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Pianifica il backup automatico periodico con la frequenza indicata in giorni.
 */
class ScheduleAutoBackupUseCase(
    private val autoBackupScheduler: AutoBackupScheduler,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<Long, Unit>(dispatcher) {
    override suspend fun execute(params: Long) {
        autoBackupScheduler.schedule(params)
    }
}
