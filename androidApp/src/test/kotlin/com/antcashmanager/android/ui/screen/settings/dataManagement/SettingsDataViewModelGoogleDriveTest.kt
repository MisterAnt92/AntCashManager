package com.antcashmanager.android.ui.screen.settings.dataManagement

import com.antcashmanager.android.domain.usecase.backup.CreateBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.RestoreBackupUseCase
import com.antcashmanager.android.domain.usecase.drive.AuthorizeDriveUseCase
import com.antcashmanager.android.domain.usecase.drive.CompleteDriveConsentUseCase
import com.antcashmanager.android.domain.usecase.drive.DisconnectDriveUseCase
import com.antcashmanager.android.domain.usecase.drive.IsDriveAvailableUseCase
import com.antcashmanager.android.domain.usecase.drive.IsDriveConnectedUseCase
import com.antcashmanager.domain.usecase.category.DeleteAllCategoriesUseCase
import com.antcashmanager.domain.usecase.realBalance.DeleteAllRealBalanceEntriesUseCase
import com.antcashmanager.domain.usecase.transaction.GetTransactionsUseCase
import com.antcashmanager.domain.usecase.transaction.UpdateTransactionUseCase
import android.app.PendingIntent
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.data.backup.BackupService
import com.antcashmanager.android.drive.DriveAuthOutcome
import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.android.work.AutoBackupScheduler
import com.antcashmanager.android.domain.usecase.backup.CancelAutoBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.ScheduleAutoBackupUseCase
import com.antcashmanager.domain.model.BackupDestination
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.transaction.DeleteAllTransactionsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Test

/**
 * Test unitari del flusso Google Drive nel SettingsDataViewModel.
 *
 * **Coverage**:
 * - Cambio destinazione (LOCAL ↔ GOOGLE_DRIVE) con e senza autorizzazione
 * - Esito dell'autorizzazione: successo, consenso richiesto, errore (rollback a LOCAL)
 * - Disconnessione (cancella token, ripristina LOCAL)
 */
