package com.incidencias.app.data

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

class Repository(
    private val api: IncidenciasApi,
    private val session: SessionManager
) {
    private val gson = Gson()

    suspend fun login(usuario: String, password: String): ApiResult<Unit> =
        when (val r = call { api.login(LoginRequest(usuario, password)) }) {
            is ApiResult.Ok -> {
                session.iniciar(r.data.token, r.data.expiraEnUtc)
                ApiResult.Ok(Unit)
            }
            is ApiResult.Fail ->
                // En el login, un 401 significa credenciales incorrectas.
                if (r.error == ApiError.SessionExpired) ApiResult.Fail(ApiError.InvalidCredentials) else r
        }

    suspend fun listar() = call { api.listar() }

    suspend fun crear(titulo: String, descripcion: String) =
        call { api.crear(IncidenciaRequest(titulo, descripcion)) }

    suspend fun actualizar(id: Int, titulo: String, descripcion: String, estado: Estado) =
        call { api.actualizar(id, IncidenciaRequest(titulo, descripcion, estado)) }

    suspend fun cambiarEstado(id: Int, estado: Estado) =
        call { api.cambiarEstado(id, EstadoRequest(estado)) }

    suspend fun eliminar(id: Int) = call { api.eliminar(id) }

    private suspend fun <T> call(block: suspend () -> Response<T>): ApiResult<T> = try {
        val r = block()
        if (r.isSuccessful) {
            @Suppress("UNCHECKED_CAST")
            ApiResult.Ok(r.body() as T)
        } else {
            ApiResult.Fail(mapError(r))
        }
    } catch (e: IOException) {
        ApiResult.Fail(ApiError.Network)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ApiResult.Fail(ApiError.Unknown)
    }

    private fun mapError(r: Response<*>): ApiError = when (r.code()) {
        401 -> ApiError.SessionExpired
        404 -> ApiError.NotFound
        400 -> parsearValidacion(r)
        else -> ApiError.Server(r.code())
    }

    private fun parsearValidacion(r: Response<*>): ApiError {
        val cuerpo = try { r.errorBody()?.string() } catch (e: IOException) { null }
        val problema = try { gson.fromJson(cuerpo, ProblemResponse::class.java) } catch (e: Exception) { null }
        val campos = problema?.errors.orEmpty().mapValues { it.value.firstOrNull().orEmpty() }
        val mensaje = campos.values.firstOrNull { it.isNotBlank() } ?: problema?.title ?: "Datos inválidos."
        return ApiError.Validation(campos, mensaje)
    }
}
