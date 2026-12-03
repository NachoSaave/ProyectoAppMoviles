package com.example.myapplication_completo.nav

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.ui.theme.AgroBorde
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import com.example.myapplication_completo.ui.theme.AgroVerdeSuave

private data class ItemNav(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector,
    val iconoActivo: ImageVector
)

private val resumen = ItemNav(Rutas.INICIO_GERENTE, "Resumen", Icons.Outlined.BarChart, Icons.Filled.BarChart)
private val inicio = ItemNav(Rutas.INICIO, "Inicio", AgroIconos.Inicio, AgroIconos.InicioActivo)
private val sensores = ItemNav(Rutas.SENSORES, "Sensores", AgroIconos.Sensores, AgroIconos.SensoresActivo)
private val alertas = ItemNav(Rutas.ALERTAS, "Alertas", AgroIconos.Alertas, AgroIconos.AlertasActivo)
private val fallasTecnico = ItemNav(Rutas.ALERTAS, "Fallas", AgroIconos.Alertas, AgroIconos.AlertasActivo)
private val historial = ItemNav(Rutas.HISTORIAL, "Historial", AgroIconos.Historial, AgroIconos.HistorialActivo)
private val bitacoraTecnico = ItemNav(Rutas.HISTORIAL, "Bitácora", AgroIconos.Historial, AgroIconos.HistorialActivo)
private val perfil = ItemNav(Rutas.PERFIL, "Perfil", AgroIconos.Perfil, AgroIconos.PerfilActivo)

/** Qué pestaña corresponde a una ruta (las pantallas de detalle pertenecen a su sección). */
private fun pestanaDe(ruta: String?): String? = when {
    ruta == null -> null
    ruta == Rutas.INICIO_GERENTE || ruta == Rutas.ALERTAS_PREDIO -> Rutas.INICIO_GERENTE
    ruta == Rutas.INICIO -> Rutas.INICIO
    ruta.startsWith("sensor") -> Rutas.SENSORES
    ruta.startsWith("alerta") -> Rutas.ALERTAS
    ruta == Rutas.HISTORIAL -> Rutas.HISTORIAL
    ruta == Rutas.PERFIL || ruta.startsWith("formulario") -> Rutas.PERFIL
    ruta == Rutas.RESTRINGIDO -> Rutas.RESTRINGIDO
    else -> null // login, registro y notificación a pantalla completa
}

@Composable
fun BarraNavegacion(rutaActual: String?, navController: NavHostController) {
    val pestana = pestanaDe(rutaActual) ?: return

    val items = when {
        esTecnico() -> listOf(sensores, fallasTecnico, bitacoraTecnico, perfil)
        esGerente() -> listOf(inicio, resumen, alertas, historial, perfil)
        else -> listOf(inicio, alertas, historial, perfil)
    }

    Column {
        HorizontalDivider(color = AgroBorde)
        NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
            items.forEach { item ->
                val seleccionado = pestana == item.ruta
                NavigationBarItem(
                    selected = seleccionado,
                    onClick = { irATab(navController, item.ruta) },
                    icon = {
                        Icon(
                            imageVector = if (seleccionado) item.iconoActivo else item.icono,
                            contentDescription = item.etiqueta,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.etiqueta,
                            fontSize = if (items.size > 4) 11.sp else 12.sp,
                            maxLines = 1,
                            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AgroVerdeOscuro,
                        selectedTextColor = AgroVerdeOscuro,
                        indicatorColor = AgroVerdeSuave,
                        unselectedIconColor = AgroTextoSuave,
                        unselectedTextColor = AgroTextoSuave
                    )
                )
            }
        }
    }
}