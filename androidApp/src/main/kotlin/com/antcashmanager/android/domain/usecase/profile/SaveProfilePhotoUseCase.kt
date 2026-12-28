package com.antcashmanager.android.domain.usecase.profile

import android.net.Uri
import com.antcashmanager.android.util.ProfilePhotoStorage
import com.antcashmanager.domain.usecase.base.UseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Salva la foto di un profilo e restituisce il percorso persistito. */
class SaveProfilePhotoUseCase(
    private val profilePhotoStorage: ProfilePhotoStorage,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : UseCase<SaveProfilePhotoUseCase.Params, String>(dispatcher) {
    /** Parametri: id del profilo e URI della foto sorgente. */
    data class Params(
        val profileId: Long,
        val photoUri: Uri,
    )

    override suspend fun execute(params: Params): String = profilePhotoStorage.savePhoto(params.profileId, params.photoUri)
}
