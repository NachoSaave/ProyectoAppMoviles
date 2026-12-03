package com.example.myapplication_completo.screen

import com.example.myapplication_completo.components.CargandoPredio
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.auth.RolUsuario
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.AlertaItem
import com.example.myapplication_completo.components.Banner
import com.example.myapplication_completo.components.BotonCampana
import com.example.myapplication_completo.components.IconoCuadro
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.MetricaTarjeta
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.components.TituloSeccion
import com.example.myapplication_completo.components.iconoDeEquipo
import com.example.myapplication_completo.data.AgroRepositorio
import com.example.myapplication_completo.data.PredioRepositorio
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.components.BannerSincronizacion
import android.widget.Toast
import com.example.myapplication_completo.data.EstadoTecnicoSensor
import com.example.myapplication_completo.data.SensorEntity
import com.example.myapplication_completo.ui.theme.AgroFondo
import com.example.myapplication_completo.ui.theme.AgroTexto
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerde
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import com.example.myapplication_completo.ui.theme.Tono
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.myapplication_completo.data.TipoEquipo

private fun saludo(): String {
    val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hora < 12 -> "Buen día"
        hora < 20 -> "Buenas tardes"
        else -> "Buenas noches"
    }
}

private fun iconoPorClaveSensor(clave: String): ImageVector = when (clave) {
    "humedad" -> AgroIconos.HumedadSuelo
    "temperatura" -> AgroIconos.Temperatura
    "radiacion" -> AgroIconos.Radiacion
    "estanque" -> AgroIconos.Estanque
    "caudal" -> AgroIconos.Caudal
    else -> AgroIconos.Sensores
}

