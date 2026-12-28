package com.antcashmanager.android.domain.usecase.drive

import com.antcashmanager.android.drive.DriveAuthOutcome
import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Avvia l'autorizzazione a Google Drive (scope `drive.file`). */
class AuthorizeDriveUseCase(
    private val driveBackupGateway: DriveBackupGateway,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<DriveAuthOutcome>(dispatcher) {
    override suspend fun execute(params: Unit): DriveAuthOutcome = driveBackupGateway.authorize()
}
