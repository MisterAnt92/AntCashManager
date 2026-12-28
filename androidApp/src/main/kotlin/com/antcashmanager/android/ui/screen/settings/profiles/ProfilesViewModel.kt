package com.antcashmanager.android.ui.screen.settings.profiles

import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.antcashmanager.android.analytics.tracker.ProfileTracker
import com.antcashmanager.android.ui.base.AndroidBaseViewModel
import com.antcashmanager.android.domain.usecase.profile.DeleteProfilePhotoUseCase
import com.antcashmanager.android.domain.usecase.profile.SaveProfilePhotoUseCase
import com.antcashmanager.domain.model.Profile
import com.antcashmanager.domain.usecase.profile.CreateProfileParams
import com.antcashmanager.domain.usecase.profile.CreateProfileUseCase
import com.antcashmanager.domain.usecase.profile.DeleteProfileUseCase
import com.antcashmanager.domain.usecase.profile.GetProfileByIdUseCase
import com.antcashmanager.domain.usecase.profile.GetProfilesUseCase
import com.antcashmanager.domain.usecase.profile.ObserveActiveProfileIdUseCase
import com.antcashmanager.domain.usecase.profile.SwitchProfileUseCase
import com.antcashmanager.domain.usecase.profile.UpdateProfileUseCase
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfilesViewModel(
    private val getProfilesUseCase: GetProfilesUseCase,
    private val createProfileUseCase: CreateProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val deleteProfileUseCase: DeleteProfileUseCase,
    private val switchProfileUseCase: SwitchProfileUseCase,
    private val getProfileByIdUseCase: GetProfileByIdUseCase,
    private val observeActiveProfileIdUseCase: ObserveActiveProfileIdUseCase,
    private val saveProfilePhotoUseCase: SaveProfilePhotoUseCase,
    private val deleteProfilePhotoUseCase: DeleteProfilePhotoUseCase,
    private val profileTracker: ProfileTracker,
) : AndroidBaseViewModel<ProfilesEvent, ProfilesState>(ProfilesState()) {

    init {
        combine(
            getProfilesUseCase(),
            observeActiveProfileIdUseCase(),
        ) { profilesResult, activeIdResult ->
            profilesResult.getOrNull()?.let { profiles ->
                _state.update { current ->
                    current.copy(
                        profiles = profiles,
                        activeProfileId = activeIdResult.getOrNull() ?: current.activeProfileId,
                        isLoading = false,
                        showEditDialog = current.showEditDialog?.let { editing ->
                            profiles.find { it.id == editing.id } ?: editing
                        },
                    )
                }
            } ?: _state.update { it.copy(isLoading = false) }
        }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: ProfilesEvent) {
        when (event) {
            is ProfilesEvent.SwitchProfile -> requestSwitch(event.profile)
            is ProfilesEvent.ConfirmSwitch -> confirmSwitch()
            is ProfilesEvent.DismissSwitch -> dismissSwitch()
            is ProfilesEvent.DeleteProfile -> requestDelete(event.profile)
            is ProfilesEvent.ConfirmDelete -> confirmDelete()
            is ProfilesEvent.DismissDelete -> dismissDelete()
            is ProfilesEvent.ShowCreateDialog -> _state.update { it.copy(showCreateDialog = true) }
            is ProfilesEvent.DismissCreateDialog -> _state.update { it.copy(showCreateDialog = false) }
            is ProfilesEvent.CreateProfile -> createProfile(
                event.name,
                event.colorArgb,
                event.avatarEmoji,
                event.photoUri,
                event.shareTransactions,
            )

            is ProfilesEvent.UpdateProfile -> updateProfile(event.profile, event.newPhotoUri, event.clearPhoto)
            is ProfilesEvent.ShowEditDialog -> _state.update { it.copy(showEditDialog = event.profile) }
            is ProfilesEvent.DismissEditDialog -> _state.update { it.copy(showEditDialog = null) }
            is ProfilesEvent.ToggleShareTransactions -> toggleShareTransactions(event.profile, event.enabled)
            is ProfilesEvent.DismissError -> _state.update { it.copy(errorMessage = null) }
        }
    }

    private fun requestSwitch(profile: Profile) {
        if (profile.id == _state.value.activeProfileId) return
        _state.update { it.copy(showSwitchConfirmation = profile) }
    }

    private fun confirmSwitch() {
        val target = _state.value.showSwitchConfirmation ?: return
        val profileCount = _state.value.profiles.size
        _state.update { it.copy(showSwitchConfirmation = null, isLoading = true) }
        viewModelScope.launch {
            switchProfileUseCase(target.id).handleError { err ->
                _state.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
            profileTracker.trackProfileSwitched(profileCount)
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun dismissSwitch() {
        _state.update { it.copy(showSwitchConfirmation = null) }
    }

    private fun requestDelete(profile: Profile) {
        _state.update { it.copy(showDeleteConfirmation = profile) }
    }

    private fun confirmDelete() {
        val target = _state.value.showDeleteConfirmation ?: return
        val remainingCount = (_state.value.profiles.size - 1).coerceAtLeast(0)
        _state.update { it.copy(showDeleteConfirmation = null, isLoading = true) }
        viewModelScope.launch {
            deleteProfileUseCase(target).handleError { err ->
                _state.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
            profileTracker.trackProfileDeleted(remainingCount)
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun dismissDelete() {
        _state.update { it.copy(showDeleteConfirmation = null) }
    }

    private fun createProfile(name: String, colorArgb: Long, avatarEmoji: String, photoUri: Uri?, shareTransactions: Boolean = true) {
        _state.update { it.copy(showCreateDialog = false, isLoading = true) }
        viewModelScope.launch {
            if (shareTransactions) {
                val activeProfile = _state.value.profiles.find { it.id == _state.value.activeProfileId }
                if (activeProfile != null && !activeProfile.shareTransactions) {
                    updateProfileUseCase(activeProfile.copy(shareTransactions = true)).handleError { err ->
                        logWarn("Failed to enable shareTransactions on active profile: ${err.message}")
                    }
                }
            }
            val newId = createProfileUseCase(CreateProfileParams(name, colorArgb, avatarEmoji, shareTransactions = shareTransactions)).handleError { err ->
                _state.update { it.copy(isLoading = false, errorMessage = err.message) }
            } ?: run {
                _state.update { it.copy(isLoading = false) }
                return@launch
            }
            if (photoUri != null) {
                val path = try {
                    saveProfilePhotoUseCase(SaveProfilePhotoUseCase.Params(newId, photoUri)).getOrThrow()
                } catch (e: Exception) {
                    logWarn("Failed to save profile photo: ${e.message}")
                    null
                }
                if (path != null) {
                    // Legge il profilo dal DB (già committato da createProfileUseCase) per evitare
                    // la race condition con lo StateFlow che potrebbe non aver emesso il nuovo profilo ancora.
                    val newProfile = getProfileByIdUseCase(newId).getOrNull()
                    if (newProfile != null) {
                        updateProfileUseCase(newProfile.copy(photoPath = path)).handleError { err ->
                            logWarn("Failed to persist photo path: ${err.message}")
                        }
                    } else {
                        logWarn("Profile $newId not found after creation, photo path lost")
                    }
                }
            }
            profileTracker.trackProfileCreated(hasPhoto = photoUri != null, shareTransactions = shareTransactions)
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun toggleShareTransactions(profile: Profile, enabled: Boolean) {
        _state.update { current ->
            current.copy(
                showEditDialog = current.showEditDialog
                    ?.takeIf { it.id == profile.id }
                    ?.copy(shareTransactions = enabled)
                    ?: current.showEditDialog,
            )
        }
        viewModelScope.launch {
            val result = updateProfileUseCase(profile.copy(shareTransactions = enabled))
            result.handleError { err ->
                _state.update { current ->
                    current.copy(
                        showEditDialog = current.showEditDialog
                            ?.takeIf { it.id == profile.id }
                            ?.copy(shareTransactions = !enabled)
                            ?: current.showEditDialog,
                        errorMessage = err.message,
                    )
                }
            }
            if (result.isSuccess) profileTracker.trackShareTransactionsToggled(enabled)
        }
    }

    private fun updateProfile(profile: Profile, newPhotoUri: Uri?, clearPhoto: Boolean) {
        val originalProfile = _state.value.profiles.find { it.id == profile.id }
        viewModelScope.launch {
            val photoPath = when {
                newPhotoUri != null -> try {
                    saveProfilePhotoUseCase(SaveProfilePhotoUseCase.Params(profile.id, newPhotoUri)).getOrThrow()
                } catch (e: Exception) {
                    logWarn("Failed to save profile photo: ${e.message}")
                    profile.photoPath
                }
                // User switched to emoji: rimuovi la foto salvata
                clearPhoto -> {
                    if (profile.photoPath != null) deleteProfilePhotoUseCase(profile.id).getOrThrow()
                    null
                }
                else -> profile.photoPath
            }
            val result = updateProfileUseCase(profile.copy(photoPath = photoPath))
            result.handleError { err ->
                _state.update { it.copy(errorMessage = err.message) }
            }
            if (result.isSuccess) {
                profileTracker.trackProfileUpdated(
                    photoChanged = newPhotoUri != null || clearPhoto,
                    shareTransactionsChanged = originalProfile?.shareTransactions != profile.shareTransactions,
                )
            }
        }
    }
}
