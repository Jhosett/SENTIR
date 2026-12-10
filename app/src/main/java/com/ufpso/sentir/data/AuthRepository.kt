package com.ufpso.sentir.data

import com.ufpso.sentir.data.remote.ApiService
import com.ufpso.sentir.data.remote.ApiUtils.safeCall
import com.ufpso.sentir.data.remote.LoginRequest
import com.ufpso.sentir.data.remote.RegisterRequest
import com.ufpso.sentir.data.remote.TokenStore
import com.ufpso.sentir.data.remote.UserDto

/**
 * DAO de autenticación: registro, login, sesión y cierre.
 */
class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {

    /** Inicia sesión, guarda el token y devuelve el usuario autenticado. */
    suspend fun login(email: String, password: String): Result<UserDto> {
        val result = safeCall { api.login(LoginRequest(email, password)) }
        return result.fold(
            onSuccess = { res ->
                val token = res.token
                if (token == null) {
                    Result.failure(Exception("El servidor no devolvió el token"))
                } else {
                    tokenStore.save(token)
                    Result.success(res.user ?: UserDto())
                }
            },
            onFailure = { Result.failure(it) }
        )
    }

    /** Registra un ciudadano nuevo. */
    suspend fun register(request: RegisterRequest): Result<UserDto> =
        safeCall { api.register(request) }

    suspend fun hasSession() = tokenStore.get() != null
    suspend fun logout() = tokenStore.clear()
}
