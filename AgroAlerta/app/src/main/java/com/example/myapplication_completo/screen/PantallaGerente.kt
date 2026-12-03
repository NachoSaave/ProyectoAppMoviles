package com.example.myapplication_completo.screen

import com.example.myapplication_completo.components.CargandoPredio
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.IconoCuadro
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.data.AgroRepositorio
import com.example.myapplication_completo.data.EstadoTecnicoSensor
import com.example.myapplication_completo.data.SensorEntity
import com.example.myapplication_completo.nav.Rutas
import com.example.myapplication_completo.ui.theme.AgroBorde
import com.example.myapplication_completo.ui.theme.AgroFondo
import com.example.myapplication_completo.ui.theme.AgroRojo
import com.example.myapplication_completo.ui.theme.AgroTexto
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerde
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import com.example.myapplication_completo.ui.theme.Tono
import java.util.Locale

private fun prioridadNovedad(sensor: SensorEntity): Int = when {
    sensor.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR -> 0
    sensor.estadoMedicion == "Crítico" -> 1
    sensor.estadoTecnicoEnum == EstadoTecnicoSensor.EN_MANTENCION -> 2
    sensor.estadoMedicion == "Advertencia" -> 3
    else -> 4
}

/** Resumen ejecutivo del predio para el Gerente, consumido íntegramente desde Room. */
@Composable
fun PantallaGerente(
    navController: NavHostController,
    nombreGerente: String
) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val sensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())
    val actuadores by dao.observarTodosLosActuadores().collectAsState(initial = emptyList())
    val eventosTecnicos by dao.observarEventosTecnicos().collectAsState(initial = emptyList())

    if (cuarteles.isEmpty()) {
        CargandoPredio()
        return
    }

    val novedadesActivas = sensores
        .filter { it.estadoMedicion != "Operativo" || it.estadoTecnicoEnum != EstadoTecnicoSensor.OK }
        .sortedBy { prioridadNovedad(it) }

    val hayCriticos = novedadesActivas.any {
        it.estadoMedicion == "Crítico" || it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR
    }

    val sensoresOk = sensores.count { it.estadoTecnicoEnum == EstadoTecnicoSensor.OK }
    val actuadoresActivos = actuadores.count { it.estado == "Activa" || it.estado == "Encendida" }
    val superficieTotal = cuarteles.sumOf {
        it.superficie.replace("ha", "").trim().replace(",", ".").toDoubleOrNull() ?: 0.0
    }
    val textoSuperficie = "${String.format(Locale.US, "%.1f", superficieTotal).replace('.', ',')} ha"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Encabezado ejecutivo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Resumen Ejecutivo",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AgroVerdeOscuro
                )
                Text(
                    text = "$nombreGerente · Gerente general",
                    fontSize = 14.sp,
                    color = AgroTextoSuave
                )
            }
            Insignia(
                texto = if (hayCriticos) "Atención" else "Operativo",
                tono = if (hayCriticos) Tono.Rojo else Tono.Verde,
                punto = true,
                tamanoTexto = 13.sp
            )
        }

        // Tarjeta ancha: Alertas Activas del predio
        Spacer(Modifier.height(16.dp))
        val tonoAlertas = when {
            hayCriticos -> Tono.Rojo
            novedadesActivas.isNotEmpty() -> Tono.Aviso
            else -> Tono.Verde
        }
        Tarjeta(
            modifier = Modifier.fillMaxWidth(),
            onClick = { navController.navigate(Rutas.ALERTAS_PREDIO) }
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoCuadro(
                        icono = if (novedadesActivas.isEmpty()) AgroIconos.CheckCirculo else AgroIconos.Alertas,
                        tono = tonoAlertas,
                        tamano = 46.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Alertas Activas",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AgroTexto
                        )
                        Text(
                            text = "Novedades y eventos en cuarteles",
                            fontSize = 13.sp,
                            color = AgroTextoSuave
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Ver alertas del predio",
                        tint = AgroTextoSuave,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${novedadesActivas.size}",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (hayCriticos) AgroRojo else AgroVerdeOscuro
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.padding(bottom = 4.dp)) {
                        Text(
                            text = if (novedadesActivas.size == 1) "activa" else "activas",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroTexto
                        )
                        Text(
                            text = "en el predio",
                            fontSize = 12.sp,
                            color = AgroTextoSuave
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = AgroBorde.copy(alpha = 0.6f))
                Spacer(Modifier.height(10.dp))

                val principal = novedadesActivas.firstOrNull()
                if (principal != null) {
                    val cuartelPrincipal = cuarteles.find { it.id == principal.cuartelId }
                    val detallePrincipal = if (principal.estadoTecnicoEnum != EstadoTecnicoSensor.OK) {
                        "${principal.nombre} (${principal.estadoTecnicoEnum.etiqueta})"
                    } else {
                        "${principal.nombre}: ${principal.valorConUnidad} (${principal.estadoMedicion})"
                    }
                    Text(
                        text = "Última novedad: $detallePrincipal",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTexto,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${cuartelPrincipal?.nombre ?: principal.cuartelId} · ${cuartelPrincipal?.estacion ?: "-"} · Toca para ver detalle",
                        fontSize = 12.sp,
                        color = AgroTextoSuave
                    )
                } else {
                    Text(
                        text = "Todos los parámetros y sensores operando dentro de rango.",
                        fontSize = 13.sp,
                        color = AgroTextoSuave
                    )
                }
            }
        }

        // Indicadores consolidados desde SQLite
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiPredioCard(
                titulo = "Sensores OK",
                valor = "$sensoresOk/${sensores.size}",
                subtitulo = "Operativos",
                modifier = Modifier.weight(1f)
            )
            KpiPredioCard(
                titulo = "Actuadores",
                valor = "$actuadoresActivos/${actuadores.size}",
                subtitulo = "En marcha",
                modifier = Modifier.weight(1f)
            )
            KpiPredioCard(
                titulo = "Superficie",
                valor = textoSuperficie,
                subtitulo = "${cuarteles.size} cuarteles",
                modifier = Modifier.weight(1f)
            )
        }

        // Estado por cuartel y cultivo desde Room
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Estado por cuartel y cultivo",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AgroTexto
        )
        Spacer(Modifier.height(10.dp))

        cuarteles.forEach { c ->
            val sensoresCuartel = sensores.filter { it.cuartelId == c.id }
            val actuadoresCuartel = actuadores.filter { it.cuartelId == c.id }
            val activosEnCuartel = actuadoresCuartel.count { it.estado == "Activa" || it.estado == "Encendida" }

            val tieneCritico = sensoresCuartel.any {
                it.estadoMedicion == "Crítico" || it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR
            }
            val tieneAtencion = sensoresCuartel.any {
                it.estadoMedicion == "Advertencia" || it.estadoTecnicoEnum == EstadoTecnicoSensor.EN_MANTENCION
            }

            val (etiquetaCuartel, tonoCuartel) = when {
                tieneCritico -> "Crítico" to Tono.Rojo
                tieneAtencion -> "Advertencia" to Tono.Aviso
                else -> "Operativo" to Tono.Verde
            }

            val temp = sensoresCuartel.find { it.tipoClave == "temperatura" }?.valorConUnidad ?: "--"
            val suelo = sensoresCuartel.find { it.tipoClave == "humedad" }?.valorConUnidad ?: "--"
            val estanque = sensoresCuartel.find { it.tipoClave == "estanque" }?.valorConUnidad ?: "--"

            Tarjeta(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    AgroRepositorio.cuartelSeleccionadoId = c.id
                    navController.navigate(Rutas.INICIO)
                }
            ) {
                Column(Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${c.nombre} · ${c.cultivo}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AgroTexto
                            )
                            Text(
                                text = "${c.sector} (${c.superficie}) · Estación ${c.estacion}",
                                fontSize = 12.sp,
                                color = AgroTextoSuave
                            )
                        }
                        Insignia(etiquetaCuartel, tonoCuartel, punto = true, tamanoTexto = 12.sp)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Temp: $temp", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AgroTexto)
                        Text("Suelo: $suelo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AgroTexto)
                        Text("Estanque: $estanque", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AgroTexto)
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Equipos activos: $activosEnCuartel/${actuadoresCuartel.size} · Caudal nominal: ${c.caudal} L/min",
                        fontSize = 12.sp,
                        color = AgroTextoSuave
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Últimas intervenciones técnicas registradas en SQLite
        if (eventosTecnicos.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Última actividad técnica",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgroTexto
            )
            Spacer(Modifier.height(10.dp))

            eventosTecnicos.take(2).forEach { ev ->
                val estadoEnum = runCatching { EstadoTecnicoSensor.valueOf(ev.estadoNuevo) }
                    .getOrDefault(EstadoTecnicoSensor.OK)
                Tarjeta(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ev.sensorNombre} · ${ev.cuartelNombre}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AgroTexto
                            )
                            Insignia(estadoEnum.etiqueta, estadoEnum.tono, punto = true, tamanoTexto = 11.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(ev.observacion, fontSize = 12.sp, color = AgroTextoSuave)
                        Spacer(Modifier.height(4.dp))
                        Text("${ev.tecnico} · ${ev.hora}", fontSize = 11.sp, color = AgroTextoSuave)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun KpiPredioCard(
    titulo: String,
    valor: String,
    subtitulo: String,
    modifier: Modifier = Modifier
) {
    Tarjeta(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(titulo, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AgroTextoSuave)
            Spacer(Modifier.height(4.dp))
            Text(valor, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
            Spacer(Modifier.height(2.dp))
            Text(subtitulo, fontSize = 11.sp, color = AgroTextoSuave)
        }
    }
}