class SettingsDataViewModelGoogleDriveTest : BaseUnitTest() {
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)
    private val categoryRepository: CategoryRepository = mockk(relaxed = true)
    private val deleteAllTransactionsUseCase: DeleteAllTransactionsUseCase = mockk(relaxed = true)
    private val deleteAllRealBalanceEntriesUseCase: DeleteAllRealBalanceEntriesUseCase = mockk(relaxed = true)
    private val backupService: BackupService = mockk(relaxed = true)
    private val autoBackupScheduler: AutoBackupScheduler = mockk(relaxed = true)
    private val driveBackupGateway: DriveBackupGateway = mockk(relaxed = true)
    private val performanceTracker: PerformanceTracker = mockk(relaxed = true)
    private val errorTracker: ErrorTracker = mockk(relaxed = true)

    private val viewModel: SettingsDataViewModel by lazy {
        coEvery { settingsRepository.getAutoBackupEnabled() } returns flowOf(true)
        coEvery { settingsRepository.getAutoBackupDestination() } returns flowOf(BackupDestination.LOCAL)
        coEvery { settingsRepository.getDataEncryptionEnabled() } returns flowOf(false)
        coEvery { settingsRepository.getLastBackupTimestamp() } returns flowOf(null)
        coEvery { settingsRepository.getLastRestoreTimestamp() } returns flowOf(null)
        coEvery { settingsRepository.getSuggestionsEnabled() } returns flowOf(true)
        every { driveBackupGateway.isAvailable } returns true

        SettingsDataViewModel(
            settingsRepository = settingsRepository,
            deleteAllCategoriesUseCase = DeleteAllCategoriesUseCase(categoryRepository, testDispatcher),
            deleteAllRealBalanceEntriesUseCase = deleteAllRealBalanceEntriesUseCase,
            getTransactionsUseCase = GetTransactionsUseCase(mockk(relaxed = true), testDispatcher),
            updateTransactionUseCase = UpdateTransactionUseCase(mockk(relaxed = true), testDispatcher),
            deleteAllTransactionsUseCase = deleteAllTransactionsUseCase,
            createBackupUseCase = CreateBackupUseCase(backupService, testDispatcher),
            restoreBackupUseCase = RestoreBackupUseCase(backupService, testDispatcher),
            scheduleAutoBackupUseCase = ScheduleAutoBackupUseCase(autoBackupScheduler, testDispatcher),
            cancelAutoBackupUseCase = CancelAutoBackupUseCase(autoBackupScheduler, testDispatcher),
            isDriveAvailableUseCase = IsDriveAvailableUseCase(driveBackupGateway, testDispatcher),
            isDriveConnectedUseCase = IsDriveConnectedUseCase(driveBackupGateway, testDispatcher),
            authorizeDriveUseCase = AuthorizeDriveUseCase(driveBackupGateway, testDispatcher),
            completeDriveConsentUseCase = CompleteDriveConsentUseCase(driveBackupGateway, testDispatcher),
            disconnectDriveUseCase = DisconnectDriveUseCase(driveBackupGateway, testDispatcher),
            performanceTracker = performanceTracker,
            errorTracker = errorTracker,
            analyticsManager = mockk(relaxed = true),
        )
    }

    // ── Cambio destinazione ──

    @Test
    fun setAutoBackupDestination_shouldShowDialog_whenGoogleDriveNotConnected() =
        runUnitTest {
            coEvery { driveBackupGateway.isConnected() } returns false

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupDestinationEvent(BackupDestination.GOOGLE_DRIVE))
            advanceUntilIdle()

            assert(viewModel.state.value.showGoogleSignInDialog) {
                "Dialog di autorizzazione atteso quando Drive non è collegato"
            }
        }

    @Test
    fun setAutoBackupDestination_shouldPersistWithoutDialog_whenGoogleDriveConnected() =
        runUnitTest {
            coEvery { driveBackupGateway.isConnected() } returns true

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupDestinationEvent(BackupDestination.GOOGLE_DRIVE))
            advanceUntilIdle()

            assert(!viewModel.state.value.showGoogleSignInDialog) {
                "Nessun dialog atteso quando Drive è già collegato"
            }
            coVerify { settingsRepository.setAutoBackupDestination(BackupDestination.GOOGLE_DRIVE) }
        }

    @Test
    fun setAutoBackupDestination_shouldKeepLocal_whenGoogleDriveUnavailable() =
        runUnitTest {
            // Inizializza il ViewModel prima: il lazy imposta isAvailable = true e va sovrascritto dopo
            val vm = viewModel
            every { driveBackupGateway.isAvailable } returns false

            vm.emitEvent(SettingsDataEvent.SetAutoBackupDestinationEvent(BackupDestination.GOOGLE_DRIVE))
            advanceUntilIdle()

            assert(!viewModel.state.value.showGoogleSignInDialog) { "Nessun dialog nel flavor senza Drive" }
            coVerify(exactly = 0) { settingsRepository.setAutoBackupDestination(BackupDestination.GOOGLE_DRIVE) }
        }

    // ── Esito autorizzazione ──

    @Test
    fun initiateGoogleSignIn_shouldSetDriveConnectedAndDestination_whenAuthorized() =
        runUnitTest {
            coEvery { driveBackupGateway.authorize() } returns DriveAuthOutcome.Authorized

            viewModel.emitEvent(SettingsDataEvent.InitiateGoogleSignInEvent)
            advanceUntilIdle()

            assert(viewModel.state.value.isGoogleDriveSignedIn) { "Drive deve risultare collegato" }
            assert(viewModel.state.value.autoBackupDestination == BackupDestination.GOOGLE_DRIVE)
            assert(!viewModel.state.value.googleDriveSignInLoading)
        }

    @Test
    fun initiateGoogleSignIn_shouldStorePendingIntent_whenConsentRequired() =
        runUnitTest {
            val pendingIntent = mockk<PendingIntent>()
            coEvery { driveBackupGateway.authorize() } returns DriveAuthOutcome.ConsentRequired(pendingIntent)

            viewModel.emitEvent(SettingsDataEvent.InitiateGoogleSignInEvent)
            advanceUntilIdle()

            assert(viewModel.state.value.pendingDriveConsent === pendingIntent) {
                "Il PendingIntent di consenso deve essere in stato per essere lanciato dalla UI"
            }
            assert(!viewModel.state.value.googleDriveSignInLoading)
        }

    @Test
    fun initiateGoogleSignIn_shouldRollBackToLocal_whenFailed() =
        runUnitTest {
            coEvery { driveBackupGateway.authorize() } returns DriveAuthOutcome.Failed("errore")

            viewModel.emitEvent(SettingsDataEvent.InitiateGoogleSignInEvent)
            advanceUntilIdle()

            assert(viewModel.state.value.autoBackupDestination == BackupDestination.LOCAL)
            assert(!viewModel.state.value.isGoogleDriveSignedIn)
            assert(!viewModel.state.value.googleDriveSignInLoading)
        }

    @Test
    fun driveConsentResultEvent_shouldSetDriveConnected_whenAuthorized() =
        runUnitTest {
            coEvery { driveBackupGateway.completeConsent(null) } returns DriveAuthOutcome.Authorized

            viewModel.emitEvent(SettingsDataEvent.DriveConsentResultEvent(null))
            advanceUntilIdle()

            assert(viewModel.state.value.isGoogleDriveSignedIn)
            assert(viewModel.state.value.pendingDriveConsent == null)
        }

    // ── Disconnessione ──

    @Test
    fun signOutFromGoogle_shouldDisconnectAndResetToLocal() =
        runUnitTest {
            coEvery { driveBackupGateway.isConnected() } returns true

            viewModel.emitEvent(SettingsDataEvent.SignOutFromGoogleEvent)
            advanceUntilIdle()

            coVerify { driveBackupGateway.disconnect() }
            coVerify { settingsRepository.setAutoBackupDestination(BackupDestination.LOCAL) }
            assert(!viewModel.state.value.isGoogleDriveSignedIn)
            assert(viewModel.state.value.autoBackupDestination == BackupDestination.LOCAL)
        }
}
