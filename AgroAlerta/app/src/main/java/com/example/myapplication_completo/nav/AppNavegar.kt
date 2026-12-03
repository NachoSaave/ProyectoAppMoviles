package com.example.myapplication_completo.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.myapplication_completo.auth.RolUsuario
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.screen.*

fun rolActual(): RolUsuario = SesionManager.usuarioActual?.rol ?: RolUsuario.TECNICO

fun esSupervisor() = rolActual() == RolUsuario.SUPERVISOR
fun esTecnico() = rolActual() == RolUsuario.TECNICO
fun esGerente() = rolActual() == RolUsuario.GERENTE

/** Permiso de supervisión/auditoría: tanto Supervisor como Gerente pueden ver alertas, historial y resumen. */
fun tieneAccesoGestion() = esSupervisor() || esGerente()

/** Pantalla de inicio según el rol activo. */
fun rutaInicioDeRol(): String = when (rolActual()) {
    RolUsuario.TECNICO -> Rutas.SENSORES
    RolUsuario.SUPERVISOR -> Rutas.INICIO
    RolUsuario.GERENTE -> Rutas.INICIO_GERENTE
}

@Composable
fun AppNavegar(navController: NavHostController, destinoInicial: String, modifier: Modifier = Modifier) {
    val alRestringido: () -> Unit = { irATab(navController, rutaInicioDeRol()) }

    NavHost(navController = navController, startDestination = destinoInicial, modifier = modifier) {
        // ───── Acceso ─────
        composable(Rutas.LOGIN) {
            PantallaLogin(
                onLoginExitoso = {
                    navController.navigate(rutaInicioDeRol()) { popUpTo(navController.graph.id) { inclusive = true } }
                },
                onRegistro = { navController.navigate(Rutas.REGISTRO) }
            )
        }
        composable(Rutas.REGISTRO) {
            PantallaRegistro(
                onCreado = {
                    navController.navigate(rutaInicioDeRol()) { popUpTo(navController.graph.id) { inclusive = true } }
                },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.RESTRINGIDO) { PantallaRestringido(alRestringido) }

        // ───── Todos los roles: sensores, alertas por mensaje/llamada y perfil ─────
        composable(Rutas.SENSORES) {
            PantallaSensores(onAbrirSensor = { navController.navigate(Rutas.sensor(it)) })
        }
        composable(
            route = Rutas.SENSOR,
            arguments = listOf(navArgument("tipo") { type = NavType.StringType })
        ) { e ->
            PantallaDetalleSensor(e.arguments?.getString("tipo").orEmpty()) { navController.popBackStack() }
        }
        composable(
            route = Rutas.NOTIFICACION,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            PantallaNotificacionCritica(onVolver = { navController.popBackStack() })
        }
        composable(Rutas.PERFIL) {
            PantallaPerfil(
                onAbrirFormulario = { navController.navigate(Rutas.formulario(it)) },
                onSimularAlerta = { navController.navigate(Rutas.notificacion("critica")) },
                onCerrarSesion = {
                    navController.navigate(Rutas.LOGIN) { popUpTo(navController.graph.id) { inclusive = true } }
                }
            )
        }

        // ───── Vista exclusiva de Gerente: Resumen ejecutivo del predio ─────
        composable(Rutas.INICIO_GERENTE) {
            if (esGerente()) {
                PantallaGerente(
                    navController = navController,
                    nombreGerente = SesionManager.usuarioActual?.nombre ?: "Gerente"
                )
            } else {
                PantallaRestringido(alRestringido)
            }
        }

        // ───── Vista de Supervisor (Gerente también puede consultarla si navega allí) ─────
        composable(Rutas.INICIO) {
            if (tieneAccesoGestion()) PantallaInicio(
                onAbrirAlertas = { irATab(navController, Rutas.ALERTAS) },
                onAbrirAlerta = { navController.navigate(Rutas.alerta(it)) },
                onAbrirSensor = { navController.navigate(Rutas.sensor(it)) },
                onAbrirResumen = { navController.navigate(Rutas.INICIO_GERENTE) }
            ) else PantallaRestringido(alRestringido)
        }

        composable(Rutas.ALERTAS_PREDIO) {
            if (tieneAccesoGestion()) PantallaAlertasPredio(navController = navController)
            else PantallaRestringido(alRestringido)
        }

        // ───── Alertas / Fallas y Historial / Bitácora según rol ─────
        composable(Rutas.ALERTAS) {
            when {
                esTecnico() -> PantallaMantencionTecnico(
                    onAbrirSensor = { navController.navigate(Rutas.sensor(it)) }
                )
                tieneAccesoGestion() -> PantallaAlertas(
                    onAbrirAlerta = { navController.navigate(Rutas.alerta(it)) }
                )
                else -> PantallaRestringido(alRestringido)
            }
        }
        composable(
            route = Rutas.ALERTA,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { e ->
            if (tieneAccesoGestion()) PantallaDetalleAlerta(
                id = e.arguments?.getString("id").orEmpty(),
                onAtras = { navController.popBackStack() },
                onSimularNotificacion = { navController.navigate(Rutas.notificacion(it)) }
            ) else PantallaRestringido(alRestringido)
        }
        composable(Rutas.HISTORIAL) {
            when {
                esTecnico() -> PantallaBitacoraTecnico()
                tieneAccesoGestion() -> PantallaHistorial()
                else -> PantallaRestringido(alRestringido)
            }
        }

        // ───── Operación exclusiva de Supervisor (Gerente no llena formularios operativos) ─────
        composable(
            route = Rutas.FORMULARIO,
            arguments = listOf(navArgument("tipo") { type = NavType.StringType })
        ) { e ->
            if (esSupervisor()) PantallaFormularioFuturo(e.arguments?.getString("tipo").orEmpty()) {
                navController.popBackStack()
            } else PantallaRestringido(alRestringido)
        }
    }
}

/** Cambia de pestaña volviendo a la pantalla de inicio del rol (sin apilar pantallas). */
fun irATab(navController: NavHostController, ruta: String) {
    val home = rutaInicioDeRol()
    navController.navigate(ruta) {
        popUpTo(home) { inclusive = (ruta == home) }
        launchSingleTop = true
    }
}