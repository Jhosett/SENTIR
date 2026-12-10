package com.ufpso.sentir.data

import android.content.Context
import com.ufpso.sentir.data.repository.CatalogRepository
import com.ufpso.sentir.data.repository.ConsultaRepository
import com.ufpso.sentir.data.repository.EmergencyRepository
import com.ufpso.sentir.data.repository.PersonRepository
import com.ufpso.sentir.data.repository.UserRepository
import com.ufpso.sentir.data.remote.ApiClient
import com.ufpso.sentir.data.remote.TokenStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Fachada de la capa de datos de SENTIR.
 *
 * Inicializar una vez en `MainActivity.onCreate`:
 * ```
 * SentirApi.init(applicationContext)
 * ```
 * Después, desde cualquier ViewModel o pantalla:
 * ```
 * SentirApi.auth.login(correo, clave)
 * SentirApi.persons.myReports()
 * SentirApi.emergencies.create(request)
 * SentirApi.consulta.personas(estado = "en_busqueda")
 * SentirApi.catalogs.getCatalogos()
 * ```
 */
object SentirApi {

    lateinit var tokenStore: TokenStore
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val auth: AuthRepository by lazy { AuthRepository(ApiClient.apiService, tokenStore) }
    val users: UserRepository by lazy { UserRepository(ApiClient.apiService) }
    val persons: PersonRepository by lazy { PersonRepository(ApiClient.apiService) }
    val emergencies: EmergencyRepository by lazy { EmergencyRepository(ApiClient.apiService) }
    val consulta: ConsultaRepository by lazy { ConsultaRepository(ApiClient.apiService) }
    val catalogs: CatalogRepository by lazy { CatalogRepository(ApiClient.apiService) }

    fun init(context: Context) {
        tokenStore = TokenStore(context.applicationContext)
        // Carga el token persistido en la caché en memoria que usa el interceptor.
        scope.launch { runCatching { tokenStore.get() } }
        // Si el backend responde 401, la sesión se descarta automáticamente.
        com.ufpso.sentir.data.remote.ApiUtils.onUnauthorized = {
            scope.launch { runCatching { tokenStore.clear() } }
        }
    }
}
