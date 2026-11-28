package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "ff_arena_session")

class SessionManager(private val context: Context) {

    private object Keys {
        val LOGGED_IN_PHONE = stringPreferencesKey("logged_in_phone")
        val ADMIN_UNLOCKED = booleanPreferencesKey("admin_unlocked")
    }

    val loggedInPhone: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_PHONE]
    }

    val isAdminUnlocked: Flow<Boolean> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_UNLOCKED] ?: false
    }

    suspend fun saveLogin(phone: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN_PHONE] = phone
        }
    }

    suspend fun setAdminUnlocked(unlocked: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ADMIN_UNLOCKED] = unlocked
        }
    }

    suspend fun logout() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(Keys.LOGGED_IN_PHONE)
            prefs[Keys.ADMIN_UNLOCKED] = false
        }
    }
}