/** Estado del predio: lecturas en vivo, alerta activa y actuadores desde Room. */
@Composable
fun PantallaInicio(
    onAbrirAlertas: () -> Unit,
    onAbrirAlerta: (String) -> Unit,
    onAbrirSensor: (String) -> Unit,
    onAbrirResumen: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val usuario = SesionManager.usuarioActual
    var cuartelSeleccionadoId by remember { mutableStateOf(AgroRepositorio.cuartelSeleccionadoId) }
    var elegirCuartel by remember { mutableStateOf(false) }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val todosLosSensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())
    val cuartel = cuarteles.find { it.id == cuartelSeleccionadoId } ?: cuarteles.firstOrNull()

    if (cuartel == null) {
        CargandoPredio()
        return
    }

    val sensores by dao.observarSensoresPorCuartel(cuartel.id).collectAsState(initial = emptyList())
    val actuadores by dao.observarActuadoresPorCuartel(cuartel.id).collectAsState(initial = emptyList())
    val activas = AgroRepositorio.activas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Agrícola FRUTIS", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
                Text("Estado del predio", fontSize = 14.sp, color = AgroTextoSuave)
            }
            BotonCampana(onAbrirAlertas)
        }

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("${saludo()}, ${SesionManager.primerNombre}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                Text("${usuario?.cargo ?: "Operaciones"} · ${usuario?.rol?.etiqueta ?: "Supervisor"}", fontSize = 14.sp, color = AgroTextoSuave)
            }
            val hayCriticos = sensores.any {
                it.estadoMedicion == "Crítico" || it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR
            }
            Insignia(
                if (hayCriticos) "Atención" else "Operativo",
                if (hayCriticos) Tono.Rojo else Tono.Verde,
                punto = true,
                tamanoTexto = 13.sp
            )
        }

        Spacer(Modifier.height(14.dp))
        BannerSincronizacion()

        // Acceso rápido al Resumen Ejecutivo para el Gerente
        if (usuario?.rol == RolUsuario.GERENTE) {
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onAbrirResumen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AgroVerde,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Ver resumen ejecutivo del predio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        // Cuartel actual + Cambiar
        Spacer(Modifier.height(16.dp))
        Tarjeta(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconoCuadro(AgroIconos.Planta, Tono.Verde, tamano = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(cuartel.nombre, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                    Text("${cuartel.cultivo} · ${cuartel.superficie} · ${cuartel.estacion}", fontSize = 13.sp, color = AgroTextoSuave)
                }
                TextButton(onClick = { elegirCuartel = true }) {
                    Text("Cambiar", color = AgroVerde, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Alerta activa
        Spacer(Modifier.height(20.dp))
        TituloSeccion(texto = "Alerta activa", accion = "Ver todas", onAccion = onAbrirAlertas, insigniaConteo = activas.size)
        Spacer(Modifier.height(10.dp))
        val principal = activas.firstOrNull()
        if (principal != null) {
            AlertaItem(principal, principal.tituloInicio, principal.origenInicio, onClick = { onAbrirAlerta(principal.id) })
        } else {
            Banner(AgroIconos.CheckCirculo, "Sin alertas activas. Todo en orden.", Tono.Verde)
        }

        // Lecturas guardadas en la base de datos del servidor
        Spacer(Modifier.height(20.dp))
        TituloSeccion(texto = "Lecturas de sensores", accion = "Servidor · cada 4 s")
        Spacer(Modifier.height(10.dp))
        sensores.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fila.forEach { s -> MetricaSensor(s, Modifier.weight(1f)) { onAbrirSensor(s.tipoClave) } }
                if (fila.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }

        // Actuadores desde la base de datos del servidor (tocar para cambiar su estado allá)
        Spacer(Modifier.height(8.dp))
        Tarjeta(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Válvulas, bombas y anti-heladas",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTexto
                    )
                }
                Text(
                    "Toca un equipo para cambiar su estado operativo",
                    fontSize = 12.sp,
                    color = AgroTextoSuave
                )

                actuadores.forEach { e ->
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val estaInactivo = e.estado == "Apagada" || e.estado == "En espera"
                                val esAntihelada = e.tipo == "antihelada"

                                val nuevoEstado = when {
                                    estaInactivo && esAntihelada -> "Encendida"
                                    estaInactivo -> "Activa"
                                    esAntihelada -> "En espera"
                                    else -> "Apagada"
                                }
                                // Se guarda en la base del servidor; la lista se refresca con lo que quedó guardado.
                                scope.launch {
                                    val r = PredioRepositorio.cambiarEstadoActuador(context, e.id, nuevoEstado)
                                    if (r is Resultado.Error) {
                                        Toast.makeText(context, r.mensaje, Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoCuadro(iconoDeEquipo(tipoEquipoDesdeClave(e.tipo)), e.tonoEnum, tamano = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.nombre, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                            Text(e.detalle, fontSize = 13.sp, color = AgroTextoSuave)
                        }
                        Insignia(e.estado, e.tonoEnum, tamanoTexto = 13.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (elegirCuartel) {
        AlertDialog(
            onDismissRequest = { elegirCuartel = false },
            title = { Text("Elegir cuartel", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column {
                    cuarteles.forEach { c ->
                        val seleccionado = c.id == cuartel.id
                        val sensoresCuartel = todosLosSensores.filter { it.cuartelId == c.id }
                        val tieneCritico = sensoresCuartel.any {
                            it.estadoMedicion == "Crítico" || it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR
                        }
                        val tieneAtencion = sensoresCuartel.any {
                            it.estadoMedicion == "Advertencia" || it.estadoTecnicoEnum == EstadoTecnicoSensor.EN_MANTENCION
                        }

                        val (etiquetaEstado, tonoEstado) = when {
                            seleccionado -> "Actual" to Tono.Azul
                            tieneCritico -> "Crítico" to Tono.Rojo
                            tieneAtencion -> "Atención" to Tono.Aviso
                            else -> "Operativo" to Tono.Verde
                        }

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    cuartelSeleccionadoId = c.id
                                    AgroRepositorio.cuartelSeleccionadoId = c.id
                                    elegirCuartel = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(c.nombre, fontWeight = FontWeight.Bold, color = AgroTexto)
                                Text("${c.cultivo} · ${c.estacion}", fontSize = 13.sp, color = AgroTextoSuave)
                            }
                            Insignia(etiquetaEstado, tonoEstado)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { elegirCuartel = false }) {
                    Text("Cerrar", color = AgroVerde, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun MetricaSensor(s: SensorEntity, modifier: Modifier, onClick: () -> Unit) {
    val (etiquetaEstado, tonoEstado) = when (s.estadoTecnicoEnum) {
        EstadoTecnicoSensor.ERROR -> "Error" to Tono.Rojo
        EstadoTecnicoSensor.EN_MANTENCION -> "Mantención" to Tono.Aviso
        EstadoTecnicoSensor.OK -> s.estadoMedicion to s.tonoMedicion
    }

    MetricaTarjeta(
        icono = iconoPorClaveSensor(s.tipoClave),
        tonoIcono = tonoEstado,
        etiqueta = s.nombre,
        valor = s.valorConUnidad,
        estado = etiquetaEstado,
        tonoEstado = tonoEstado,
        modifier = modifier.clickable(onClick = onClick),
        compacta = true
    )
}

private fun tipoEquipoDesdeClave(clave: String): TipoEquipo =
    TipoEquipo.entries.find {
        it.name.replace("_", "").startsWith(clave.take(4), ignoreCase = true)
    } ?: TipoEquipo.entries.first()