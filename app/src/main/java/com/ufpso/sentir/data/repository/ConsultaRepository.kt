package com.ufpso.sentir.data.repository

import com.ufpso.sentir.data.remote.ApiService
import com.ufpso.sentir.data.remote.ApiUtils.safeCall
import com.ufpso.sentir.data.remote.EmergenciaDto
import com.ufpso.sentir.data.remote.PersonaPageDto
import kotlinx.serialization.json.JsonObject

/**
 * DAO de las vistas de lectura del gateway (pantallas de consulta).
 */
class ConsultaRepository(private val api: ApiService) {

    /**
     * GET /consulta/personas — personas publicadas.
     * [status] = "en_busqueda" | "localizada"; [query] nombre o documento.
     */
    suspend fun personas(
        status: String? = null,
        query: String? = null,
        page: Int? = null,
        size: Int? = null
    ): Result<PersonaPageDto> =
        safeCall { api.consultaPersonas(status, query, page, size) }

    /** GET /consulta/emergencias — vigentes (activas o controladas). */
    suspend fun emergencias(): Result<List<EmergenciaDto>> =
        safeCall { api.consultaEmergencias() }

    /** GET /consulta/inicio — totales y reportes recientes. */
    suspend fun inicio(): Result<JsonObject> = safeCall { api.consultaInicio() }

    /** GET /consulta/estado-servicios — estado de los Circuit Breakers. */
    suspend fun estadoServicios(): Result<List<JsonObject>> =
        safeCall { api.estadoServicios() }
}
