package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sanjeev_tv_session")

class SessionPreferences(private val context: Context) {
    private val currentUserIdKey = stringPreferencesKey("current_user_id")

    val currentUserIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[currentUserIdKey]?.takeIf { it.isNotBlank() }
    }

    suspend fun setCurrentUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(currentUserIdKey)
            } else {
                prefs[currentUserIdKey] = userId
            }
        }
    }
}
