package com.ufpso.sentir.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
    val token: String,
    @SerialName("tipo") val tokenType: String,
    @SerialName("expira_en") val expiresIn: String,
    @SerialName("usuario") val user: UserDto
)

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