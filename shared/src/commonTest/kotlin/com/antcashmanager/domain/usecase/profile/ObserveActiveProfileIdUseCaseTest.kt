package com.antcashmanager.domain.usecase.profile

import com.antcashmanager.domain.manager.ProfileManager
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveActiveProfileIdUseCaseTest : BaseUseCaseTest() {
    private val profileManager: ProfileManager = mockk()

    @Test
    fun invoke_shouldEmitActiveProfileId_whenManagerHasActiveProfile() = runUnitTest {
        every { profileManager.activeProfileId } returns MutableStateFlow(5L)

        val emitted = ObserveActiveProfileIdUseCase(profileManager, testDispatcher).invoke().first().getOrThrow()

        assertEquals(5L, emitted)
    }
}
