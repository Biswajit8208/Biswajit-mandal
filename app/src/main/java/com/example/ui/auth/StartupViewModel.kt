package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.UserPreferencesManager
import com.example.data.local.db.AppDatabase
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.repository.WorkerProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface StartupState {
    object Loading : StartupState
    object RegistrationRequired : StartupState
    data class BiometricPromptRequired(val profile: WorkerProfileEntity) : StartupState
    data class BiometricSetupRequired(val profile: WorkerProfileEntity) : StartupState
    data class Authenticated(val profile: WorkerProfileEntity) : StartupState
}

class StartupViewModel(
    private val profileRepository: WorkerProfileRepository,
    private val prefsManager: UserPreferencesManager,
    private val appDatabase: AppDatabase
) : ViewModel() {

    private val _startupState = MutableStateFlow<StartupState>(StartupState.Loading)
    val startupState: StateFlow<StartupState> = _startupState.asStateFlow()

    init {
        checkInitialStartupState()
    }

    fun checkInitialStartupState() {
        viewModelScope.launch {
            _startupState.value = StartupState.Loading
            val prefs = prefsManager.userPreferencesFlow.first()
            val savedProfile = profileRepository.getProfileSync()

            if (!prefs.isRegistered || savedProfile == null) {
                _startupState.value = StartupState.RegistrationRequired
            } else {
                if (savedProfile.biometricEnabled || prefs.biometricEnabled) {
                    _startupState.value = StartupState.BiometricPromptRequired(savedProfile)
                } else {
                    _startupState.value = StartupState.Authenticated(savedProfile)
                }
            }
        }
    }

    fun onRegistrationComplete(profile: WorkerProfileEntity) {
        viewModelScope.launch {
            profileRepository.saveProfile(profile)
            _startupState.value = StartupState.BiometricSetupRequired(profile)
        }
    }

    fun onBiometricSetupDecision(enableBiometric: Boolean, profile: WorkerProfileEntity) {
        viewModelScope.launch {
            val updated = profile.copy(biometricEnabled = enableBiometric)
            profileRepository.saveProfile(updated)
            _startupState.value = StartupState.Authenticated(updated)
        }
    }

    fun onBiometricAuthenticationSuccess(profile: WorkerProfileEntity) {
        viewModelScope.launch {
            prefsManager.updateLastLogin()
            _startupState.value = StartupState.Authenticated(profile)
        }
    }

    fun deleteAccountAndReset() {
        viewModelScope.launch {
            profileRepository.deleteAccountAndClearAll(appDatabase)
            _startupState.value = StartupState.RegistrationRequired
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            profileRepository.setLanguage(language)
        }
    }
}

class StartupViewModelFactory(
    private val profileRepository: WorkerProfileRepository,
    private val prefsManager: UserPreferencesManager,
    private val appDatabase: AppDatabase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StartupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StartupViewModel(profileRepository, prefsManager, appDatabase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
