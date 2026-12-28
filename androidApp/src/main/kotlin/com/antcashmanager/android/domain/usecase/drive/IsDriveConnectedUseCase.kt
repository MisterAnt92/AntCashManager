package com.antcashmanager.android.domain.usecase.drive

import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Indica se l'utente ha già autorizzato Google Drive. */
class IsDriveConnectedUseCase(
    private val driveBackupGateway: DriveBackupGateway,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<Boolean>(dispatcher) {
    override suspend fun execute(params: Unit): Boolean = driveBackupGateway.isConnected()
}
