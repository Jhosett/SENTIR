package com.ufpso.sentir.data.repository

import com.ufpso.sentir.data.remote.ApiService
import com.ufpso.sentir.data.remote.ApiUtils.safeCall
import com.ufpso.sentir.data.remote.FotoRequest
import com.ufpso.sentir.data.remote.PersonaCreadaDto
import com.ufpso.sentir.data.remote.PersonaDetalleDto
import com.ufpso.sentir.data.remote.PersonaEstadoRequest
import com.ufpso.sentir.data.remote.PersonaNuevaRequest
import com.ufpso.sentir.data.remote.PersonaResumenDto
import com.ufpso.sentir.data.remote.PersonaUpdateRequest
import com.ufpso.sentir.data.remote.SeguimientoRequest
import com.ufpso.sentir.data.remote.ValidacionRequest
import kotlinx.serialization.json.JsonObject

/**
 * DAO de reportes de personas desaparecidas:
 * creación, consulta, corrección, fotos, seguimiento, validación y estado.
 */
class PersonRepository(private val api: ApiService) {

    /**
     * POST /personas — crea el reporte (queda "pendiente_validacion").
     * [idempotencyKey] (UUID por formulario) evita duplicados al reintentar.
     */
    suspend fun create(
        request: PersonaNuevaRequest,
        idempotencyKey: String? = null
    ): Result<PersonaCreadaDto> =
        safeCall { api.createPersona(idempotencyKey, request) }

    /** GET /personas/mis-reportes */
    suspend fun myReports(): Result<List<PersonaResumenDto>> =
        safeCall { api.myPersonReports() }

    /** GET /personas/pendientes — requiere organismo. */
    suspend fun pendingValidation(): Result<List<PersonaResumenDto>> =
        safeCall { api.pendingPersonReports() }

    /** GET /personas/{id} */
    suspend fun getDetail(reportId: Long): Result<PersonaDetalleDto> =
        safeCall { api.getPersona(reportId) }

    /** PUT /personas/{id} — dueño (si pendiente) u organismo. */
    suspend fun update(reportId: Long, request: PersonaUpdateRequest): Result<PersonaResumenDto> =
        safeCall { api.updatePersona(reportId, request) }

    /** DELETE /personas/{id} — dueño (si pendiente) o administrador. */
    suspend fun delete(reportId: Long): Result<Unit> =
        safeCall { api.deletePersona(reportId) }

    /** POST /personas/{id}/fotos — agregar foto por URL (máx. 3). */
    suspend fun addPhoto(reportId: Long, url: String): Result<JsonObject> =
        safeCall { api.addPersonaPhoto(reportId, FotoRequest(url)) }

    /** POST /personas/{id}/seguimiento */
    suspend fun addTrackingNote(reportId: Long, note: String): Result<JsonObject> =
        safeCall { api.addPersonaTracking(reportId, SeguimientoRequest(note)) }

    /**
     * PUT /personas/{id}/validacion — [decision] = "aprobar" | "rechazar".
     * Requiere organismo.
     */
    suspend fun validate(
        reportId: Long,
        decision: String,
        reason: String? = null
    ): Result<JsonObject> =
        safeCall { api.validatePersona(reportId, ValidacionRequest(decision, reason)) }

    /**
     * PUT /personas/{id}/estado — marcar como localizada ("localizada").
     * Requiere organismo.
     */
    suspend fun setSearchStatus(
        reportId: Long,
        status: String,
        locatedAt: String? = null,
        note: String? = null
    ): Result<JsonObject> =
        safeCall { api.setPersonaStatus(reportId, PersonaEstadoRequest(status, locatedAt, note)) }
}
