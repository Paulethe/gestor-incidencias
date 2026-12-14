package com.incidencias.app.ui.incidencias

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.incidencias.app.data.ApiError
import com.incidencias.app.data.ApiResult
import com.incidencias.app.data.Estado
import com.incidencias.app.data.Incidencia
import com.incidencias.app.data.Repository
import com.incidencias.app.data.userMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class Filtro(val etiqueta: String) { Todas("Todas"), Abiertas("Abiertas"), Resueltas("Resueltas") }

data class ListaUiState(
    val items: List<Incidencia> = emptyList(),
    val cargando: Boolean = true,
    val refrescando: Boolean = false,
    val error: String? = null,
    val filtro: Filtro = Filtro.Todas,
    val ocupados: Set<Int> = emptySet()
) {
    val visibles: List<Incidencia>
        get() = items.filter {
            when (filtro) {
                Filtro.Todas -> true
                Filtro.Abiertas -> it.estado == Estado.Abierta
                Filtro.Resueltas -> it.estado == Estado.Resuelta
            }
        }.sortedByDescending { it.id }
    val abiertas: Int get() = items.count { it.estado == Estado.Abierta }
    val resueltas: Int get() = items.size - abiertas
}

data class FormUiState(
    val guardando: Boolean = false,
    val tituloError: String? = null,
    val descripcionError: String? = null,
    val error: String? = null
)

class IncidenciasViewModel(private val repo: Repository) : ViewModel() {
    var lista by mutableStateOf(ListaUiState())
        private set
    var form by mutableStateOf(FormUiState())
        private set

    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes = _mensajes.receiveAsFlow()

    init { cargar() }

    fun cargar(refrescar: Boolean = false) {
        viewModelScope.launch {
            lista = lista.copy(
                cargando = !refrescar && lista.items.isEmpty(),
                refrescando = refrescar,
                error = null
            )
            when (val r = repo.listar()) {
                is ApiResult.Ok -> lista = lista.copy(items = r.data, cargando = false, refrescando = false)
                is ApiResult.Fail -> {
                    val msg = r.error.userMessage()
                    if (lista.items.isEmpty()) {
                        lista = lista.copy(cargando = false, refrescando = false, error = msg)
                    } else {
                        lista = lista.copy(cargando = false, refrescando = false)
                        _mensajes.send(msg)
                    }
                }
            }
        }
    }

    fun setFiltro(f: Filtro) { lista = lista.copy(filtro = f) }

    fun alternarEstado(inc: Incidencia) {
        if (inc.id in lista.ocupados) return
        val nuevo = if (inc.estado == Estado.Abierta) Estado.Resuelta else Estado.Abierta
        lista = lista.copy(ocupados = lista.ocupados + inc.id)
        viewModelScope.launch {
            when (val r = repo.cambiarEstado(inc.id, nuevo)) {
                is ApiResult.Ok -> {
                    lista = lista.copy(
                        items = lista.items.map { if (it.id == inc.id) r.data else it },
                        ocupados = lista.ocupados - inc.id
                    )
                    _mensajes.send(if (nuevo == Estado.Resuelta) "Incidencia marcada como resuelta" else "Incidencia reabierta")
                }
                is ApiResult.Fail -> {
                    lista = lista.copy(ocupados = lista.ocupados - inc.id)
                    _mensajes.send(r.error.userMessage())
                }
            }
        }
    }

    fun eliminar(id: Int) {
        if (id in lista.ocupados) return
        lista = lista.copy(ocupados = lista.ocupados + id)
        viewModelScope.launch {
            when (val r = repo.eliminar(id)) {
                is ApiResult.Ok -> {
                    lista = lista.copy(items = lista.items.filterNot { it.id == id }, ocupados = lista.ocupados - id)
                    _mensajes.send("Incidencia eliminada")
                }
                is ApiResult.Fail -> {
                    val yaNoExiste = r.error == ApiError.NotFound
                    lista = lista.copy(
                        items = if (yaNoExiste) lista.items.filterNot { it.id == id } else lista.items,
                        ocupados = lista.ocupados - id
                    )
                    _mensajes.send(r.error.userMessage())
                }
            }
        }
    }

    fun guardar(id: Int?, titulo: String, descripcion: String, estado: Estado, alTerminar: () -> Unit) {
        if (form.guardando) return
        val tErr = if (titulo.isBlank()) "El título es obligatorio" else null
        val dErr = if (descripcion.isBlank()) "La descripción es obligatoria" else null
        if (tErr != null || dErr != null) {
            form = FormUiState(tituloError = tErr, descripcionError = dErr)
            return
        }
        form = FormUiState(guardando = true)
        viewModelScope.launch {
            val r = if (id == null) repo.crear(titulo.trim(), descripcion.trim())
            else repo.actualizar(id, titulo.trim(), descripcion.trim(), estado)
            when (r) {
                is ApiResult.Ok -> {
                    val guardada = r.data
                    lista = lista.copy(
                        items = if (id == null) lista.items + guardada
                        else lista.items.map { if (it.id == guardada.id) guardada else it }
                    )
                    form = FormUiState()
                    _mensajes.send(if (id == null) "Incidencia creada" else "Cambios guardados")
                    alTerminar()
                }
                is ApiResult.Fail -> form = when (val e = r.error) {
                    is ApiError.Validation -> {
                        val t = e.fields["titulo"]
                        val d = e.fields["descripcion"]
                        FormUiState(tituloError = t, descripcionError = d, error = if (t == null && d == null) e.message else null)
                    }
                    else -> FormUiState(error = e.userMessage())
                }
            }
        }
    }

    fun limpiarErroresForm() {
        if (form.tituloError != null || form.descripcionError != null || form.error != null) {
            form = FormUiState(guardando = form.guardando)
        }
    }

    companion object {
        fun factory(repo: Repository) = viewModelFactory { initializer { IncidenciasViewModel(repo) } }
    }
}
