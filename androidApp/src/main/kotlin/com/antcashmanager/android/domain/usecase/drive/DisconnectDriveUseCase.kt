package com.antcashmanager.android.domain.usecase.drive

import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Disconnette Google Drive cancellando i token locali. */
class DisconnectDriveUseCase(
    private val driveBackupGateway: DriveBackupGateway,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Unit>(dispatcher) {
    override suspend fun execute(params: Unit): Unit = driveBackupGateway.disconnect()
}
