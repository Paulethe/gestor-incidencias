package com.incidencias.app.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.incidencias.app.ui.Banner
import com.incidencias.app.ui.theme.Tinta

@Composable
fun LoginScreen(vm: LoginViewModel, mensajeSesion: String?) {
    var usuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var verPassword by rememberSaveable { mutableStateOf(false) }
    val st = vm.state
    val focus = LocalFocusManager.current
    val cs = MaterialTheme.colorScheme

    val enviar = {
        focus.clearFocus()
        vm.iniciarSesion(usuario, password)
    }

    Column(Modifier.fillMaxSize().background(Tinta)) {
        // Encabezado: una sola nota de color, el resto sobrio.
        Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 28.dp).padding(top = 48.dp, bottom = 36.dp)
        ) {
            Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = Color(0xFFFFC53D), modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(20.dp))
            Text("Gestor de incidencias", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                "Registra, sigue y cierra los problemas de tu equipo.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.72f)
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = cs.surface
        ) {
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(24.dp)
            ) {
                Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))

                if (mensajeSesion != null) {
                    Banner(mensajeSesion, Icons.Rounded.Info)
                    Spacer(Modifier.height(12.dp))
                }
                if (st.error != null) {
                    Banner(st.error)
                    Spacer(Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = usuario,
                    onValueChange = { usuario = it; vm.limpiarErrores() },
                    label = { Text("Usuario") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    isError = st.usuarioError != null,
                    supportingText = st.usuarioError?.let { { Text(it) } },
                    enabled = !st.cargando,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; vm.limpiarErrores() },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { verPassword = !verPassword }) {
                            Icon(
                                if (verPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (verPassword) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (verPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = st.passwordError != null,
                    supportingText = st.passwordError?.let { { Text(it) } },
                    enabled = !st.cargando,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { enviar() }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { enviar() },
                    enabled = !st.cargando,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (st.cargando) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                        Spacer(Modifier.width(12.dp))
                        Text("Iniciando sesión…")
                    } else {
                        Text("Iniciar sesión")
                    }
                }
            }
        }
    }
}
