package com.antcashmanager.domain.usecase.feedback

import com.antcashmanager.domain.repository.FeedbackRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals

class SendFeedbackEmailUseCaseTest : BaseUseCaseTest() {
    private val feedbackRepository: FeedbackRepository = mockk()

    @Test
    fun sendFeedbackEmail_shouldReturnRepositoryResult_whenSent() = runUnitTest {
        coEvery { feedbackRepository.sendFeedbackEmail("body") } returns true

        val sent = SendFeedbackEmailUseCase(feedbackRepository, testDispatcher)
            .invoke(SendFeedbackEmailUseCase.Params(emailBody = "body"))
            .getOrThrow()

        assertEquals(true, sent)
        coVerify(exactly = 1) { feedbackRepository.sendFeedbackEmail("body") }
    }
}
