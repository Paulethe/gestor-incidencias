@file:OptIn(ExperimentalMaterial3Api::class)

package com.incidencias.app.ui.incidencias

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.incidencias.app.data.Estado
import com.incidencias.app.data.Incidencia
import com.incidencias.app.ui.CargandoView
import com.incidencias.app.ui.EmptyState
import com.incidencias.app.ui.ErrorView
import com.incidencias.app.ui.EstadoChip

@Composable
fun ListScreen(
    vm: IncidenciasViewModel,
    onNueva: () -> Unit,
    onEditar: (Incidencia) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val st = vm.lista
    val snackbar = remember { SnackbarHostState() }
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var porEliminar by remember { mutableStateOf<Incidencia?>(null) }
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(Unit) { vm.mensajes.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        containerColor = cs.background,
        topBar = {
            LargeTopAppBar(
                title = { Text("Incidencias", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Cerrar sesión")
                    }
                },
                scrollBehavior = scroll,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = cs.background,
                    scrolledContainerColor = cs.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNueva,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Nueva incidencia") }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                st.cargando -> CargandoView("Cargando incidencias…")
                st.error != null && st.items.isEmpty() -> ErrorView(st.error, onReintentar = { vm.cargar() })
                else -> PullToRefreshBox(isRefreshing = st.refrescando, onRefresh = { vm.cargar(refrescar = true) }) {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(key = "filtros") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Filtro.entries.forEach { f ->
                                    val n = when (f) {
                                        Filtro.Todas -> st.items.size
                                        Filtro.Abiertas -> st.abiertas
                                        Filtro.Resueltas -> st.resueltas
                                    }
                                    FilterChip(
                                        selected = st.filtro == f,
                                        onClick = { vm.setFiltro(f) },
                                        label = { Text("${f.etiqueta} ($n)") }
                                    )
                                }
                            }
                        }
                        if (st.visibles.isEmpty()) {
                            item(key = "vacio") {
                                if (st.items.isEmpty()) {
                                    EmptyState("Sin incidencias", "Toca «Nueva incidencia» para registrar la primera.")
                                } else {
                                    EmptyState("Nada en esta vista", "No hay incidencias con el filtro «${st.filtro.etiqueta}».")
                                }
                            }
                        }
                        items(st.visibles, key = { it.id }) { inc ->
                            IncidenciaCard(
                                inc = inc,
                                ocupado = inc.id in st.ocupados,
                                onClick = { onEditar(inc) },
                                onAlternar = { vm.alternarEstado(inc) },
                                onEliminar = { porEliminar = inc },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }

    porEliminar?.let { inc ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
            title = { Text("¿Eliminar incidencia?") },
            text = { Text("Se eliminará «${inc.titulo}». Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { vm.eliminar(inc.id); porEliminar = null }) {
                    Text("Eliminar", color = cs.error)
                }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun IncidenciaCard(
    inc: Incidencia,
    ocupado: Boolean,
    onClick: () -> Unit,
    onAlternar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val resuelta = inc.estado == Estado.Resuelta
    val franja = if (resuelta) cs.secondary else cs.tertiary

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // La franja lateral funciona como el borde de un ticket: indica el estado de un vistazo.
            Box(Modifier.width(6.dp).fillMaxHeight().background(franja))
            Column(Modifier.weight(1f).padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EstadoChip(inc.estado)
                    Spacer(Modifier.weight(1f))
                    Text("#${inc.id}", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(inc.titulo, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = 8.dp))
                Spacer(Modifier.height(4.dp))
                Text(inc.descripcion, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = 8.dp))
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onAlternar, enabled = !ocupado, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        if (ocupado) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(if (resuelta) Icons.Rounded.Replay else Icons.Rounded.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (resuelta) "Reabrir" else "Marcar resuelta")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onClick, enabled = !ocupado) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar incidencia ${inc.id}")
                    }
                    IconButton(onClick = onEliminar, enabled = !ocupado) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar incidencia ${inc.id}", tint = cs.error)
                    }
                }
            }
        }
    }
}
