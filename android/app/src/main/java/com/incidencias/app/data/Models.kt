package com.incidencias.app.data

enum class Estado { Abierta, Resuelta }

data class Incidencia(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val estado: Estado
)

data class LoginRequest(val usuario: String, val password: String)
data class LoginResponse(val token: String, val expiraEnUtc: String)

/** Cuerpo para crear (sin estado) o actualizar (con estado). Gson omite los nulos. */
data class IncidenciaRequest(val titulo: String, val descripcion: String, val estado: Estado? = null)
data class EstadoRequest(val estado: Estado)

/** Formato de errores 400 de ASP.NET Core (ValidationProblem). */
data class ProblemResponse(
    val title: String? = null,
    val errors: Map<String, List<String>>? = null
)

object Limites {
    const val TITULO = 120
    const val DESCRIPCION = 1000
}
