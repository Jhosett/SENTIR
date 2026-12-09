package com.ufpso.sentir.data

import com.ufpso.sentir.data.remote.*
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    suspend fun login(email: String, password: String): Result<UserDto?> =
        safeCall { api.login(LoginRequest(email, password)) }
            .map { res ->
                tokenStore.save(res.token)
                res.user
            }

    suspend fun register(request: RegisterRequest): Result<UserDto?> =
        safeCall { api.register(request) }
            .map { it }

    suspend fun hasSession() = tokenStore.get() != null
    suspend fun logout() = tokenStore.clear()

    private suspend fun <T> safeCall(block: suspend () -> Response<T>): Result<T> = try {
        val response = block()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) Result.success(body)
            else Result.failure(Exception("El servidor respondió sin datos"))
        } else {
            Result.failure(
                Exception(errorMessage(response.code(), response.errorBody()?.string()))
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Result.failure(Exception("Sin conexión o el servidor tarda en responder. Intenta de nuevo."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Error inesperado"))
    }

    private fun errorMessage(code: Int, rawBody: String?): String {
        val parsed = runCatching {
            ApiClient.json.decodeFromString<ApiErrorBody>(rawBody ?: "")
        }.getOrNull()

        return when {
            code == 429 -> "Demasiados intentos. Espera un momento."
            code == 503 -> "El servicio no está disponible. Intenta más tarde."
            parsed?.mensaje != null -> {
                val detail = parsed.detalles.firstOrNull()?.error
                if (detail != null) "${parsed.mensaje}: $detail" else parsed.mensaje
            }
            else -> "Error del servidor ($code)"
        }
    }
}
