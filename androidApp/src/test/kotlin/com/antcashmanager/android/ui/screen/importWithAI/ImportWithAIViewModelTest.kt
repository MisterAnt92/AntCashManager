package com.antcashmanager.android.ui.screen.importWithAI

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.android.analytics.AnalyticsManager
import com.antcashmanager.android.domain.usecase.backup.GenerateImportStructureTemplateUseCase
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ImportWithAIViewModelTest : BaseUnitTest() {
    private lateinit var analyticsManager: AnalyticsManager
    private lateinit var viewModel: ImportWithAIViewModel

    @Before
    fun setup() {
        analyticsManager = mockk(relaxed = true)
        viewModel =
            ImportWithAIViewModel(
                generateImportStructureTemplateUseCase = GenerateImportStructureTemplateUseCase(testDispatcher),
                analyticsManager = analyticsManager,
            )
    }

    @Test
    fun onDownloadStructureFileEvent_shouldPopulatePendingFile_whenGenerationSucceeds() =
        runViewModelTest {
            viewModel.emitEvent(ImportWithAIEvent.DownloadStructureFileEvent)
            advanceUntilIdle()

            assertNotNull(viewModel.state.value.pendingStructureFileData)
            assertNotNull(viewModel.state.value.pendingStructureFileName)
            assertTrue(viewModel.state.value.pendingStructureFileName!!.endsWith(".json"))
        }

    @Test
    fun onStructureFileSavedEvent_shouldClearPendingAndMarkSuccess() =
        runViewModelTest {
            viewModel.emitEvent(ImportWithAIEvent.DownloadStructureFileEvent)
            advanceUntilIdle()

            viewModel.emitEvent(ImportWithAIEvent.OnStructureFileSavedEvent)
            advanceUntilIdle()

            assertNull(viewModel.state.value.pendingStructureFileData)
            assertNull(viewModel.state.value.pendingStructureFileName)
            assertEquals(StructureSaveResult.Success, viewModel.state.value.saveResult)
        }

    @Test
    fun onStructureFileSaveErrorEvent_shouldClearPendingAndMarkError() =
        runViewModelTest {
            viewModel.emitEvent(ImportWithAIEvent.DownloadStructureFileEvent)
            advanceUntilIdle()

            viewModel.emitEvent(ImportWithAIEvent.OnStructureFileSaveErrorEvent("boom"))
            advanceUntilIdle()

            assertNull(viewModel.state.value.pendingStructureFileData)
            assertNull(viewModel.state.value.pendingStructureFileName)
            assertEquals(StructureSaveResult.Error("boom"), viewModel.state.value.saveResult)
        }

    @Test
    fun onClearPendingStructureFileRequestEvent_shouldClearPending_withoutChangingSaveResult() =
        runViewModelTest {
            viewModel.emitEvent(ImportWithAIEvent.DownloadStructureFileEvent)
            advanceUntilIdle()

            viewModel.emitEvent(ImportWithAIEvent.ClearPendingStructureFileRequestEvent)
            advanceUntilIdle()

            assertNull(viewModel.state.value.pendingStructureFileData)
            assertNull(viewModel.state.value.pendingStructureFileName)
            assertEquals(StructureSaveResult.Idle, viewModel.state.value.saveResult)
        }
}
