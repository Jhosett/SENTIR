package com.ufpso.sentir.data.remote

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Todos los endpoints del gateway SENTIR (https://sentir.onrender.com/api/v1).
 * La autenticación Bearer la inyecta [AuthInterceptor]; los endpoints públicos
 * simplemente se envían sin cabecera.
 */
interface ApiService {

    /* ================================  AUTH  ================================ */

    /** Registrar ciudadano. */
    @POST("auth/registro")
    suspend fun register(@Body request: RegisterRequest): Response<UserDto>

    /** Iniciar sesión y obtener el token JWT. */
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    /* ==============================  USUARIOS  ============================= */

    /** Ver mi perfil. */
    @GET("usuarios/me")
    suspend fun getProfile(): Response<UserDto>

    /** Actualizar mi perfil (campos parciales). */
    @PUT("usuarios/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserDto>

    /** Listar usuarios (administrador). */
    @GET("usuarios")
    suspend fun listUsers(
        @Query("rol") role: String? = null,
        @Query("estado") status: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): Response<UserPageDto>

    /** Crear cuenta de organismo (administrador). */
    @POST("organismos")
    suspend fun createOrganismo(@Body request: OrganismoRequest): Response<UserDto>

    /** Bloquear o reactivar cuenta (administrador). */
    @PUT("usuarios/{id}/estado")
    suspend fun setUserStatus(
        @Path("id") userId: Long,
        @Body request: UserStatusRequest
    ): Response<UserDto>

    /** Eliminar cuenta (administrador). */
    @DELETE("usuarios/{id}")
    suspend fun deleteUser(@Path("id") userId: Long): Response<Unit>

    /* =========================  PERSONAS DESAPARECIDAS  ==================== */

    /** Registrar persona desaparecida (idempotente por Idempotency-Key). */
    @POST("personas")
    suspend fun createPersona(
        @Header("Idempotency-Key") idempotencyKey: String? = null,
        @Body request: PersonaNuevaRequest
    ): Response<PersonaCreadaDto>

    /** Mis reportes (seguimiento). */
    @GET("personas/mis-reportes")
    suspend fun myPersonReports(): Response<List<PersonaResumenDto>>

    /** Bandeja de validación (organismo). */
    @GET("personas/pendientes")
    suspend fun pendingPersonReports(): Response<List<PersonaResumenDto>>

    /** Detalle con fotos e historial. */
    @GET("personas/{id}")
    suspend fun getPersona(@Path("id") reportId: Long): Response<PersonaDetalleDto>

    /** Corregir datos (dueño si está pendiente, u organismo). */
    @PUT("personas/{id}")
    suspend fun updatePersona(
        @Path("id") reportId: Long,
        @Body request: PersonaUpdateRequest
    ): Response<PersonaResumenDto>

    /** Eliminar reporte (dueño si está pendiente, o administrador). */
    @DELETE("personas/{id}")
    suspend fun deletePersona(@Path("id") reportId: Long): Response<Unit>

    /** Agregar foto por URL (máx. 3). */
    @POST("personas/{id}/fotos")
    suspend fun addPersonaPhoto(
        @Path("id") reportId: Long,
        @Body request: FotoRequest
    ): Response<JsonObject>

    /** Agregar nota de seguimiento. */
    @POST("personas/{id}/seguimiento")
    suspend fun addPersonaTracking(
        @Path("id") reportId: Long,
        @Body request: SeguimientoRequest
    ): Response<JsonObject>

    /** Aprobar o rechazar reporte (organismo). */
    @PUT("personas/{id}/validacion")
    suspend fun validatePersona(
        @Path("id") reportId: Long,
        @Body request: ValidacionRequest
    ): Response<JsonObject>

    /** Marcar como localizada (organismo). */
    @PUT("personas/{id}/estado")
    suspend fun setPersonaStatus(
        @Path("id") reportId: Long,
        @Body request: PersonaEstadoRequest
    ): Response<JsonObject>

    /* =============================  EMERGENCIAS  =========================== */

    /** Reportar emergencia (idempotente por Idempotency-Key). */
    @POST("emergencias")
    suspend fun createEmergencia(
        @Header("Idempotency-Key") idempotencyKey: String? = null,
        @Body request: EmergenciaNuevaRequest
    ): Response<EmergenciaDto>

    /** Bandeja de emergencias reportadas (organismo). */
    @GET("emergencias/pendientes")
    suspend fun pendingEmergencias(): Response<List<EmergenciaDto>>

    /** Detalle de emergencia. */
    @GET("emergencias/{id}")
    suspend fun getEmergencia(@Path("id") emergencyId: Long): Response<EmergenciaDto>

    /** Eliminar emergencia (administrador). */
    @DELETE("emergencias/{id}")
    suspend fun deleteEmergencia(@Path("id") emergencyId: Long): Response<Unit>

    /** Cambiar estado (organismo): reportada→activa|descartada, activa→controlada, controlada→cerrada. */
    @PUT("emergencias/{id}/estado")
    suspend fun setEmergenciaStatus(
        @Path("id") emergencyId: Long,
        @Body request: EmergenciaEstadoRequest
    ): Response<EmergenciaDto>

    /** Actualizar conteo de víctimas (organismo). */
    @PUT("emergencias/{id}/victimas")
    suspend fun updateEmergenciaVictims(
        @Path("id") emergencyId: Long,
        @Body request: VictimasRequest
    ): Response<EmergenciaDto>

    /* ==============================  CONSULTA  ============================= */

    /** Personas publicadas con estado y ubicación. */
    @GET("consulta/personas")
    suspend fun consultaPersonas(
        @Query("estado") status: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): Response<PersonaPageDto>

    /** Emergencias vigentes (activas o controladas). */
    @GET("consulta/emergencias")
    suspend fun consultaEmergencias(): Response<List<EmergenciaDto>>

    /** Pantalla de inicio: totales y reportes recientes. */
    @GET("consulta/inicio")
    suspend fun consultaInicio(): Response<JsonObject>

    /** Estado de los Circuit Breakers (público). */
    @GET("consulta/estado-servicios")
    suspend fun estadoServicios(): Response<List<JsonObject>>

    /* ===============================  GENERAL  ============================== */

    /** Catálogos para las listas de la app (público). */
    @GET("catalogos")
    suspend fun getCatalogos(): Response<JsonObject>

    /** Estado del gateway y de los servicios (público). */
    @GET("health")
    suspend fun health(): Response<JsonObject>
}
