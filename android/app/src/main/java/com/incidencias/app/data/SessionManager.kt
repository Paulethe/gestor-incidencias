package com.incidencias.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant

sealed interface SessionState {
    data class LoggedIn(val token: String) : SessionState
    data class LoggedOut(val message: String? = null) : SessionState
}

/** Guarda el JWT y su caducidad, y avisa a la UI cuando la sesión deja de ser válida. */
class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(cargar())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    val token: String? get() = (state.value as? SessionState.LoggedIn)?.token

    private fun cargar(): SessionState {
        val token = prefs.getString(KEY_TOKEN, null) ?: return SessionState.LoggedOut()
        val expira = prefs.getLong(KEY_EXPIRA, 0L)
        return if (System.currentTimeMillis() < expira) {
            SessionState.LoggedIn(token)
        } else {
            limpiar()
            SessionState.LoggedOut(MSG_EXPIRADA)
        }
    }

    fun iniciar(token: String, expiraEnUtc: String) {
        val expiraMs = try {
            Instant.parse(expiraEnUtc).toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis() + 25 * 60_000L
        }
        prefs.edit().putString(KEY_TOKEN, token).putLong(KEY_EXPIRA, expiraMs).apply()
        _state.value = SessionState.LoggedIn(token)
    }

    fun cerrarSesion() {
        limpiar()
        _state.value = SessionState.LoggedOut()
    }

    /** Llamado cuando la API responde 401 con un token enviado. */
    fun invalidar(mensaje: String = MSG_EXPIRADA) {
        limpiar()
        _state.value = SessionState.LoggedOut(mensaje)
    }

    private fun limpiar() {
        prefs.edit().remove(KEY_TOKEN).remove(KEY_EXPIRA).apply()
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_EXPIRA = "expira"
        const val MSG_EXPIRADA = "Tu sesión expiró o no es válida. Inicia sesión de nuevo."
    }
}
