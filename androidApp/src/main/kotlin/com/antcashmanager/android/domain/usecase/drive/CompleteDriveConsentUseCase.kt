package com.antcashmanager.android.domain.usecase.drive

import android.content.Intent
import com.antcashmanager.android.drive.DriveAuthOutcome
import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Completa il consenso Drive con il risultato dell'Activity di consenso. */
class CompleteDriveConsentUseCase(
    private val driveBackupGateway: DriveBackupGateway,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<Intent?, DriveAuthOutcome>(dispatcher) {
    override suspend fun execute(params: Intent?): DriveAuthOutcome = driveBackupGateway.completeConsent(params)
}
