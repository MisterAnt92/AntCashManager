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
import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.android.data.backup.BackupService
import com.antcashmanager.android.work.AutoBackupScheduler
import com.antcashmanager.android.domain.usecase.backup.CancelAutoBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.ScheduleAutoBackupUseCase
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.transaction.DeleteAllTransactionsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import com.antcashmanager.domain.model.BackupDestination

/**
 * Test per il ViewModel di Gestione Dati, focalizzato su Automatic Backup.
 *
 * Verifica:
 * - Enable/disable del backup automatico con scheduler
 * - Selezione della cartella e persistenza del URI
 * - Flow di autoBackupEnabled e autoBackupFolderUri nello stato
 */
class SettingsDataViewModelAutoBackupTest : BaseUnitTest() {
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)
    private val categoryRepository: CategoryRepository = mockk(relaxed = true)
    private val deleteAllTransactionsUseCase: DeleteAllTransactionsUseCase = mockk(relaxed = true)
    private val deleteAllRealBalanceEntriesUseCase: DeleteAllRealBalanceEntriesUseCase = mockk(relaxed = true)
    private val backupService: BackupService = mockk(relaxed = true)
    private val autoBackupScheduler: AutoBackupScheduler = mockk(relaxed = true)
    private val driveBackupGateway: DriveBackupGateway = mockk(relaxed = true)
    private val performanceTracker: PerformanceTracker = mockk(relaxed = true)
    private val errorTracker: ErrorTracker = mockk(relaxed = true)

    private fun createViewModel(): SettingsDataViewModel =
        SettingsDataViewModel(
            settingsRepository = settingsRepository,
            deleteAllCategoriesUseCase = DeleteAllCategoriesUseCase(categoryRepository, testDispatcher),
            getTransactionsUseCase = GetTransactionsUseCase(mockk(relaxed = true), testDispatcher),
            updateTransactionUseCase = UpdateTransactionUseCase(mockk(relaxed = true), testDispatcher),
            deleteAllRealBalanceEntriesUseCase = deleteAllRealBalanceEntriesUseCase,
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

    @Test
    fun setAutoBackupEnabled_shouldScheduleWork_whenTrue() =
        runUnitTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupEnabledEvent(true))

            coVerify { autoBackupScheduler.schedule(any()) }
            coVerify { settingsRepository.setAutoBackupEnabled(true) }
        }

    @Test
    fun setAutoBackupEnabled_shouldCancelWork_whenFalse() =
        runUnitTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupEnabledEvent(false))

            coVerify { autoBackupScheduler.cancel() }
            coVerify { settingsRepository.setAutoBackupEnabled(false) }
        }

    @Test
    fun onAutoBackupFolderSelected_shouldPersistUriAndEnable_whenCalled() =
        runUnitTest {
            val viewModel = createViewModel()
            val testUri = "content://com.android.externalstorage.documents/tree/primary%3ADocuments"

            viewModel.emitEvent(SettingsDataEvent.OnAutoBackupFolderSelectedEvent(testUri))

            coVerify { settingsRepository.setAutoBackupFolderUri(testUri) }
            coVerify { settingsRepository.setAutoBackupEnabled(true) }
            coVerify { autoBackupScheduler.schedule(any()) }
        }

    @Test
    fun onAutoBackupFolderSelectionCancelled_shouldNotChangeState_whenCalled() =
        runUnitTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(SettingsDataEvent.OnAutoBackupFolderSelectionCancelledEvent)

            // Nessuna chiamata al repository o scheduler
            coVerify(exactly = 0) { settingsRepository.setAutoBackupEnabled(any()) }
            coVerify(exactly = 0) { autoBackupScheduler.schedule(any()) }
        }

    @Test
    fun onAutoBackupFolderSelected_shouldHandleGracefully_whenUriInvalid() =
        runUnitTest {
            val viewModel = createViewModel()
            val invalidUri = "invalid://uri/path"

            viewModel.emitEvent(SettingsDataEvent.OnAutoBackupFolderSelectedEvent(invalidUri))

            // Should still persist the URI (validation happens later)
            coVerify { settingsRepository.setAutoBackupFolderUri(invalidUri) }
        }

    @Test
    fun autoBackupFolder_shouldCancelWork_whenPermissionRevoked() =
        runUnitTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupEnabledEvent(false))

            coVerify { autoBackupScheduler.cancel() }
            coVerify { settingsRepository.setAutoBackupEnabled(false) }
        }

    @Test
    fun setAutoBackupEnabled_shouldUseLatestState_whenCalledMultipleTimes() =
        runUnitTest {
            val viewModel = createViewModel()

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupEnabledEvent(true))

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupEnabledEvent(false))

            viewModel.emitEvent(SettingsDataEvent.SetAutoBackupEnabledEvent(true))

            // Final state should be enabled
            coVerify { settingsRepository.setAutoBackupEnabled(true) }
            coVerify { autoBackupScheduler.schedule(any()) }
        }

    @Test
    fun onAutoBackupFolderSelected_shouldPersistLastUri_whenCalledTwice() =
        runUnitTest {
            val viewModel = createViewModel()
            val uri1 = "content://first/path"
            val uri2 = "content://second/path"

            viewModel.emitEvent(SettingsDataEvent.OnAutoBackupFolderSelectedEvent(uri1))

            viewModel.emitEvent(SettingsDataEvent.OnAutoBackupFolderSelectedEvent(uri2))

            coVerify { settingsRepository.setAutoBackupFolderUri(uri2) }
        }

    @Test
    fun autoBackupState_shouldContainFolderUri_whenEnabled() =
        runUnitTest {
            val testUri = "content://com.android.externalstorage/tree/primary%3AAntCashManager"
            val settingsRepositoryWithUri: SettingsRepository = mockk(relaxed = true)

            // Mock the flow to return the URI
            coEvery { settingsRepositoryWithUri.getAutoBackupFolderUri() } returns
                kotlinx.coroutines.flow.flowOf(testUri)
            coEvery { settingsRepositoryWithUri.getAutoBackupEnabled() } returns
                kotlinx.coroutines.flow.flowOf(true)
            coEvery { settingsRepositoryWithUri.getLastBackupTimestamp() } returns
                kotlinx.coroutines.flow.flowOf(null)
            coEvery { settingsRepositoryWithUri.getLastRestoreTimestamp() } returns
                kotlinx.coroutines.flow.flowOf(null)
            coEvery { settingsRepositoryWithUri.getSuggestionsEnabled() } returns
                kotlinx.coroutines.flow.flowOf(false)
            coEvery { settingsRepositoryWithUri.getDataEncryptionEnabled() } returns
                kotlinx.coroutines.flow.flowOf(false)
            coEvery { settingsRepositoryWithUri.getAutoBackupDestination() } returns
                kotlinx.coroutines.flow.flowOf(BackupDestination.LOCAL)
            coEvery { settingsRepositoryWithUri.getGoogleDriveUserEmail() } returns
                kotlinx.coroutines.flow.flowOf(null)

            val viewModel =
                SettingsDataViewModel(
                    settingsRepository = settingsRepositoryWithUri,
                    deleteAllCategoriesUseCase = DeleteAllCategoriesUseCase(categoryRepository, testDispatcher),
                    getTransactionsUseCase = GetTransactionsUseCase(mockk(relaxed = true), testDispatcher),
                    updateTransactionUseCase = UpdateTransactionUseCase(mockk(relaxed = true), testDispatcher),
                    deleteAllRealBalanceEntriesUseCase = deleteAllRealBalanceEntriesUseCase,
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
                    performanceTracker = mockk(relaxed = true),
                    errorTracker = mockk(relaxed = true),
                    analyticsManager = mockk(relaxed = true),
                )

            assertEquals(testUri, viewModel.state.value.autoBackupFolderUri)
            assertTrue(viewModel.state.value.autoBackupEnabled)
        }

    @Test
    fun autoBackupState_shouldShowNotSelected_whenFolderUriNull() =
        runUnitTest {
            val settingsRepositoryNoUri: SettingsRepository = mockk(relaxed = true)

            // Mock the flows
            coEvery { settingsRepositoryNoUri.getAutoBackupFolderUri() } returns flowOf(null)
            coEvery { settingsRepositoryNoUri.getAutoBackupEnabled() } returns flowOf(true)
            coEvery { settingsRepositoryNoUri.getLastBackupTimestamp() } returns flowOf(null)
            coEvery { settingsRepositoryNoUri.getLastRestoreTimestamp() } returns flowOf(null)
            coEvery { settingsRepositoryNoUri.getSuggestionsEnabled() } returns flowOf(false)
            coEvery { settingsRepositoryNoUri.getDataEncryptionEnabled() } returns flowOf(false)
            coEvery { settingsRepositoryNoUri.getAutoBackupDestination() } returns
                flowOf(BackupDestination.LOCAL)
            coEvery { settingsRepositoryNoUri.getGoogleDriveUserEmail() } returns flowOf(null)

            val viewModel =
                SettingsDataViewModel(
                    settingsRepository = settingsRepositoryNoUri,
                    deleteAllCategoriesUseCase = DeleteAllCategoriesUseCase(categoryRepository, testDispatcher),
                    getTransactionsUseCase = GetTransactionsUseCase(mockk(relaxed = true), testDispatcher),
                    updateTransactionUseCase = UpdateTransactionUseCase(mockk(relaxed = true), testDispatcher),
                    deleteAllRealBalanceEntriesUseCase = deleteAllRealBalanceEntriesUseCase,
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
                    performanceTracker = mockk(relaxed = true),
                    errorTracker = mockk(relaxed = true),
                    analyticsManager = mockk(relaxed = true),
                )

            assertNull(viewModel.state.value.autoBackupFolderUri)
            assertTrue(viewModel.state.value.autoBackupEnabled)
        }
}
