package com.incidencias.app.data

sealed interface ApiResult<out T> {
    data class Ok<out T>(val data: T) : ApiResult<T>
    data class Fail(val error: ApiError) : ApiResult<Nothing>
}

sealed interface ApiError {
    data object Network : ApiError
    data object InvalidCredentials : ApiError
    data object SessionExpired : ApiError
    data object NotFound : ApiError
    data class Validation(val fields: Map<String, String>, val message: String) : ApiError
    data class Server(val code: Int) : ApiError
    data object Unknown : ApiError
}

fun ApiError.userMessage(): String = when (this) {
    ApiError.Network -> "No se pudo conectar con el servidor. Revisa tu conexión y que la API esté en ejecución."
    ApiError.InvalidCredentials -> "Usuario o contraseña incorrectos."
    ApiError.SessionExpired -> SessionManager.MSG_EXPIRADA
    ApiError.NotFound -> "La incidencia ya no existe. Actualiza la lista."
    is ApiError.Validation -> message
    is ApiError.Server -> "El servidor respondió con un error ($code). Inténtalo de nuevo más tarde."
    ApiError.Unknown -> "Ocurrió un error inesperado."
}
