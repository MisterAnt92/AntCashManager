package com.antcashmanager.android.ui.base

import com.antcashmanager.android.BaseUnitTest
import com.antcashmanager.architecture.UIEvent
import com.antcashmanager.architecture.UIState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Test

class AndroidBaseViewModelTest : BaseUnitTest() {
    private data class RecorderState(
        val handled: List<String> = emptyList(),
    ) : UIState()

    private class StrayCancellationEvent : UIEvent()

    private class ValueEvent(
        val value: String,
    ) : UIEvent()

    private class RecorderViewModel : AndroidBaseViewModel<UIEvent, RecorderState>(RecorderState()) {
        override fun handleEvent(event: UIEvent) {
            when (event) {
                is StrayCancellationEvent -> throw CancellationException("stray cancellation")
                is ValueEvent -> _state.update { it.copy(handled = it.handled + event.value) }
                else -> Unit
            }
        }
    }

    @Test
    fun handleEvent_shouldContinueProcessing_whenEventThrowsCancellationWhileScopeIsActive() =
        runViewModelTest {
            val viewModel = RecorderViewModel()

            viewModel.emitEvent(StrayCancellationEvent())
            viewModel.emitEvent(ValueEvent("after"))
            advanceUntilIdle()

            assertEquals(listOf("after"), viewModel.state.value.handled)
        }

    @Test
    fun handleEvent_shouldProcessEventsInFifoOrder() =
        runViewModelTest {
            val viewModel = RecorderViewModel()

            viewModel.emitEvent(ValueEvent("first"))
            viewModel.emitEvent(ValueEvent("second"))
            viewModel.emitEvent(ValueEvent("third"))
            advanceUntilIdle()

            assertEquals(listOf("first", "second", "third"), viewModel.state.value.handled)
        }
}
