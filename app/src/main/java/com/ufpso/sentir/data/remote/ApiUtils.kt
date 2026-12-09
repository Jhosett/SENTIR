package com.ufpso.sentir.data.remote

import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/**
 * Envoltorio común para todas las llamadas a la API:
 * convierte [Response] en [Result], traduce los errores del backend
 * a mensajes legibles y detecta el 401 (sesión vencida).
 */
object ApiUtils {

    /** Se dispara cuando el token falta o venció (401), para cerrar sesión. */
    @Volatile
    var onUnauthorized: (() -> Unit)? = null

    suspend fun <T> safeCall(block: suspend () -> Response<T>): Result<T> = try {
        val response = block()
        when {
            response.isSuccessful -> {
                val body = response.body()
                if (body != null) Result.success(body)
                else if (response.code() == 204) {
                    @Suppress("UNCHECKED_CAST")
                    Result.success(Unit as T)
                } else Result.failure(Exception("El servidor respondió sin datos"))
            }
            response.code() == 401 -> {
                onUnauthorized?.invoke()
                Result.failure(Exception("Tu sesión venció. Inicia sesión de nuevo."))
            }
            else -> Result.failure(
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
