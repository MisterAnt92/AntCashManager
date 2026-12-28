package com.antcashmanager.domain.usecase.base

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class ObservableUseCaseTest {
    private class SuccessUseCase : ObservableUseCase<Unit, Int>(Dispatchers.Unconfined) {
        override fun execute(params: Unit): Flow<Int> = flowOf(1, 2)
    }

    private class SyncThrowUseCase : ObservableUseCase<Unit, Int>(Dispatchers.Unconfined) {
        override fun execute(params: Unit): Flow<Int> = throw IllegalStateException("sync")
    }

    private class FlowThrowUseCase : ObservableUseCase<Unit, Int>(Dispatchers.Unconfined) {
        override fun execute(params: Unit): Flow<Int> =
            kotlinx.coroutines.flow.flow { throw IllegalArgumentException("flow") }
    }

    @Test
    fun invoke_shouldEmitSuccessValues_whenFlowSucceeds() =
        runTest {
            val values = SuccessUseCase()(Unit).first()

            assertTrue(values.isSuccess)
            assertEquals(1, values.getOrNull())
        }

    @Test
    fun invoke_shouldEmitFailure_whenExecuteThrowsSynchronously() =
        runTest {
            val result = SyncThrowUseCase()(Unit).first()

            assertTrue(result.isFailure)
            assertEquals("sync", result.exceptionOrNull()?.message)
        }

    @Test
    fun invoke_shouldEmitFailure_whenFlowThrows() =
        runTest {
            val result = FlowThrowUseCase()(Unit).first()

            assertTrue(result.isFailure)
            assertEquals("flow", result.exceptionOrNull()?.message)
        }

    @Test(expected = CancellationException::class)
    fun invoke_shouldPropagateCancellation_whenFlowIsCancelled() {
        kotlinx.coroutines.runBlocking {
            val cancelling =
                object : ObservableUseCase<Unit, Int>(Dispatchers.Unconfined) {
                    override fun execute(params: Unit): Flow<Int> =
                        kotlinx.coroutines.flow.flow { throw CancellationException("cancelled") }
                }
            cancelling(Unit).first()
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
                object : ObservableUseCase<Int, Int>(dispatcher) {
                    override fun execute(params: Int): Flow<Int> = flowOf(params + 1)
                }

            assertEquals(8, useCase(7).first().getOrThrow())
            assertTrue(dispatcher.dispatchCount > 0)
        }
}
