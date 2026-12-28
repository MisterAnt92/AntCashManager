package com.antcashmanager.android.domain.usecase.profile

import com.antcashmanager.android.util.ProfilePhotoStorage
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Cancella la foto salvata di un profilo. */
class DeleteProfilePhotoUseCase(
    private val profilePhotoStorage: ProfilePhotoStorage,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<Long, Unit>(dispatcher) {
    override suspend fun execute(params: Long): Unit = profilePhotoStorage.deletePhoto(params)
}
