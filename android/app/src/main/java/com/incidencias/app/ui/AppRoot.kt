package com.incidencias.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.incidencias.app.data.AppContainer
import com.incidencias.app.data.SessionState
import com.incidencias.app.ui.incidencias.FormScreen
import com.incidencias.app.ui.incidencias.IncidenciasViewModel
import com.incidencias.app.ui.incidencias.ListScreen
import com.incidencias.app.ui.login.LoginScreen
import com.incidencias.app.ui.login.LoginViewModel
import com.incidencias.app.ui.theme.IncidenciasTheme

@Composable
fun AppRoot(container: AppContainer) {
    val session by container.session.state.collectAsState()

    IncidenciasTheme {
        when (val s = session) {
            is SessionState.LoggedOut -> {
                val vm: LoginViewModel = viewModel(factory = LoginViewModel.factory(container.repository))
                LoginScreen(vm, mensajeSesion = s.message)
            }
            is SessionState.LoggedIn -> LoggedInGraph(container, token = s.token)
        }
    }
}

@Composable
private fun LoggedInGraph(container: AppContainer, token: String) {
    // Una instancia nueva por sesión: al cerrar sesión no quedan datos del usuario anterior.
    val vm: IncidenciasViewModel = viewModel(key = token, factory = IncidenciasViewModel.factory(container.repository))
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "lista") {
        composable("lista") {
            ListScreen(
                vm = vm,
                onNueva = { nav.navigate("form") },
                onEditar = { nav.navigate("form/${it.id}") },
                onCerrarSesion = { container.session.cerrarSesion() }
            )
        }
        composable("form") {
            FormScreen(vm = vm, id = null, onVolver = { nav.popBackStack() })
        }
        composable("form/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
            FormScreen(vm = vm, id = entry.arguments?.getInt("id"), onVolver = { nav.popBackStack() })
        }
    }
}
