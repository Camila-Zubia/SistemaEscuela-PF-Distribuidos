package zubia.camila.sistemaescuela.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import zubia.camila.sistemaescuela.view.screens.AvalesScreen
import zubia.camila.sistemaescuela.view.screens.LoginScreen
import zubia.camila.sistemaescuela.view.screens.MensajeriaScreen
import zubia.camila.sistemaescuela.view.screens.MenuPrincipalScreen
import zubia.camila.sistemaescuela.viewmodel.TutorViewModel

@Composable
fun MyApp(
    innerPadding: PaddingValues,
    viewModel: TutorViewModel = viewModel()
) {
    val navController = rememberNavController()

    val idTutor by viewModel.idTutor.collectAsState()
    val menuState by viewModel.menuState.collectAsState()
    val avalesState by viewModel.avalesState.collectAsState()
    val mensajeriaState by viewModel.mensajeriaState.collectAsState()

    val navigateToPrincipal = {
        viewModel.iniciarSesion("T001")
        navController.navigate(route = Principal) {
            popUpTo(Login) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Login,
        modifier = Modifier.padding(innerPadding)
    ) {
        composable<Login> {
            LoginScreen(
                innerPadding = PaddingValues(),
                onNavigateToPrincipal = navigateToPrincipal
            )
        }

        composable<Principal> {
            MenuPrincipalScreen(
                innerPadding = PaddingValues(),
                uiState = menuState,
                onRecargarHijos = { viewModel.cargarHijos() },
                onSeleccionarHijo = { viewModel.seleccionarHijo(it) },
                onIrAvales = { matricula ->
                    viewModel.cargarAvales(matricula)
                    navController.navigate(route = Avales(matriculaFiltro = matricula))
                },
                onIrMensajeria = {
                    viewModel.cargarConversaciones()
                    navController.navigate(route = Mensajeria)
                }
            )
        }

        composable<Avales> { backStackEntry ->
            val ruta = backStackEntry.toRoute<Avales>()
            AvalesScreen(
                innerPadding = PaddingValues(),
                idTutor = idTutor,
                uiState = avalesState,
                onVolver = { navController.popBackStack() },
                onRecargar = { viewModel.cargarAvales(ruta.matriculaFiltro) },
                onResolverSolicitud = { req ->
                    viewModel.resolverAval(req, ruta.matriculaFiltro)
                }
            )
        }

        composable<Mensajeria> {
            MensajeriaScreen(
                innerPadding = PaddingValues(),
                idUsuario = idTutor,
                uiState = mensajeriaState,
                onVolver = { navController.popBackStack() },
                onRecargar = { viewModel.cargarConversaciones() },
                onSeleccionarConversacion = { conv ->
                    viewModel.abrirConversacion(conv)
                },
                onEnviarMensaje = { req ->
                    viewModel.enviarMensaje(req)
                }
            )
        }
    }
}