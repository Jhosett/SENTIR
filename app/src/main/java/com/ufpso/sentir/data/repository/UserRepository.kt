package com.ufpso.sentir.data.repository

import com.ufpso.sentir.data.remote.ApiService
import com.ufpso.sentir.data.remote.ApiUtils.safeCall
import com.ufpso.sentir.data.remote.OrganismoRequest
import com.ufpso.sentir.data.remote.UpdateProfileRequest
import com.ufpso.sentir.data.remote.UserDto
import com.ufpso.sentir.data.remote.UserPageDto
import com.ufpso.sentir.data.remote.UserStatusRequest

/**
 * DAO de usuarios: perfil propio, administración de cuentas y organismos.
 */
class UserRepository(private val api: ApiService) {

    /** GET /usuarios/me */
    suspend fun getProfile(): Result<UserDto> = safeCall { api.getProfile() }

    /** PUT /usuarios/me — enviar solo los campos a cambiar. */
    suspend fun updateProfile(request: UpdateProfileRequest): Result<UserDto> =
        safeCall { api.updateProfile(request) }

    /** GET /usuarios — filtros opcionales, requiere administrador. */
    suspend fun listUsers(
        role: String? = null,
        status: String? = null,
        query: String? = null,
        page: Int? = null,
        size: Int? = null
    ): Result<UserPageDto> = safeCall { api.listUsers(role, status, query, page, size) }

    /** POST /organismos — requiere administrador. */
    suspend fun createOrganismo(request: OrganismoRequest): Result<UserDto> =
        safeCall { api.createOrganismo(request) }

    /** PUT /usuarios/{id}/estado — "bloqueado" o "activo", requiere administrador. */
    suspend fun setUserStatus(userId: Long, status: String): Result<UserDto> =
        safeCall { api.setUserStatus(userId, UserStatusRequest(status)) }

    /** DELETE /usuarios/{id} — requiere administrador. */
    suspend fun deleteUser(userId: Long): Result<Unit> =
        safeCall { api.deleteUser(userId) }
}
