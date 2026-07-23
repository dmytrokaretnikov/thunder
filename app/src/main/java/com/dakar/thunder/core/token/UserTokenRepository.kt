package com.dakar.thunder.core.token

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * Stubbed per-install user token. Generated once on first read and persisted in DataStore.
 */
class UserTokenRepository(private val dataStore: DataStore<Preferences>) {
    private val mutex = Mutex()

    suspend fun getToken(): String {
        readToken()?.let { return it }
        return mutex.withLock {
            readToken() ?: UUID.randomUUID().toString().also { newToken ->
                dataStore.edit { prefs -> prefs[TOKEN_KEY] = newToken }
            }
        }
    }

    private suspend fun readToken(): String? =
        dataStore.data.map { prefs -> prefs[TOKEN_KEY] }.first()

    private companion object {
        val TOKEN_KEY = stringPreferencesKey("user_token")
    }
}
