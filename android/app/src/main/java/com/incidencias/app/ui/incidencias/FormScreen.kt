@file:OptIn(ExperimentalMaterial3Api::class)

package com.incidencias.app.ui.incidencias

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.incidencias.app.data.Estado
import com.incidencias.app.data.Limites
import com.incidencias.app.ui.Banner

@Composable
fun FormScreen(vm: IncidenciasViewModel, id: Int?, onVolver: () -> Unit) {
    val original = remember(id) { id?.let { i -> vm.lista.items.find { it.id == i } } }

    if (id != null && original == null) {
        // La incidencia ya no está en memoria (p. ej. proceso reiniciado): volver a la lista.
        LaunchedEffect(Unit) { onVolver() }
    } else {
        FormContent(vm, id, original?.titulo.orEmpty(), original?.descripcion.orEmpty(), original?.estado ?: Estado.Abierta, onVolver)
    }
}

@Composable
private fun FormContent(
    vm: IncidenciasViewModel,
    id: Int?,
    tituloInicial: String,
    descripcionInicial: String,
    estadoInicial: Estado,
    onVolver: () -> Unit
) {
    var titulo by rememberSaveable { mutableStateOf(tituloInicial) }
    var descripcion by rememberSaveable { mutableStateOf(descripcionInicial) }
    var estado by rememberSaveable { mutableStateOf(estadoInicial) }
    val f = vm.form
    val focus = LocalFocusManager.current
    val cs = MaterialTheme.colorScheme

    // Al entrar, descartar errores de una edición anterior.
    LaunchedEffect(Unit) { vm.limpiarErroresForm() }

    val guardar = {
        focus.clearFocus()
        vm.guardar(id, titulo, descripcion, estado, alTerminar = onVolver)
    }

    Scaffold(
        containerColor = cs.background,
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Nueva incidencia" else "Editar incidencia #$id") },
                navigationIcon = {
                    IconButton(onClick = onVolver, enabled = !f.guardando) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.background)
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            if (f.error != null) {
                Banner(f.error)
                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = titulo,
                onValueChange = { if (it.length <= Limites.TITULO) { titulo = it; vm.limpiarErroresForm() } },
                label = { Text("Título") },
                singleLine = true,
                isError = f.tituloError != null,
                supportingText = { Text(f.tituloError ?: "${titulo.length}/${Limites.TITULO}") },
                enabled = !f.guardando,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = descripcion,
                onValueChange = { if (it.length <= Limites.DESCRIPCION) { descripcion = it; vm.limpiarErroresForm() } },
                label = { Text("Descripción") },
                minLines = 5,
                maxLines = 10,
                isError = f.descripcionError != null,
                supportingText = { Text(f.descripcionError ?: "${descripcion.length}/${Limites.DESCRIPCION}") },
                enabled = !f.guardando,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (id != null) {
                Spacer(Modifier.height(12.dp))
                Text("Estado", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Estado.entries.forEach { e ->
                        FilterChip(
                            selected = estado == e,
                            onClick = { estado = e },
                            enabled = !f.guardando,
                            label = { Text(e.name) },
                            leadingIcon = if (estado == e) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                            } else null
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { guardar() },
                enabled = !f.guardando,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (f.guardando) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                    Spacer(Modifier.width(12.dp))
                    Text("Guardando…")
                } else {
                    Text(if (id == null) "Crear incidencia" else "Guardar cambios")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
