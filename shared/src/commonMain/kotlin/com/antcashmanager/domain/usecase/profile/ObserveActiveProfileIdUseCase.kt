package com.antcashmanager.domain.usecase.profile

import com.antcashmanager.domain.manager.ProfileManager
import com.antcashmanager.domain.usecase.base.NoParamsObservableUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

/** Observes the id of the active profile as a reactive Flow, updated on every profile switch. */
public class ObserveActiveProfileIdUseCase(
    private val profileManager: ProfileManager,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsObservableUseCase<Long>(dispatcher) {
    override fun execute(params: Unit): Flow<Long> = profileManager.activeProfileId
}
