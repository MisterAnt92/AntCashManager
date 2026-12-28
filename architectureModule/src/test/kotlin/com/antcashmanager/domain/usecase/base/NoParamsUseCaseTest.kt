package com.antcashmanager.domain.usecase.base

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class NoParamsUseCaseTest {
    private class ConstantUseCase : NoParamsUseCase<String>(Dispatchers.Unconfined) {
        override suspend fun execute(params: Unit): String = "ok"
    }

    private class CancellingNoParamsUseCase : NoParamsUseCase<Int>(Dispatchers.Unconfined) {
        override suspend fun execute(params: Unit): Int = throw CancellationException("cancelled")
    }

    @Test
    fun invoke_shouldReturnSuccess_whenNoParamsExecuteSucceeds() =
        runTest {
            val result = ConstantUseCase()()

            assertEquals("ok", result.getOrNull())
        }

    @Test
    fun invoke_shouldRethrowCancellation_whenNoParamsExecuteIsCancelled() =
        runTest {
            try {
                CancellingNoParamsUseCase()()
                fail("CancellationException should propagate")
            } catch (e: CancellationException) {
                assertEquals("cancelled", e.message)
            }
        }

    @Test
    fun invoke_shouldReturnFailure_whenNoParamsExecuteThrows() =
        runTest {
            val failing =
                object : NoParamsUseCase<Int>(Dispatchers.Unconfined) {
                    override suspend fun execute(params: Unit): Int = throw IllegalStateException("boom")
                }

            val result = failing()

            assertTrue(result.isFailure)
            assertEquals("boom", result.exceptionOrNull()?.message)
        }
}
