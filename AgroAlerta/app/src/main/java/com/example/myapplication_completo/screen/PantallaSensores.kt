package com.example.myapplication_completo.screen

import com.example.myapplication_completo.components.CargandoPredio
import android.widget.Toast
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.data.PredioRepositorio
import com.example.myapplication_completo.components.BannerSincronizacion
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.auth.RolUsuario
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.Banner
import com.example.myapplication_completo.components.FiltroChip
import com.example.myapplication_completo.components.IconoCuadro
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.data.*
import com.example.myapplication_completo.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Gestión técnica de sensores (Técnico) y monitoreo de lecturas (Supervisor/Gerente) desde Room. */
@Composable
fun PantallaSensores(onAbrirSensor: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val todosLosSensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())

    var cuartelSeleccionadoId by remember { mutableStateOf(AgroRepositorio.cuartelSeleccionadoId) }
    val cuartel = cuarteles.find { it.id == cuartelSeleccionadoId } ?: cuarteles.firstOrNull()

    if (cuartel == null) {
        CargandoPredio()
        return
    }

    val sensores = todosLosSensores.filter { it.cuartelId == cuartel.id }
    val esTecnico = SesionManager.usuarioActual?.rol == RolUsuario.TECNICO

    val tituloPantalla = if (esTecnico) "Estado de sensores" else "Lecturas de sensores"
    val etiquetaRol = when (SesionManager.usuarioActual?.rol) {
        RolUsuario.TECNICO -> "Técnico de campo"
        RolUsuario.SUPERVISOR -> "Supervisor"
        RolUsuario.GERENTE -> "Gerente (consulta)"
        null -> ""
    }

    val totalOk = sensores.count { it.estadoTecnicoEnum == EstadoTecnicoSensor.OK }
    val totalMantencion = sensores.count { it.estadoTecnicoEnum == EstadoTecnicoSensor.EN_MANTENCION }
    val totalError = sensores.count { it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR }

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text(tituloPantalla, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
        Text(
            "${SesionManager.nombreUsuario} ·$etiquetaRol",
            color = AgroTextoSuave,
            fontSize = 14.sp
        )

        if (!esTecnico) {
            Spacer(Modifier.height(14.dp))
            BannerSincronizacion()
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            cuarteles.forEach { c ->
                val sensoresCuartel = todosLosSensores.filter { it.cuartelId == c.id }
                val conteoChip = if (esTecnico) {
                    sensoresCuartel.count { it.estadoTecnicoEnum != EstadoTecnicoSensor.OK }
                } else {
                    sensoresCuartel.count { it.estadoMedicion != "Operativo" }
                }

                FiltroChip(
                    texto = c.nombre.removePrefix("Cuartel "),
                    conteo = conteoChip,
                    seleccionado = c.id == cuartel.id,
                    onClick = {
                        cuartelSeleccionadoId = c.id
                        AgroRepositorio.cuartelSeleccionadoId = c.id
                    }
                )
            }
        }
        Text(
            text = if (esTecnico)
                "El número indica sensores en mantención o con error."
            else
                "El número indica sensores con advertencia o críticos.",
            fontSize = 12.sp,
            color = AgroTextoSuave,
            modifier = Modifier.padding(top = 6.dp)
        )

        // Resumen del estado técnico del cuartel
        Spacer(Modifier.height(12.dp))
        Tarjeta(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = "Estado técnico · ${cuartel.nombre}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgroTexto
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Insignia("OK: $totalOk", Tono.Verde, punto = true, tamanoTexto = 12.sp)
                    Insignia("Mantención: $totalMantencion", Tono.Aviso, punto = true, tamanoTexto = 12.sp)
                    Insignia("Error: $totalError", Tono.Rojo, punto = true, tamanoTexto = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        sensores.forEach { sensor ->
            if (esTecnico) {
                FilaSensorTecnico(
                    sensor = sensor,
                    onAbrirDetalle = { onAbrirSensor(sensor.tipoClave) },
                    onSeleccionarEstado = { nuevoEstado ->
                        // Se guarda en la base del servidor (sensor + bitácora técnica) y luego se refresca.
                        scope.launch {
                            val r = PredioRepositorio.cambiarEstadoTecnico(context, sensor.id, nuevoEstado)
                            if (r is Resultado.Error) {
                                Toast.makeText(context, r.mensaje, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                )
            } else {
                FilaSensorLectura(
                    sensor = sensor,
                    onClick = { onAbrirSensor(sensor.tipoClave) }
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** Vista centrada en funcionalidad y diagnóstico de hardware para el Técnico. */
@Composable
private fun FilaSensorTecnico(
    sensor: SensorEntity,
    onAbrirDetalle: () -> Unit,
    onSeleccionarEstado: (EstadoTecnicoSensor) -> Unit
) {
    val estadoActual = sensor.estadoTecnicoEnum

    Tarjeta(modifier = Modifier.fillMaxWidth(), onClick = onAbrirDetalle) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCuadro(iconoDeSensorPorClave(sensor.tipoClave), estadoActual.tono, tamano = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = sensor.nombre,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTexto,
                        fontSize = 16.sp
                    )
                    Text(
                        text = buildString {
                            append(estadoActual.descripcion)
                            if (sensor.horaActualizacion != null) {
                                append(" · ${sensor.horaActualizacion}")
                            }
                        },
                        fontSize = 12.sp,
                        color = AgroTextoSuave
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Lectura ref.: ${sensor.valorConUnidad}",
                        fontSize = 11.sp,
                        color = AgroTextoSuave
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Insignia(estadoActual.etiqueta, estadoActual.tono, punto = true, tamanoTexto = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Detalle", fontSize = 12.sp, color = AgroVerde, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = AgroBorde.copy(alpha = 0.6f))
            Spacer(Modifier.height(10.dp))

            Text(
                text = "Cambiar estado operativo:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = AgroTextoSuave
            )
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EstadoTecnicoSensor.entries.forEach { opcion ->
                    val seleccionado = estadoActual == opcion
                    val colorActivo = when (opcion) {
                        EstadoTecnicoSensor.OK -> AgroVerde
                        EstadoTecnicoSensor.EN_MANTENCION -> Color(0xFFD97706)
                        EstadoTecnicoSensor.ERROR -> AgroRojo
                    }
                    val textoCorto = when (opcion) {
                        EstadoTecnicoSensor.OK -> "OK"
                        EstadoTecnicoSensor.EN_MANTENCION -> "Mantención"
                        EstadoTecnicoSensor.ERROR -> "Error"
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clickable { onSeleccionarEstado(opcion) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (seleccionado) colorActivo else AgroFondo,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (seleccionado) colorActivo else AgroBorde
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (seleccionado) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                text = textoCorto,
                                fontSize = 12.sp,
                                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                                color = if (seleccionado) Color.White else AgroTexto,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Vista de monitoreo con métricas destacadas para Supervisor y Gerente. */
@Composable
private fun FilaSensorLectura(
    sensor: SensorEntity,
    onClick: () -> Unit
) {
    val estadoTecnico = sensor.estadoTecnicoEnum

    Tarjeta(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCuadro(iconoDeSensorPorClave(sensor.tipoClave), sensor.tonoMedicion, tamano = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(sensor.nombre, fontWeight = FontWeight.Bold, color = AgroTexto, fontSize = 15.sp)
                    Text(sensor.valorConUnidad, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Insignia(sensor.estadoMedicion, sensor.tonoMedicion, punto = true)
                    Spacer(Modifier.height(6.dp))
                    Text("Ver detalle", fontSize = 12.sp, color = AgroVerde, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = AgroBorde.copy(alpha = 0.6f))
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                val iconoEstado = when (estadoTecnico) {
                    EstadoTecnicoSensor.OK -> Icons.Default.CheckCircle
                    EstadoTecnicoSensor.EN_MANTENCION -> Icons.Default.Build
                    EstadoTecnicoSensor.ERROR -> Icons.Default.Warning
                }
                Icon(
                    imageVector = iconoEstado,
                    contentDescription = null,
                    tint = AgroTextoSuave,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Equipo:", fontSize = 12.sp, color = AgroTextoSuave)
                Spacer(Modifier.width(6.dp))
                Insignia(
                    texto = estadoTecnico.etiqueta,
                    tono = estadoTecnico.tono,
                    punto = true,
                    tamanoTexto = 11.sp
                )
            }
        }
    }
}

fun iconoDeSensorPorClave(clave: String) = when (clave) {
    "humedad" -> AgroIconos.HumedadSuelo
    "temperatura" -> AgroIconos.Temperatura
    "radiacion" -> AgroIconos.Radiacion
    "estanque" -> AgroIconos.Estanque
    "caudal" -> AgroIconos.Caudal
    else -> AgroIconos.Sensores
}

fun iconoDeSensor(tipo: TipoSensor) = iconoDeSensorPorClave(tipo.clave)