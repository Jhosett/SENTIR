package com.ufpso.sentir.data.remote

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("sentir_session")

class TokenStore(private val context: Context) {
    private val key = stringPreferencesKey("token")

    suspend fun save(token: String) = context.dataStore.edit { it[key] = token }
    suspend fun clear() = context.dataStore.edit { it.remove(key) }
    suspend fun get(): String? = context.dataStore.data.map { it[key] }.first()
}