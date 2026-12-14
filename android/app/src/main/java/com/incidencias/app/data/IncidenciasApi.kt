package com.incidencias.app.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface IncidenciasApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("api/incidencias")
    suspend fun listar(): Response<List<Incidencia>>

    @POST("api/incidencias")
    suspend fun crear(@Body body: IncidenciaRequest): Response<Incidencia>

    @PUT("api/incidencias/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body body: IncidenciaRequest): Response<Incidencia>

    @PATCH("api/incidencias/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Body body: EstadoRequest): Response<Incidencia>

    @DELETE("api/incidencias/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}
