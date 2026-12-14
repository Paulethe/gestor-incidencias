package com.incidencias.app.data

import okhttp3.Interceptor
import okhttp3.Response

/** Añade "Authorization: Bearer <token>" y detecta 401 para cerrar la sesión. */
class AuthInterceptor(private val session: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val esLogin = original.url.encodedPath.endsWith("/api/auth/login")
        val token = session.token

        val request = if (!esLogin && token != null) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else original

        val response = chain.proceed(request)
        if (response.code == 401 && !esLogin) {
            session.invalidar()
        }
        return response
    }
}
