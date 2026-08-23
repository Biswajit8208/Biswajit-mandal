package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "worker_sinu_user_prefs")

data class UserPreferences(
    val isRegistered: Boolean = false,
    val biometricEnabled: Boolean = false,
    val userId: String = "",
    val userName: String = "",
    val preferredLanguage: String = "Hindi",
    val lastLoginTimestamp: Long = 0L
)

class UserPreferencesManager(private val context: Context) {

    private object PreferencesKeys {
        val IS_REGISTERED = booleanPreferencesKey("is_registered")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val LAST_LOGIN_TIMESTAMP = longPreferencesKey("last_login_timestamp")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.userDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserPreferences(
                isRegistered = preferences[PreferencesKeys.IS_REGISTERED] ?: false,
                biometricEnabled = preferences[PreferencesKeys.BIOMETRIC_ENABLED] ?: false,
                userId = preferences[PreferencesKeys.USER_ID] ?: "",
                userName = preferences[PreferencesKeys.USER_NAME] ?: "",
                preferredLanguage = preferences[PreferencesKeys.PREFERRED_LANGUAGE] ?: "Hindi",
                lastLoginTimestamp = preferences[PreferencesKeys.LAST_LOGIN_TIMESTAMP] ?: 0L
            )
        }

    suspend fun saveRegistrationState(
        isRegistered: Boolean,
        userId: String,
        userName: String,
        preferredLanguage: String,
        biometricEnabled: Boolean = false
    ) {
        context.userDataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_REGISTERED] = isRegistered
            preferences[PreferencesKeys.USER_ID] = userId
            preferences[PreferencesKeys.USER_NAME] = userName
            preferences[PreferencesKeys.PREFERRED_LANGUAGE] = preferredLanguage
            preferences[PreferencesKeys.BIOMETRIC_ENABLED] = biometricEnabled
            preferences[PreferencesKeys.LAST_LOGIN_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.userDataStore.edit { preferences ->
            preferences[PreferencesKeys.BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun setLanguage(language: String) {
        context.userDataStore.edit { preferences ->
            preferences[PreferencesKeys.PREFERRED_LANGUAGE] = language
        }
    }

    suspend fun updateLastLogin() {
        context.userDataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_LOGIN_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun clearAllData() {
        context.userDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
