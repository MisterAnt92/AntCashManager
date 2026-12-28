package com.antcashmanager.domain.usecase.profile

import com.antcashmanager.domain.model.Profile
import com.antcashmanager.domain.repository.CategoryRepository
import com.antcashmanager.domain.repository.ProfileRepository
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Creates a new profile and seeds it with all default categories.
 *
 * Returns the new profile's id.
 */
public class CreateProfileUseCase(
    private val profileRepository: ProfileRepository,
    private val categoryRepository: CategoryRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<CreateProfileParams, Long>(dispatcher) {

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun execute(params: CreateProfileParams): Long {
        val uuid = Uuid.random().toString()
        val newId = profileRepository.insertProfile(
            Profile(
                name = params.name,
                uuid = uuid,
                colorArgb = params.colorArgb,
                avatarEmoji = params.avatarEmoji,
                shareTransactions = params.shareTransactions,
            ),
        )
        categoryRepository.seedDefaultCategoriesForProfile(targetProfileId = newId)
        return newId
    }
}
