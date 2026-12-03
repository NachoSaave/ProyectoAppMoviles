package com.example.myapplication_completo.screen

import android.widget.Toast
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.data.PredioRepositorio
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.Banner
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

@Composable
fun PantallaMantencionTecnico(onAbrirSensor: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val todosLosSensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())

    val pendientes = todosLosSensores
        .filter { it.estadoTecnicoEnum != EstadoTecnicoSensor.OK }
        .sortedBy { it.estadoTecnicoEnum != EstadoTecnicoSensor.ERROR }

    val totalError = pendientes.count { it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR }
    val totalMantencion = pendientes.count { it.estadoTecnicoEnum == EstadoTecnicoSensor.EN_MANTENCION }

    fun cambiarEstadoEnBD(sensor: SensorEntity, cuartelNombre: String, nuevoEstado: EstadoTecnicoSensor) {
        // El servidor guarda el nuevo estado y el registro en la bitácora; la lista se refresca desde allá.
        scope.launch {
            val r = PredioRepositorio.cambiarEstadoTecnico(context, sensor.id, nuevoEstado)
            if (r is Resultado.Error) {
                Toast.makeText(context, r.mensaje, Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text("Fallas y Mantención", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
        Text("Equipos que requieren revisión en terreno", fontSize = 14.sp, color = AgroTextoSuave)

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Tarjeta(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, null, tint = AgroRojo, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Con error", fontSize = 12.sp, color = AgroTextoSuave)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("$totalError", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AgroRojo)
                }
            }
            Tarjeta(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Build, null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("En mantención", fontSize = 12.sp, color = AgroTextoSuave)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("$totalMantencion", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD97706))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        if (pendientes.isEmpty()) {
            Banner(
                icono = AgroIconos.CheckCirculo,
                texto = "Todos los sensores de los 3 cuarteles están operativos (OK).",
                tono = Tono.Verde
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Si detectas una falla o inicias mantención en un equipo, cámbialo desde la pestaña Sensores y aparecerá aquí automáticamente.",
                fontSize = 13.sp,
                color = AgroTextoSuave
            )
        } else {
            Text(
                text = "Sensores pendientes (${pendientes.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AgroTexto
            )
            Spacer(Modifier.height(10.dp))

            pendientes.forEach { sensor ->
                val cuartel = cuarteles.find { it.id == sensor.cuartelId }
                val cuartelNombre = cuartel?.nombre ?: sensor.cuartelId
                val estado = sensor.estadoTecnicoEnum

                Tarjeta(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        AgroRepositorio.cuartelSeleccionadoId = sensor.cuartelId
                        onAbrirSensor(sensor.tipoClave)
                    }
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoCuadro(iconoDeSensorPorClave(sensor.tipoClave), estado.tono, tamano = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "${sensor.nombre} · $cuartelNombre",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AgroTexto
                                )
                                Text(
                                    text = buildString {
                                        append("Estación ${cuartel?.estacion ?: "-"}")
                                        if (sensor.horaActualizacion != null) {
                                            append(" · Reportado ${sensor.horaActualizacion}")
                                        }
                                    },
                                    fontSize = 12.sp,
                                    color = AgroTextoSuave
                                )
                            }
                            Insignia(estado.etiqueta, estado.tono, punto = true, tamanoTexto = 11.sp)
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (estado == EstadoTecnicoSensor.ERROR) {
                                OutlinedButton(
                                    onClick = {
                                        cambiarEstadoEnBD(sensor, cuartelNombre, EstadoTecnicoSensor.EN_MANTENCION)
                                    },
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFFD97706))
                                ) {
                                    Text(
                                        "Iniciar mantención",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    cambiarEstadoEnBD(sensor, cuartelNombre, EstadoTecnicoSensor.OK)
                                },
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Marcar OK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}