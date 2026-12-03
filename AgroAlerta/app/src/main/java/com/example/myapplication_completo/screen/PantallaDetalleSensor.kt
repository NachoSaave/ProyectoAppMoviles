package com.example.myapplication_completo.screen

import com.example.myapplication_completo.components.CargandoPredio
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.components.EncabezadoDetalle
import com.example.myapplication_completo.components.GraficoLinea
import com.example.myapplication_completo.components.IconoCuadro
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.data.AgroRepositorio
import com.example.myapplication_completo.data.EstadoTecnicoSensor
import com.example.myapplication_completo.ui.theme.*

private fun rangoNormalPorClave(clave: String): String = when (clave) {
    "humedad" -> "24 % – 36 %"
    "temperatura" -> "4,0 °C – 26,0 °C"
    "radiacion" -> "200 – 850 W/m²"
    "estanque" -> "55 % – 95 %"
    "caudal" -> "80 – 145 L/min"
    else -> "Rango operativo estándar"
}

private fun descripcionSensorPorClave(clave: String): String = when (clave) {
    "humedad" -> "Sonda capacitiva radicular a 30 cm de profundidad para control de riego."
    "temperatura" -> "Termistor ambiental con escudo antirradiación para alerta temprana de heladas."
    "radiacion" -> "Piranómetro solar para cálculo de evapotranspiración del cultivo."
    "estanque" -> "Sensor ultrasónico de nivel en acumulador principal de riego."
    "caudal" -> "Caudalímetro electromagnético en matriz de impulsión del sector."
    else -> "Sensor telemétrico conectado a estación de campo ASTI."
}

@Composable
fun PantallaDetalleSensor(tipoClave: String, onAtras: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val todosLosSensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())

    val cuartel = cuarteles.find { it.id == AgroRepositorio.cuartelSeleccionadoId } ?: cuarteles.firstOrNull()

    if (cuartel == null) {
        CargandoPredio()
        return
    }

    val sensor = todosLosSensores.find { it.cuartelId == cuartel.id && it.tipoClave == tipoClave }

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        EncabezadoDetalle(sensor?.nombre ?: "Sensor", "${cuartel.nombre} · ${cuartel.estacion}", onAtras)
        Spacer(Modifier.height(16.dp))

        if (sensor == null) {
            Text("Sensor no encontrado en la base de datos.", color = AgroTextoSuave)
            return@Column
        }

        val (etiquetaEstado, tonoEstado) = when (sensor.estadoTecnicoEnum) {
            EstadoTecnicoSensor.ERROR -> "Error" to Tono.Rojo
            EstadoTecnicoSensor.EN_MANTENCION -> "Mantención" to Tono.Aviso
            EstadoTecnicoSensor.OK -> sensor.estadoMedicion to sensor.tonoMedicion
        }

        // Serie de tendencia: últimas lecturas guardadas en la tabla "lecturas" del servidor
        val serieTendencia = sensor.serieValores

        Tarjeta(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconoCuadro(iconoDeSensorPorClave(sensor.tipoClave), tonoEstado, tamano = 54.dp)
                    Insignia(etiquetaEstado, tonoEstado, punto = true, tamanoTexto = 13.sp)
                }
                Spacer(Modifier.height(14.dp))
                Text(sensor.valorConUnidad, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${descripcionSensorPorClave(sensor.tipoClave)} (${sensor.estadoTecnicoEnum.descripcion}).",
                    fontSize = 14.sp,
                    color = AgroTextoSuave,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Tarjeta(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Tendencia reciente", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                Spacer(Modifier.height(10.dp))
                if (serieTendencia.size >= 2) {
                    GraficoLinea(puntos = serieTendencia, color = tonoEstado.fg)
                    Text("Últimas ${serieTendencia.size} lecturas guardadas en el servidor", fontSize = 12.sp, color = AgroTextoSuave)
                } else {
                    Text("Aún no hay suficientes lecturas guardadas para graficar.", fontSize = 13.sp, color = AgroTextoSuave)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Tarjeta(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                FilaDato("Rango normal", rangoNormalPorClave(sensor.tipoClave))
                HorizontalDivider(color = AgroBorde)
                FilaDato("Estado hardware", sensor.estadoTecnicoEnum.etiqueta)
                HorizontalDivider(color = AgroBorde)
                FilaDato("Estación", cuartel.estacion)
                HorizontalDivider(color = AgroBorde)
                FilaDato("Cultivo", "${cuartel.cultivo} · ${cuartel.superficie}")
                HorizontalDivider(color = AgroBorde)
                FilaDato("Última lectura", sensor.horaLectura ?: "Sin lecturas")
                HorizontalDivider(color = AgroBorde)
                FilaDato("Origen", "Base de datos del servidor")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, fontSize = 14.sp, color = AgroTextoSuave)
        Text(valor, fontSize = 14.sp, color = AgroTexto, fontWeight = FontWeight.Bold)
    }
}