package com.ufpso.sentir.data.repository

import com.ufpso.sentir.data.remote.ApiService
import com.ufpso.sentir.data.remote.ApiUtils.safeCall
import com.ufpso.sentir.data.remote.EmergenciaDto
import com.ufpso.sentir.data.remote.EmergenciaEstadoRequest
import com.ufpso.sentir.data.remote.EmergenciaNuevaRequest
import com.ufpso.sentir.data.remote.VictimaDto
import com.ufpso.sentir.data.remote.VictimasRequest

/**
 * DAO de emergencias: reporte, bandeja, detalle, ciclo de vida y víctimas.
 * Estados: reportada → activa | descartada; activa → controlada; controlada → cerrada.
 */
class EmergencyRepository(private val api: ApiService) {

    /**
     * POST /emergencias — reportar emergencia. Un ciudadano la crea como
     * "reportada"; un organismo como "activa". [idempotencyKey] evita duplicados.
     */
    suspend fun create(
        request: EmergenciaNuevaRequest,
        idempotencyKey: String? = null
    ): Result<EmergenciaDto> =
        safeCall { api.createEmergencia(idempotencyKey, request) }

    /** GET /emergencias/pendientes — requiere organismo. */
    suspend fun pending(): Result<List<EmergenciaDto>> =
        safeCall { api.pendingEmergencias() }

    /** GET /emergencias/{id} */
    suspend fun getDetail(emergencyId: Long): Result<EmergenciaDto> =
        safeCall { api.getEmergencia(emergencyId) }

    /** DELETE /emergencias/{id} — requiere administrador. */
    suspend fun delete(emergencyId: Long): Result<Unit> =
        safeCall { api.deleteEmergencia(emergencyId) }

    /** PUT /emergencias/{id}/estado — requiere organismo. */
    suspend fun setStatus(emergencyId: Long, status: String): Result<EmergenciaDto> =
        safeCall { api.setEmergenciaStatus(emergencyId, EmergenciaEstadoRequest(status)) }

    /** PUT /emergencias/{id}/victimas — actualizar conteo, requiere organismo. */
    suspend fun updateVictims(
        emergencyId: Long,
        victims: List<VictimaDto>
    ): Result<EmergenciaDto> =
        safeCall { api.updateEmergenciaVictims(emergencyId, VictimasRequest(victims)) }
}
