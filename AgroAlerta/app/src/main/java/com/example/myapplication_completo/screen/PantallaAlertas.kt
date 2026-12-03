package com.example.myapplication_completo.screen

import com.example.myapplication_completo.components.BannerSincronizacion
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.Banner
import com.example.myapplication_completo.components.FiltroChip
import com.example.myapplication_completo.components.IconoCuadro
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.data.AgroRepositorio
import com.example.myapplication_completo.data.EstadoTecnicoSensor
import com.example.myapplication_completo.data.Severidad
import com.example.myapplication_completo.ui.theme.AgroFondo
import com.example.myapplication_completo.ui.theme.AgroTexto
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import com.example.myapplication_completo.ui.theme.Tono

private data class AlertaRoomItem(
    val idRuta: String,
    val cuartelId: String,
    val severidad: Severidad,
    val titulo: String,
    val subtitulo: String,
    val ubicacion: String,
    val atendida: Boolean
)

@Composable
fun PantallaAlertas(onAbrirAlerta: (String) -> Unit) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val sensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())
    val eventosTecnicos by dao.observarEventosTecnicos().collectAsState(initial = emptyList())

    // Construye las alertas directamente desde sensores y bitácora almacenados en SQLite
    val alertasSensores = sensores.mapNotNull { s ->
        val cuartel = cuarteles.find { it.id == s.cuartelId }
        val ubicacion = "${cuartel?.nombre ?: s.cuartelId} · ${cuartel?.estacion ?: "-"}"

        when {
            s.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR -> AlertaRoomItem(
                idRuta = "a1",
                cuartelId = s.cuartelId,
                severidad = Severidad.Critica,
                titulo = "Falla de hardware: ${s.nombre}",
                subtitulo = "${s.estadoTecnicoEnum.descripcion} · Lectura: ${s.valorConUnidad}",
                ubicacion = ubicacion,
                atendida = false
            )
            s.estadoMedicion == "Crítico" -> AlertaRoomItem(
                idRuta = "a1",
                cuartelId = s.cuartelId,
                severidad = Severidad.Critica,
                titulo = "${s.nombre} en nivel crítico (${s.valorConUnidad})",
                subtitulo = "Parámetro fuera de umbral operativo · Requiere acción inmediata",
                ubicacion = ubicacion,
                atendida = false
            )
            s.estadoTecnicoEnum == EstadoTecnicoSensor.EN_MANTENCION -> AlertaRoomItem(
                idRuta = "a2",
                cuartelId = s.cuartelId,
                severidad = Severidad.Advertencia,
                titulo = "${s.nombre} en mantención",
                subtitulo = "Equipo en revisión técnica · ${s.horaActualizacion ?: "En curso"}",
                ubicacion = ubicacion,
                atendida = false
            )
            s.estadoMedicion == "Advertencia" -> AlertaRoomItem(
                idRuta = "a2",
                cuartelId = s.cuartelId,
                severidad = Severidad.Advertencia,
                titulo = "${s.nombre} con advertencia (${s.valorConUnidad})",
                subtitulo = "Tendencia cercana al límite del cultivo (${cuartel?.cultivo ?: ""})",
                ubicacion = ubicacion,
                atendida = false
            )
            else -> null
        }
    }

    val alertasInformativas = eventosTecnicos.take(5).map { ev ->
        val resuelta = ev.estadoNuevo == EstadoTecnicoSensor.OK.name
        AlertaRoomItem(
            idRuta = "a3",
            cuartelId = ev.cuartelId,
            severidad = Severidad.Informativa,
            titulo = "Bitácora: ${ev.sensorNombre}",
            subtitulo = "${ev.observacion} (${ev.tecnico})",
            ubicacion = "${ev.cuartelNombre} · ${ev.hora}",
            atendida = resuelta
        )
    }

    val todas = (alertasSensores + alertasInformativas).sortedBy { it.atendida }

    var filtro by remember { mutableStateOf<Severidad?>(null) }
    val lista = if (filtro == null) todas else todas.filter { it.severidad == filtro }
    fun activasDe(s: Severidad) = todas.count { it.severidad == s && !it.atendida }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text("Alertas", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
        Text("Filtradas por gravedad · Base de datos del servidor", fontSize = 14.sp, color = AgroTextoSuave)

        Spacer(Modifier.height(14.dp))
        BannerSincronizacion()

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResumenTile(AgroIconos.Error, Severidad.Critica.tono, activasDe(Severidad.Critica), "Críticas")
            ResumenTile(AgroIconos.Advertencia, Severidad.Advertencia.tono, activasDe(Severidad.Advertencia), "Advertencias")
            ResumenTile(AgroIconos.Info, Severidad.Informativa.tono, activasDe(Severidad.Informativa), "Informativas")
        }
        Text("Sin atender por gravedad", fontSize = 12.sp, color = AgroTextoSuave, modifier = Modifier.padding(top = 6.dp))

        Spacer(Modifier.height(14.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FiltroChip(
                texto = "Todas",
                conteo = todas.size,
                seleccionado = filtro == null,
                onClick = { filtro = null }
            )
            Severidad.entries.forEach { s ->
                FiltroChip(
                    texto = s.plural,
                    conteo = todas.count { it.severidad == s },
                    seleccionado = filtro == s,
                    onClick = { filtro = s }
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Las sin atender aparecen primero", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AgroTexto)

        Spacer(Modifier.height(10.dp))
        if (lista.isEmpty()) {
            Text("No hay alertas en esta vista.", color = AgroTextoSuave, fontSize = 14.sp, modifier = Modifier.padding(vertical = 24.dp))
        }
        lista.forEach { a ->
            val icono = when (a.severidad) {
                Severidad.Critica -> AgroIconos.Error
                Severidad.Advertencia -> AgroIconos.Advertencia
                Severidad.Informativa -> AgroIconos.Info
            }
            Tarjeta(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    AgroRepositorio.cuartelSeleccionadoId = a.cuartelId
                    onAbrirAlerta(a.idRuta)
                }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconoCuadro(icono, a.severidad.tono, tamano = 44.dp)
                    Column(Modifier.weight(1f)) {
                        Text(a.titulo, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                        Spacer(Modifier.height(2.dp))
                        Text(a.subtitulo, fontSize = 12.sp, color = AgroTextoSuave)
                        Spacer(Modifier.height(4.dp))
                        Text(a.ubicacion, fontSize = 11.sp, color = AgroTextoSuave)
                    }
                    Insignia(
                        texto = if (a.atendida) "Atendida" else "Activa",
                        tono = if (a.atendida) Tono.Verde else a.severidad.tono,
                        punto = true,
                        tamanoTexto = 11.sp
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RowScope.ResumenTile(icono: ImageVector, tono: Tono, cantidad: Int, etiqueta: String) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(tono.bg)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = tono.fg, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(cantidad.toString(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = tono.fg)
        }
        Spacer(Modifier.height(2.dp))
        Text(etiqueta, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tono.fg, maxLines = 1)
    }
}