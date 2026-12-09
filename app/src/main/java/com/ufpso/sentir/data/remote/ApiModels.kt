package com.ufpso.sentir.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/* =============================  USUARIOS / AUTH  ============================= */

@Serializable
data class LoginRequest(
    @SerialName("correo") val email: String,
    @SerialName("clave") val password: String
)

@Serializable
data class RegisterRequest(
    @SerialName("nombres") val firstNames: String,
    @SerialName("apellidos") val lastNames: String,
    @SerialName("telefono") val phone: String,
    @SerialName("correo") val email: String,
    @SerialName("clave") val password: String,
    @SerialName("acepta_tratamiento_datos")
    val acceptsDataProcessing: Boolean
)

@Serializable
data class UserDto(
    @SerialName("id_usuario") val id: Long? = null,
    @SerialName("nombres") val firstNames: String? = null,
    @SerialName("apellidos") val lastNames: String? = null,
    @SerialName("telefono") val phone: String? = null,
    @SerialName("correo") val email: String? = null,
    @SerialName("rol") val role: String? = null,
    @SerialName("organismo") val organization: String? = null,
    @SerialName("estado") val status: String? = null,
    @SerialName("acepta_tratamiento_datos")
    val acceptsDataProcessing: Boolean? = null,
    @SerialName("fecha_registro") val registeredAt: String? = null
)

@Serializable
data class LoginResponse(
    val token: String? = null,
    @SerialName("tipo") val tokenType: String? = null,
    @SerialName("expira_en") val expiresIn: String? = null,
    @SerialName("usuario") val user: UserDto? = null
)

/** PUT /usuarios/me — actualización parcial del propio perfil. */
@Serializable
data class UpdateProfileRequest(
    @SerialName("nombres") val firstNames: String? = null,
    @SerialName("apellidos") val lastNames: String? = null,
    @SerialName("telefono") val phone: String? = null
)

/** GET /usuarios — página de usuarios. */
@Serializable
data class UserPageDto(
    val items: List<UserDto> = emptyList(),
    val page: Int? = null,
    val size: Int? = null,
    val total: Int? = null
)

/** POST /organismos — crear cuenta de organismo (admin). */
@Serializable
data class OrganismoRequest(
    @SerialName("nombres") val firstNames: String,
    @SerialName("apellidos") val lastNames: String,
    @SerialName("telefono") val phone: String,
    @SerialName("correo") val email: String,
    @SerialName("clave") val password: String,
    @SerialName("organismo") val organization: String
)

/** PUT /usuarios/{id}/estado — bloquear / reactivar. */
@Serializable
data class UserStatusRequest(@SerialName("estado") val status: String)

/* =============================  PERSONAS DESAPARECIDAS  ============================= */

@Serializable
data class ContactoDto(
    @SerialName("nombre") val name: String? = null,
    @SerialName("telefono") val phone: String? = null
)

/** POST /personas */
@Serializable
data class PersonaNuevaRequest(
    @SerialName("nombre") val name: String,
    @SerialName("edad") val age: Int,
    @SerialName("documento") val document: String? = null,
    @SerialName("zona_barrio") val zone: String,
    @SerialName("fecha_ultimo_avistamiento") val lastSeenDate: String,
    @SerialName("hora_ultimo_avistamiento") val lastSeenTime: String,
    @SerialName("descripcion") val description: String,
    @SerialName("contacto") val contact: ContactoDto? = null
)

/** PUT /personas/{id} — corrección parcial de datos. */
@Serializable
data class PersonaUpdateRequest(
    @SerialName("nombre") val name: String? = null,
    @SerialName("edad") val age: Int? = null,
    @SerialName("documento") val document: String? = null,
    @SerialName("zona_barrio") val zone: String? = null,
    @SerialName("fecha_ultimo_avistamiento") val lastSeenDate: String? = null,
    @SerialName("hora_ultimo_avistamiento") val lastSeenTime: String? = null,
    @SerialName("descripcion") val description: String? = null,
    @SerialName("contacto") val contact: ContactoDto? = null
)

@Serializable
data class UbicacionPersonaDto(
    @SerialName("tipo") val type: String? = null,
    @SerialName("zona_barrio") val zone: String? = null,
    @SerialName("lugar") val place: String? = null
)

@Serializable
data class PersonaResumenDto(
    @SerialName("id_reporte") val id: Long? = null,
    @SerialName("codigo") val code: String? = null,
    @SerialName("nombre") val name: String? = null,
    @SerialName("edad") val age: Int? = null,
    @SerialName("documento") val document: String? = null,
    @SerialName("estado_busqueda") val searchStatus: String? = null,
    @SerialName("ultimo_avistamiento") val lastSeen: String? = null,
    @SerialName("descripcion") val description: String? = null,
    @SerialName("foto_url") val photoUrl: String? = null,
    @SerialName("ubicacion") val location: UbicacionPersonaDto? = null,
    @SerialName("actualizado_en") val updatedAt: String? = null
)

