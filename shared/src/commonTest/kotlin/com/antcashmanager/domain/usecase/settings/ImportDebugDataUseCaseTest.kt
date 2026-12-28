package com.antcashmanager.domain.usecase.settings

import com.antcashmanager.domain.repository.DebugDataRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.coEvery
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals

class ImportDebugDataUseCaseTest : BaseUseCaseTest() {
    private val debugDataRepository: DebugDataRepository = mockk()

    @Test
    fun importDebugData_shouldReturnRepositoryResult_whenCalled() = runUnitTest {
        coEvery { debugDataRepository.importDebugData() } returns false

        val result = ImportDebugDataUseCase(debugDataRepository, testDispatcher).invoke().getOrThrow()

        assertEquals(false, result)
    }
}
