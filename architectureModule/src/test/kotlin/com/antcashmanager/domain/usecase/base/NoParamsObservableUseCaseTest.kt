package com.antcashmanager.domain.usecase.base

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoParamsObservableUseCaseTest {
    private class CountingUseCase : NoParamsObservableUseCase<Int>(Dispatchers.Unconfined) {
        override fun execute(params: Unit): Flow<Int> = flowOf(3, 4)
    }

    @Test
    fun invoke_shouldEmitSuccessValues_whenNoParamsFlowSucceeds() =
        runTest {
            val first = CountingUseCase()().first()

            assertTrue(first.isSuccess)
            assertEquals(3, first.getOrNull())
        }

    @Test
    fun invoke_shouldEmitFailure_whenNoParamsExecuteThrowsSynchronously() =
        runTest {
            val throwing =
                object : NoParamsObservableUseCase<Int>(Dispatchers.Unconfined) {
                    override fun execute(params: Unit): Flow<Int> = throw IllegalStateException("sync")
                }

            val result = throwing().first()

            assertTrue(result.isFailure)
            assertEquals("sync", result.exceptionOrNull()?.message)
        }
}
