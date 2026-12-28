package com.antcashmanager.domain.usecase.profile

import com.antcashmanager.domain.exception.ProfileException
import com.antcashmanager.domain.manager.ProfileManager
import com.antcashmanager.domain.model.Profile
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.ProfileRepository
import com.antcashmanager.domain.repository.TransactionRepository
import com.antcashmanager.testutil.BaseUseCaseTest
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.Ordering
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfileUseCasesTest : BaseUseCaseTest() {
    private val profileRepository: ProfileRepository = mockk()
    private val categoryRepository: CategoryRepository = mockk()
    private val transactionRepository: TransactionRepository = mockk()
    private val profileManager: ProfileManager = mockk()

    private val profile = Profile(id = 5L, name = "Work", uuid = "uuid-5")

    @Test
    fun getProfiles_shouldEmitAllProfiles_whenRepositoryHasProfiles() = runUnitTest {
        every { profileRepository.getAllProfiles() } returns flowOf(listOf(profile))

        val emitted = GetProfilesUseCase(profileRepository, testDispatcher).invoke().first().getOrThrow()

        assertEquals(listOf(profile), emitted)
    }

    @Test
    fun getProfileById_shouldReturnProfile_whenRepositoryFindsIt() = runUnitTest {
        coEvery { profileRepository.getProfileById(5L) } returns profile

        val result = GetProfileByIdUseCase(profileRepository, testDispatcher).invoke(5L).getOrThrow()

        assertEquals(profile, result)
    }

    @Test
    fun getActiveProfile_shouldReturnNull_whenNoProfileIsActive() = runUnitTest {
        coEvery { profileRepository.getActiveProfile() } returns null

        val result = GetActiveProfileUseCase(profileRepository, testDispatcher).invoke().getOrThrow()

        assertNull(result)
    }

    @Test
    fun updateProfile_shouldPersistProfile_whenCalled() = runUnitTest {
        coEvery { profileRepository.updateProfile(profile) } just Runs

        UpdateProfileUseCase(profileRepository, testDispatcher).invoke(profile).getOrThrow()

        coVerify(exactly = 1) { profileRepository.updateProfile(profile) }
    }

    @Test
    fun createProfile_shouldInsertProfileAndSeedCategories_whenCalled() = runUnitTest {
        coEvery { profileRepository.insertProfile(any()) } returns 7L
        coEvery { categoryRepository.seedDefaultCategoriesForProfile(7L) } just Runs

        val id = CreateProfileUseCase(profileRepository, categoryRepository, testDispatcher)
            .invoke(CreateProfileParams(name = "Home"))
            .getOrThrow()

        assertEquals(7L, id)
        coVerify(exactly = 1) { profileRepository.insertProfile(match { it.name == "Home" }) }
        coVerify(exactly = 1) { categoryRepository.seedDefaultCategoriesForProfile(targetProfileId = 7L) }
    }

    @Test
    fun deleteProfile_shouldFail_whenProfileIsDefault() = runUnitTest {
        val defaultProfile = profile.copy(id = 1L)

        val result = DeleteProfileUseCase(
            profileRepository, transactionRepository, categoryRepository, profileManager, testDispatcher,
        ).invoke(defaultProfile)

        assertIs<ProfileException.CannotDeleteDefault>(result.exceptionOrNull())
    }

    @Test
    fun deleteProfile_shouldFail_whenProfileIsActive() = runUnitTest {
        every { profileManager.getActiveProfileIdSync() } returns profile.id

        val result = DeleteProfileUseCase(
            profileRepository, transactionRepository, categoryRepository, profileManager, testDispatcher,
        ).invoke(profile)

        assertIs<ProfileException.CannotDeleteActive>(result.exceptionOrNull())
        coVerify(exactly = 0) { profileRepository.deleteProfile(any()) }
    }

    @Test
    fun deleteProfile_shouldRemoveDataThenProfile_whenProfileIsInactive() = runUnitTest {
        every { profileManager.getActiveProfileIdSync() } returns 1L
        coEvery { transactionRepository.deleteAllTransactionsForProfile(5L) } just Runs
        coEvery { categoryRepository.deleteAllCategoriesForProfile(5L) } just Runs
        coEvery { profileRepository.deleteProfile(profile) } just Runs

        val result = DeleteProfileUseCase(
            profileRepository, transactionRepository, categoryRepository, profileManager, testDispatcher,
        ).invoke(profile)

        assertTrue(result.isSuccess)
        coVerify(ordering = Ordering.ORDERED) {
            transactionRepository.deleteAllTransactionsForProfile(5L)
            categoryRepository.deleteAllCategoriesForProfile(5L)
            profileRepository.deleteProfile(profile)
        }
    }

    @Test
    fun switchProfile_shouldDelegateToProfileManager_whenCalled() = runUnitTest {
        coEvery { profileManager.switchProfile(3L) } just Runs

        SwitchProfileUseCase(profileManager, testDispatcher).invoke(3L).getOrThrow()

        coVerify(exactly = 1) { profileManager.switchProfile(3L) }
    }
}
