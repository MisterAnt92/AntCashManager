package com.antcashmanager.android.ui.settingsData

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
import com.antcashmanager.android.analytics.AnalyticsConstants.Events
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.analytics.tracker.ErrorTracker
import com.antcashmanager.android.analytics.tracker.PerformanceTracker
import com.antcashmanager.android.data.backup.BackupService
import com.antcashmanager.android.data.backup.RestoreResult
import com.antcashmanager.android.security.BackupPayloadCipher
import com.antcashmanager.android.ui.screen.settings.dataManagement.BackupResult
import com.antcashmanager.android.ui.screen.settings.dataManagement.DeleteResult
import com.antcashmanager.android.ui.screen.settings.dataManagement.RestoreOperationResult
import com.antcashmanager.android.ui.screen.settings.dataManagement.RestoreSuccessInfo
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataViewModel
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataEvent
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.SettingsRepository
import com.antcashmanager.domain.usecase.transaction.DeleteAllTransactionsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import com.antcashmanager.android.drive.DriveBackupGateway
import com.antcashmanager.android.work.AutoBackupScheduler
import com.antcashmanager.android.domain.usecase.backup.CancelAutoBackupUseCase
import com.antcashmanager.android.domain.usecase.backup.ScheduleAutoBackupUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsDataViewModelMockkTest : BaseUnitTest() {
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var deleteAllTransactionsUseCase: DeleteAllTransactionsUseCase
    private lateinit var deleteAllRealBalanceEntriesUseCase: DeleteAllRealBalanceEntriesUseCase
    private lateinit var backupService: BackupService
    private lateinit var analyticsManager: AnalyticsManager

    @Before
    fun setup() {
        settingsRepository = mockk(relaxed = true)
        categoryRepository = mockk(relaxed = true)
        deleteAllTransactionsUseCase = mockk()
        deleteAllRealBalanceEntriesUseCase = mockk()
        coEvery { deleteAllRealBalanceEntriesUseCase() } returns Result.success(Unit)
        backupService = mockk()
        analyticsManager = mockk(relaxed = true)

        every { settingsRepository.getDataEncryptionEnabled() } returns flowOf(false)
        every { settingsRepository.getLastBackupTimestamp() } returns flowOf(null)
        every { settingsRepository.getLastRestoreTimestamp() } returns flowOf(null)
        every { settingsRepository.getSuggestionsEnabled() } returns flowOf(true)
        every { settingsRepository.getSuggestionsClearedAt() } returns flowOf(null)
        coEvery { settingsRepository.setDataEncryptionEnabled(any()) } returns Unit
        coEvery { settingsRepository.setLastBackupTimestamp(any()) } returns Unit
        coEvery { settingsRepository.setLastRestoreTimestamp(any()) } returns Unit
        coEvery { settingsRepository.setSuggestionsEnabled(any()) } returns Unit
        coEvery { settingsRepository.setSuggestionsClearedAt(any()) } returns Unit
        coEvery { settingsRepository.resetAllPreferences() } returns Unit
        coEvery { categoryRepository.deleteAllCategories() } returns Unit

        mockkObject(BackupPayloadCipher)
    }

    @After
    fun tearDown() {
        unmockkObject(BackupPayloadCipher)
    }

    // ── Toggle encryption ──

    @Test
    fun setDataEncryptionEnabled_shouldDelegateToRepository_whenToggled() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.SetDataEncryptionEnabledEvent(true))
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsRepository.setDataEncryptionEnabled(true) }
        }

    // ── Suggestions ──

    @Test
    fun setSuggestionsEnabled_shouldDelegateToRepository_whenToggled() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.SetSuggestionsEnabledEvent(false))
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsRepository.setSuggestionsEnabled(false) }
        }

    @Test
    fun state_shouldReflectSuggestionsEnabledFromRepository_whenCollected() =
        runViewModelTest {
            every { settingsRepository.getSuggestionsEnabled() } returns flowOf(false)

            val viewModel = buildViewModel()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.suggestionsEnabled)
        }

    @Test
    fun showDeleteSuggestionsDialog_shouldSetDialogVisible_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.ShowDeleteSuggestionsDialogEvent)

            assertTrue(viewModel.state.value.showDeleteSuggestionsDialog)
        }

    @Test
    fun dismissDeleteSuggestionsDialog_shouldHideDialog_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.ShowDeleteSuggestionsDialogEvent)

            viewModel.emitEvent(SettingsDataEvent.DismissDeleteSuggestionsDialogEvent)

            assertFalse(viewModel.state.value.showDeleteSuggestionsDialog)
        }

    @Test
    fun deleteAllSuggestions_shouldPersistClearedTimestampAndHideDialog_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.ShowDeleteSuggestionsDialogEvent)

            viewModel.emitEvent(SettingsDataEvent.DeleteAllSuggestionsEvent)
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsRepository.setSuggestionsClearedAt(any()) }
            assertFalse(viewModel.state.value.showDeleteSuggestionsDialog)
        }

    // ── Dialog show/dismiss ──

    @Test
    fun showDeleteConfirmDialog_shouldSetDialogVisible_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.ShowDeleteConfirmDialogEvent)

            assertTrue(viewModel.state.value.showDeleteConfirmDialog)
        }

    @Test
    fun dismissDeleteConfirmDialog_shouldHideDialog_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.ShowDeleteConfirmDialogEvent)

            viewModel.emitEvent(SettingsDataEvent.DismissDeleteConfirmDialogEvent)

            assertFalse(viewModel.state.value.showDeleteConfirmDialog)
        }

    @Test
    fun dismissDeleteSuccessDialog_shouldResetDeleteResultToIdle_whenCalled() =
        runViewModelTest {
            coEvery { deleteAllTransactionsUseCase() } returns Result.success(Unit)
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.DeleteAllDataEvent)
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.DismissDeleteSuccessDialogEvent)

            val state = viewModel.state.value
            assertFalse(state.showDeleteSuccessDialog)
            assertEquals(DeleteResult.Idle, state.deleteResult)
        }

    @Test
    fun showResetPreferencesDialog_shouldSetDialogVisible_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.ShowResetPreferencesDialogEvent)

            assertTrue(viewModel.state.value.showResetPreferencesDialog)
        }

    @Test
    fun dismissResetPreferencesDialog_shouldHideDialog_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.ShowResetPreferencesDialogEvent)

            viewModel.emitEvent(SettingsDataEvent.DismissResetPreferencesDialogEvent)

            assertFalse(viewModel.state.value.showResetPreferencesDialog)
        }

    @Test
    fun dismissBackupSuccessDialog_shouldResetBackupResultToIdle_whenCalled() =
        runViewModelTest {
            coEvery { backupService.createBackup() } returns Result.success("{}")
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.DismissBackupSuccessDialogEvent)

            val state = viewModel.state.value
            assertFalse(state.showBackupSuccessDialog)
            assertEquals(BackupResult.Idle, state.backupResult)
        }

    @Test
    fun dismissBackupErrorDialog_shouldClearErrorMessageAndHideDialog_whenCalled() =
        runViewModelTest {
            coEvery { backupService.createBackup() } returns Result.failure(IllegalStateException("backup failed"))
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.DismissBackupErrorDialogEvent)

            val state = viewModel.state.value
            assertFalse(state.showBackupErrorDialog)
            assertEquals(BackupResult.Idle, state.backupResult)
            assertEquals("", state.backupErrorMessage)
        }

    @Test
    fun dismissRestoreSuccessDialog_shouldClearSuccessInfoAndHideDialog_whenCalled() =
        runViewModelTest {
            every { BackupPayloadCipher.isEncryptedPayload(any()) } returns false
            coEvery { backupService.restoreBackup(any()) } returns
                Result.success(
                    RestoreResult(
                        3,
                        2,
                    ),
                )
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.RestoreBackupEvent("{}"))
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.DismissRestoreSuccessDialogEvent)

            val state = viewModel.state.value
            assertFalse(state.showRestoreSuccessDialog)
            assertNull(state.restoreSuccessInfo)
        }

    @Test
    fun dismissRestoreErrorDialog_shouldClearErrorMessageAndHideDialog_whenCalled() =
        runViewModelTest {
            every { BackupPayloadCipher.isEncryptedPayload(any()) } returns false
            coEvery { backupService.restoreBackup(any()) } returns
                Result.failure(
                    IllegalStateException("restore failed"),
                )
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.RestoreBackupEvent("{}"))
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.DismissRestoreErrorDialogEvent)

            val state = viewModel.state.value
            assertFalse(state.showRestoreErrorDialog)
            assertEquals("", state.restoreErrorMessage)
        }

    @Test
    fun onBackupFileSaved_shouldClearPendingBackupDataAndShowSuccessDialog_whenCalled() =
        runViewModelTest {
            coEvery { backupService.createBackup() } returns Result.success("{}")
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.OnBackupFileSavedEvent)

            val state = viewModel.state.value
            assertNull(state.pendingBackupData)
            assertNull(state.pendingBackupFileName)
            assertTrue(state.showBackupSuccessDialog)
        }

    @Test
    fun onBackupFileSaved_shouldPersistLastBackupTimestamp_whenCalled() =
        runViewModelTest {
            coEvery { backupService.createBackup() } returns Result.success("{}")
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.OnBackupFileSavedEvent)
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsRepository.setLastBackupTimestamp(any()) }
        }

    @Test
    fun clearPendingBackupRequest_shouldClearPendingBackupDataWithoutShowingDialog_whenCalled() =
        runViewModelTest {
            coEvery { backupService.createBackup() } returns Result.success("{}")
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.ClearPendingBackupRequestEvent)

            val state = viewModel.state.value
            assertNull(state.pendingBackupData)
            assertNull(state.pendingBackupFileName)
            assertFalse(state.showBackupSuccessDialog)
        }

    @Test
    fun onBackupFileSaveError_shouldSetErrorStateAndShowErrorDialog_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.OnBackupFileSaveErrorEvent("disk full"))

            val state = viewModel.state.value
            assertEquals(BackupResult.Error("disk full"), state.backupResult)
            assertEquals("disk full", state.backupErrorMessage)
            assertTrue(state.showBackupErrorDialog)
        }

    @Test
    fun onRestoreFileReadError_shouldSetErrorStateAndShowErrorDialog_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.OnRestoreFileReadErrorEvent("file not readable"))

            val state = viewModel.state.value
            assertEquals(RestoreOperationResult.Error("file not readable"), state.restoreResult)
            assertEquals("file not readable", state.restoreErrorMessage)
            assertTrue(state.showRestoreErrorDialog)
            verify(exactly = 1) { analyticsManager.logEvent(Events.BACKUP_FILE_READ_ERROR, any()) }
        }

    // ── deleteAllData ──

    @Test
    fun deleteAllData_shouldShowSuccessDialog_whenDeleteAndCategoryCleanupSucceed() =
        runViewModelTest {
            coEvery { deleteAllTransactionsUseCase() } returns Result.success(Unit)
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.DeleteAllDataEvent)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(DeleteResult.Success, state.deleteResult)
            assertTrue(state.showDeleteSuccessDialog)
            assertFalse(state.showDeleteConfirmDialog)
            coVerify(exactly = 1) { categoryRepository.deleteAllCategories() }
        }

    @Test
    fun deleteAllData_shouldSetErrorResult_whenDeleteAllTransactionsUseCaseFails() =
        runViewModelTest {
            coEvery { deleteAllTransactionsUseCase() } returns
                Result.failure(
                    IllegalStateException(
                        "delete failed",
                    ),
                )
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.DeleteAllDataEvent)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(DeleteResult.Error("delete failed"), state.deleteResult)
            assertFalse(state.showDeleteConfirmDialog)
        }

    // ── createBackup ──

    @Test
    fun createBackup_shouldStorePendingUnencryptedPayload_whenEncryptionDisabled() =
        runViewModelTest {
            every { settingsRepository.getDataEncryptionEnabled() } returns flowOf(false)
            coEvery { backupService.createBackup() } returns Result.success("{\"json\":true}")
            val viewModel = buildViewModel()
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            val state = viewModel.state.value
            val fileName = state.pendingBackupFileName!!
            assertEquals("{\"json\":true}", state.pendingBackupData)
            assertTrue(fileName.startsWith("antcashmanager_backup_"))
            assertTrue(fileName.endsWith(".json"))
            assertEquals(BackupResult.Success, state.backupResult)
        }

    @Test
    fun createBackup_shouldEncryptPendingPayload_whenEncryptionEnabled() =
        runViewModelTest {
            every { settingsRepository.getDataEncryptionEnabled() } returns flowOf(true)
            coEvery { backupService.createBackup() } returns Result.success("{\"json\":true}")
            every { BackupPayloadCipher.encrypt("{\"json\":true}") } returns "ACM_ENC_V1:encrypted"
            val viewModel = buildViewModel()
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            assertEquals("ACM_ENC_V1:encrypted", viewModel.state.value.pendingBackupData)
        }

    @Test
    fun createBackup_shouldShowErrorDialog_whenBackupServiceFails() =
        runViewModelTest {
            coEvery { backupService.createBackup() } returns Result.failure(IllegalStateException("backup failed"))
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertTrue(state.showBackupErrorDialog)
            assertEquals(BackupResult.Error("backup failed"), state.backupResult)
        }

    @Test
    fun createBackup_shouldShowErrorDialog_whenEncryptionThrows() =
        runViewModelTest {
            every { settingsRepository.getDataEncryptionEnabled() } returns flowOf(true)
            coEvery { backupService.createBackup() } returns Result.success("{\"json\":true}")
            every { BackupPayloadCipher.encrypt(any()) } throws IllegalStateException("keystore error")
            val viewModel = buildViewModel()
            advanceUntilIdle()

            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertTrue(state.showBackupErrorDialog)
            assertNull(state.pendingBackupData)
        }

    // ── restoreBackup ──

    @Test
    fun restoreBackup_shouldShowSuccessDialogWithCounts_whenUnencryptedPayloadRestoresSuccessfully() =
        runViewModelTest {
            every { BackupPayloadCipher.isEncryptedPayload(any()) } returns false
            coEvery { backupService.restoreBackup("{\"json\":true}") } returns
                Result.success(
                    RestoreResult(3, 2),
                )
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.RestoreBackupEvent("{\"json\":true}"))
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(RestoreSuccessInfo(3, 2), state.restoreSuccessInfo)
            assertTrue(state.showRestoreSuccessDialog)
        }

    @Test
    fun restoreBackup_shouldPersistLastRestoreTimestamp_whenSuccessful() =
        runViewModelTest {
            every { BackupPayloadCipher.isEncryptedPayload(any()) } returns false
            coEvery { backupService.restoreBackup("{\"json\":true}") } returns
                Result.success(
                    RestoreResult(3, 2),
                )
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.RestoreBackupEvent("{\"json\":true}"))
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsRepository.setLastRestoreTimestamp(any()) }
        }

    @Test
    fun restoreBackup_shouldDecryptPayloadBeforeDelegating_whenPayloadIsEncrypted() =
        runViewModelTest {
            every { BackupPayloadCipher.isEncryptedPayload("ACM_ENC_V1:encrypted") } returns true
            every { BackupPayloadCipher.decrypt("ACM_ENC_V1:encrypted") } returns "{\"json\":true}"
            coEvery { backupService.restoreBackup(any()) } returns
                Result.success(
                    RestoreResult(
                        1,
                        1,
                    ),
                )
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.RestoreBackupEvent("ACM_ENC_V1:encrypted"))
            advanceUntilIdle()

            coVerify(exactly = 1) { backupService.restoreBackup("{\"json\":true}") }
        }

    @Test
    fun restoreBackup_shouldShowErrorDialog_whenBackupServiceFails() =
        runViewModelTest {
            every { BackupPayloadCipher.isEncryptedPayload(any()) } returns false
            coEvery { backupService.restoreBackup(any()) } returns
                Result.failure(
                    IllegalStateException(
                        "restore failed",
                    ),
                )
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.RestoreBackupEvent("{\"json\":true}"))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.showRestoreErrorDialog)
            coVerify(exactly = 0) { settingsRepository.setLastRestoreTimestamp(any()) }
        }

    @Test
    fun restoreBackup_shouldShowErrorDialog_whenDecryptionThrows() =
        runViewModelTest {
            every { BackupPayloadCipher.isEncryptedPayload(any()) } returns true
            every { BackupPayloadCipher.decrypt(any()) } throws IllegalStateException("bad payload")
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.RestoreBackupEvent("ACM_ENC_V1:corrupted"))
            advanceUntilIdle()

            assertTrue(viewModel.state.value.showRestoreErrorDialog)
            coVerify(exactly = 0) { backupService.restoreBackup(any()) }
        }

    // ── resetAllPreferences ──

    @Test
    fun resetAllPreferences_shouldDelegateToRepositoryAndHideDialog_whenCalled() =
        runViewModelTest {
            val viewModel = buildViewModel()
            viewModel.emitEvent(SettingsDataEvent.ShowResetPreferencesDialogEvent)

            viewModel.emitEvent(SettingsDataEvent.ResetAllPreferencesEvent)
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsRepository.resetAllPreferences() }
            assertFalse(viewModel.state.value.showResetPreferencesDialog)
        }

    private fun buildViewModel(): SettingsDataViewModel {
        val autoBackupScheduler: AutoBackupScheduler = mockk(relaxed = true)
        val driveBackupGateway: DriveBackupGateway = mockk(relaxed = true)
        val performanceTracker: PerformanceTracker = mockk(relaxed = true)
        val errorTracker: ErrorTracker = mockk(relaxed = true)

        return SettingsDataViewModel(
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
            analyticsManager = analyticsManager,
        )
    }

    @Test
    fun createBackup_shouldReplaceRunningJob_whenRequestedAgain() =
        runViewModelTest {
            val gate = CompletableDeferred<Result<String>>()
            coEvery { backupService.createBackup() } coAnswers { gate.await() }
            val viewModel = buildViewModel()

            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()
            assertEquals(BackupResult.Loading, viewModel.state.value.backupResult)

            viewModel.emitEvent(SettingsDataEvent.CreateBackupEvent)
            advanceUntilIdle()
            gate.complete(Result.success("{}"))
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(BackupResult.Success, state.backupResult)
            assertNotNull(state.pendingBackupData)
        }
}
