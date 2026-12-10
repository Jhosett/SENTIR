package com.ufpso.sentir.data.repository

import com.ufpso.sentir.data.remote.ApiService
import com.ufpso.sentir.data.remote.ApiUtils.safeCall
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

/**
 * DAO de catálogos y salud del gateway (endpoints públicos).
 *
 * La respuesta de /catalogos es un objeto libre; se exponen helpers
 * [listField] para leer cada lista del catálogo por nombre de campo.
 */
class CatalogRepository(private val api: ApiService) {

    /** GET /catalogos — objeto completo con las listas de la app. */
    suspend fun getCatalogos(): Result<JsonObject> = safeCall { api.getCatalogos() }

    /** GET /health — estado del gateway y de los servicios. */
    suspend fun health(): Result<JsonObject> = safeCall { api.health() }

    /** Lee una lista de strings del catálogo, p. ej. listField(c, "tipos_emergencia"). */
    fun listField(catalog: JsonObject, field: String): List<String> =
        (catalog[field] as? JsonArray)?.jsonArray?.mapNotNull {
            runCatching { it.jsonPrimitive.content }.getOrNull()
        } ?: emptyList()

    /** Lee todas las claves disponibles del catálogo (por si el backend agrega listas). */
    fun fields(catalog: JsonObject): Set<String> = catalog.keys
}