/** GET /personas/{id} — detalle con fotos e historial (campos extendidos opcionales). */
@Serializable
data class PersonaDetalleDto(
    @SerialName("id_reporte") val id: Long? = null,
    @SerialName("codigo") val code: String? = null,
    @SerialName("nombre") val name: String? = null,
    @SerialName("edad") val age: Int? = null,
    @SerialName("documento") val document: String? = null,
    @SerialName("estado_busqueda") val searchStatus: String? = null,
    @SerialName("estado_publicacion") val publishStatus: String? = null,
    @SerialName("ultimo_avistamiento") val lastSeen: String? = null,
    @SerialName("descripcion") val description: String? = null,
    @SerialName("foto_url") val photoUrl: String? = null,
    @SerialName("ubicacion") val location: UbicacionPersonaDto? = null,
    @SerialName("fotos") val photos: List<PersonaFotoDto> = emptyList(),
    @SerialName("historial") val history: List<PersonaEventoDto> = emptyList(),
    @SerialName("actualizado_en") val updatedAt: String? = null
)

@Serializable
data class PersonaFotoDto(
    @SerialName("id_foto") val id: Long? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("fecha") val date: String? = null
)

@Serializable
data class PersonaEventoDto(
    @SerialName("tipo") val type: String? = null,
    @SerialName("nota") val note: String? = null,
    @SerialName("autor") val author: String? = null,
    @SerialName("fecha") val date: String? = null
)

/** POST /personas (201 / 200 con Idempotency-Key). */
@Serializable
data class PersonaCreadaDto(
    @SerialName("id_reporte") val id: Long? = null,
    @SerialName("codigo") val code: String? = null,
    @SerialName("estado_publicacion") val publishStatus: String? = null,
    @SerialName("estado_busqueda") val searchStatus: String? = null,
    @SerialName("fecha_registro") val registeredAt: String? = null
)

@Serializable
data class FotoRequest(@SerialName("url") val url: String)

@Serializable
data class SeguimientoRequest(@SerialName("nota") val note: String)

@Serializable
data class ValidacionRequest(
    @SerialName("decision") val decision: String,
    @SerialName("motivo") val reason: String? = null
)

@Serializable
data class PersonaEstadoRequest(
    @SerialName("estado_busqueda") val searchStatus: String,
    @SerialName("lugar_localizacion") val locatedAt: String? = null,
    @SerialName("nota") val note: String? = null
)

/** GET /consulta/personas — página. */
@Serializable
data class PersonaPageDto(
    val items: List<PersonaResumenDto> = emptyList(),
    val page: Int? = null,
    val size: Int? = null,
    val total: Int? = null
)

/* =============================  EMERGENCIAS  ============================= */

@Serializable
data class UbicacionDto(
    @SerialName("latitud") val latitude: Double? = null,
    @SerialName("longitud") val longitude: Double? = null,
    @SerialName("zona_barrio") val zone: String? = null
)

@Serializable
data class VictimaDto(
    @SerialName("estado") val state: String,
    @SerialName("cantidad") val count: Int
)

/** POST /emergencias */
@Serializable
data class EmergenciaNuevaRequest(
    @SerialName("fecha_evento") val eventDate: String,
    @SerialName("hora_evento") val eventTime: String,
    @SerialName("tipo") val type: String,
    @SerialName("descripcion") val description: String? = null,
    @SerialName("ubicacion") val location: UbicacionDto,
    @SerialName("victimas") val victims: List<VictimaDto> = emptyList(),
    @SerialName("riesgos") val risks: List<String> = emptyList()
)

@Serializable
data class EmergenciaDto(
    @SerialName("id_emergencia") val id: Long? = null,
    @SerialName("codigo") val code: String? = null,
    @SerialName("tipo") val type: String? = null,
    @SerialName("descripcion") val description: String? = null,
    @SerialName("estado") val status: String? = null,
    @SerialName("fecha_evento") val eventDate: String? = null,
    @SerialName("hora_evento") val eventTime: String? = null,
    @SerialName("ubicacion") val location: UbicacionDto? = null,
    @SerialName("victimas") val victims: List<VictimaDto> = emptyList(),
    @SerialName("riesgos") val risks: List<String> = emptyList(),
    @SerialName("nombre_reportante") val reporterName: String? = null,
    @SerialName("fecha_registro") val registeredAt: String? = null,
    @SerialName("actualizado_en") val updatedAt: String? = null
)

@Serializable
data class EmergenciaEstadoRequest(@SerialName("estado") val status: String)

@Serializable
data class VictimasRequest(
    @SerialName("victimas") val victims: List<VictimaDto>
)

/* =============================  ERRORES  ============================= */

@Serializable
data class ApiErrorBody(
    val codigo: String? = null,
    val mensaje: String? = null,
    val detalles: List<FieldError> = emptyList(),
    @SerialName("correlation_id") val correlationId: String? = null
)

@Serializable
data class FieldError(
    val campo: String? = null,
    val error: String? = null
)

/* =====================  RESPUESTAS NO TIPADAS (esquema libre)  ===================== */

/**
 * Endpoints cuyo esquema de respuesta es "object" sin campos definidos
 * (/consulta/inicio, /consulta/estado-servicios, /catalogos, /health y
 * respuestas 200/201 de fotos, seguimiento, validación y estado de persona).
 */
typealias LooseJson = JsonObject
