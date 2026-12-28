package com.antcashmanager.domain.usecase.base

import com.antcashmanager.domain.util.runSuspendCatching
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.coroutines.CoroutineContext
import org.junit.Test

class UseCaseTest {
    private class SuccessUseCase : UseCase<Int, Int>(Dispatchers.Unconfined) {
        override suspend fun execute(params: Int): Int = params * 2
    }

    private class FailingUseCase : UseCase<Unit, Int>(Dispatchers.Unconfined) {
        override suspend fun execute(params: Unit): Int = throw IllegalStateException("boom")
    }

    private class CancellingUseCase : UseCase<Unit, Int>(Dispatchers.Unconfined) {
        override suspend fun execute(params: Unit): Int = throw CancellationException("cancelled")
    }

    @Test
    fun invoke_shouldReturnSuccess_whenExecuteSucceeds() =
        runTest {
            val result = SuccessUseCase()(21)

            assertEquals(42, result.getOrNull())
        }

    @Test
    fun invoke_shouldReturnFailure_whenExecuteThrows() =
        runTest {
            val result = FailingUseCase()(Unit)

            assertTrue(result.isFailure)
            assertEquals("boom", result.exceptionOrNull()?.message)
        }

    @Test
    fun invoke_shouldRethrowCancellation_whenExecuteIsCancelled() =
        runTest {
            try {
                CancellingUseCase()(Unit)
                fail("CancellationException should propagate")
            } catch (e: CancellationException) {
                assertEquals("cancelled", e.message)
            }
        }

    @Test
    fun runSuspendCatching_shouldWrapException_whenNotCancellation() {
        val result = runSuspendCatching { throw IllegalStateException("x") }

        assertTrue(result.isFailure)
    }

    @Test
    fun runSuspendCatching_shouldRethrowCancellation() {
        try {
            runSuspendCatching { throw CancellationException("c") }
            fail("CancellationException should propagate")
        } catch (e: CancellationException) {
            assertEquals("c", e.message)
        }
    }

    private class RecordingDispatcher : CoroutineDispatcher() {
        var dispatchCount = 0

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            dispatchCount++
            block.run()
        }
    }

    @Test
    fun invoke_shouldRunOnConfiguredDispatcher() =
        runTest {
            val dispatcher = RecordingDispatcher()
            val useCase =
                object : UseCase<Int, Int>(dispatcher) {
                    override suspend fun execute(params: Int): Int = params + 1
                }

            assertEquals(8, useCase(7).getOrThrow())
            assertTrue(dispatcher.dispatchCount > 0)
        }
}
