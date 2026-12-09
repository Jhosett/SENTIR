package com.ufpso.sentir.data.remote

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore("sentir_session")

/**
 * Persiste el JWT en DataStore y mantiene una copia en memoria
 * ([cachedToken]) para que el [AuthInterceptor] pueda leerlo de forma
 * síncrona en cada petición.
 */
class TokenStore(private val context: Context) {
    private val key = stringPreferencesKey("token")

    suspend fun save(token: String) {
        context.dataStore.edit { it[key] = token }
        cachedToken = token
    }

    suspend fun clear() {
        context.dataStore.edit { it.remove(key) }
        cachedToken = null
    }

    /** Lee el token persistido (y refresca la caché en memoria). */
    suspend fun get(): String? =
        context.dataStore.data.map { it[key] }.first().also { cachedToken = it }

    companion object {
        @Volatile
        var cachedToken: String? = null
            private set
    }
}
