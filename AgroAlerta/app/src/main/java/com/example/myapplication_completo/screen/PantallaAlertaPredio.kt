package com.example.myapplication_completo.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.Banner
import com.example.myapplication_completo.components.IconoCuadro
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.data.AgroRepositorio
import com.example.myapplication_completo.data.EstadoTecnicoSensor
import com.example.myapplication_completo.nav.Rutas
import com.example.myapplication_completo.ui.theme.AgroFondo
import com.example.myapplication_completo.ui.theme.AgroTexto
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import com.example.myapplication_completo.ui.theme.Tono

@Composable
fun PantallaAlertasPredio(navController: NavHostController) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val sensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())

    val novedades = sensores
        .filter { it.estadoMedicion != "Operativo" || it.estadoTecnicoEnum != EstadoTecnicoSensor.OK }
        .sortedBy {
            when {
                it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR -> 0
                it.estadoMedicion == "Crítico" -> 1
                it.estadoTecnicoEnum == EstadoTecnicoSensor.EN_MANTENCION -> 2
                else -> 3
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = AgroVerdeOscuro
                )
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text(
                    text = "Alertas del Predio",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AgroVerdeOscuro
                )
                Text(
                    text = "${novedades.size} novedades activas en el servidor",
                    fontSize = 13.sp,
                    color = AgroTextoSuave
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        if (novedades.isEmpty()) {
            Banner(
                icono = AgroIconos.CheckCirculo,
                texto = "No hay alertas críticas, advertencias ni fallas técnicas activas en el predio.",
                tono = Tono.Verde
            )
        } else {
            novedades.forEach { s ->
                val cuartel = cuarteles.find { it.id == s.cuartelId }
                val esFallaTecnica = s.estadoTecnicoEnum != EstadoTecnicoSensor.OK

                val (etiqueta, tono) = if (esFallaTecnica) {
                    s.estadoTecnicoEnum.etiqueta to s.estadoTecnicoEnum.tono
                } else {
                    s.estadoMedicion to s.tonoMedicion
                }

                val descripcion = if (esFallaTecnica) {
                    "${s.estadoTecnicoEnum.descripcion} · Lectura ref.: ${s.valorConUnidad}"
                } else {
                    "Lectura registrada: ${s.valorConUnidad} · Equipo técnico: ${s.estadoTecnicoEnum.etiqueta}"
                }

                Tarjeta(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        AgroRepositorio.cuartelSeleccionadoId = s.cuartelId
                        navController.navigate(Rutas.sensor(s.tipoClave))
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconoCuadro(iconoDeSensorPorClave(s.tipoClave), tono, tamano = 46.dp)
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${s.nombre} · ${cuartel?.nombre ?: s.cuartelId}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AgroTexto
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = descripcion,
                                fontSize = 12.sp,
                                color = AgroTextoSuave
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Estación ${cuartel?.estacion ?: "-"} · ${cuartel?.cultivo ?: ""}",
                                fontSize = 11.sp,
                                color = AgroTextoSuave
                            )
                        }
                        Insignia(etiqueta, tono, punto = true, tamanoTexto = 11.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}