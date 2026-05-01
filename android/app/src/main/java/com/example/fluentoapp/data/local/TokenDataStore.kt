package com.example.fluentoapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property — app-level single instance
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fluento_prefs")

class TokenDataStore(private val context: Context) {

    companion object {
        private val TOKEN_KEY     = stringPreferencesKey("auth_token")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_ID_KEY   = stringPreferencesKey("user_id")
    }

    // Token save karo
    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    // User info save karo
    suspend fun saveUserInfo(userId: String, userName: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_ID_KEY]   = userId
            prefs[USER_NAME_KEY] = userName
        }
    }

    // Token read karo (Flow — reactive)
    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    val userNameFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_NAME_KEY]
    }

    // Logout — sab clear karo
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}