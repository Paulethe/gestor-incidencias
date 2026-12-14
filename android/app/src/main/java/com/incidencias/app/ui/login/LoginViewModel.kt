package com.incidencias.app.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.incidencias.app.data.ApiError
import com.incidencias.app.data.ApiResult
import com.incidencias.app.data.Repository
import com.incidencias.app.data.userMessage
import kotlinx.coroutines.launch

data class LoginUiState(
    val cargando: Boolean = false,
    val usuarioError: String? = null,
    val passwordError: String? = null,
    val error: String? = null
)

class LoginViewModel(private val repo: Repository) : ViewModel() {
    var state by mutableStateOf(LoginUiState())
        private set

    fun iniciarSesion(usuario: String, password: String) {
        if (state.cargando) return
        val uErr = if (usuario.isBlank()) "Ingresa tu usuario" else null
        val pErr = if (password.isBlank()) "Ingresa tu contraseña" else null
        if (uErr != null || pErr != null) {
            state = LoginUiState(usuarioError = uErr, passwordError = pErr)
            return
        }
        state = LoginUiState(cargando = true)
        viewModelScope.launch {
            state = when (val r = repo.login(usuario.trim(), password)) {
                is ApiResult.Ok -> LoginUiState() // la sesión cambia y la UI navega sola
                is ApiResult.Fail -> when (val e = r.error) {
                    is ApiError.Validation -> LoginUiState(
                        usuarioError = e.fields["usuario"],
                        passwordError = e.fields["password"],
                        error = if (e.fields.isEmpty()) e.message else null
                    )
                    else -> LoginUiState(error = e.userMessage())
                }
            }
        }
    }

    fun limpiarErrores() {
        if (state.error != null || state.usuarioError != null || state.passwordError != null) {
            state = LoginUiState(cargando = state.cargando)
        }
    }

    companion object {
        fun factory(repo: Repository) = viewModelFactory { initializer { LoginViewModel(repo) } }
    }
}
