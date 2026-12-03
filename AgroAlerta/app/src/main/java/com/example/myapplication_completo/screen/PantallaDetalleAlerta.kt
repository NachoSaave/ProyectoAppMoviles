package com.example.myapplication_completo.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.AvisoFuturaActualizacion
import com.example.myapplication_completo.components.Banner
import com.example.myapplication_completo.components.EncabezadoDetalle
import com.example.myapplication_completo.components.IconoCuadro
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.components.iconoDeAlerta
import com.example.myapplication_completo.components.iconoDeLectura
import com.example.myapplication_completo.data.AgroRepositorio
import com.example.myapplication_completo.data.Alerta
import com.example.myapplication_completo.data.EventoAlerta
import com.example.myapplication_completo.data.Lectura
import com.example.myapplication_completo.data.Severidad
import com.example.myapplication_completo.ui.theme.AgroBorde
import com.example.myapplication_completo.ui.theme.AgroFondo
import com.example.myapplication_completo.ui.theme.AgroNeutroSuave
import com.example.myapplication_completo.ui.theme.AgroRojo
import com.example.myapplication_completo.ui.theme.AgroRojoBorde
import com.example.myapplication_completo.ui.theme.AgroTexto
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerde
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import com.example.myapplication_completo.ui.theme.Tono

@Composable
fun PantallaDetalleAlerta(id: String, onAtras: () -> Unit, onSimularNotificacion: (String) -> Unit = {}) {
    val context = LocalContext.current
    val a = AgroRepositorio.alerta(id)
    var tipoAccion by remember { mutableStateOf("") }
    var textoAccion by remember { mutableStateOf("") }
    var errorAccion by remember { mutableStateOf<String?>(null) }
    var avisoFuturo by remember { mutableStateOf(false) }

    if (a == null) {
        Box(Modifier.fillMaxSize().background(AgroFondo).statusBarsPadding().padding(20.dp)) {
            EncabezadoDetalle("Alerta", "No encontrada", onAtras)
        }
        return
    }

    val critica = a.severidad == Severidad.Critica && !a.atendida
    val colorPrincipal = if (a.severidad == Severidad.Critica) AgroRojo else AgroVerde

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        EncabezadoDetalle(
            titulo = if (a.severidad == Severidad.Critica) "Alerta crítica" else "Alerta ${a.severidad.etiqueta.lowercase()}",
            subtitulo = "${a.categoria} · ${a.id}",
            onAtras = onAtras
        )

        Spacer(Modifier.height(14.dp))
        Banner(AgroIconos.NubeOff, "Sin señal estable · cambios guardados en este dispositivo", Tono.Aviso)

        Spacer(Modifier.height(14.dp))
        Tarjeta(
            modifier = Modifier.fillMaxWidth(),
            colorBorde = if (critica) AgroRojoBorde else AgroBorde,
            acento = if (critica) AgroRojoBorde else null
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Insignia(a.severidad.etiqueta, a.severidad.tono, icono = AgroIconos.Error, tamanoTexto = 13.sp)
                    Insignia(
                        a.estado.etiqueta,
                        if (a.atendida) Tono.Verde else Tono.Ambar,
                        tamanoTexto = 13.sp
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoCuadro(iconoDeAlerta(a.tipo), a.severidad.tono, tamano = 50.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            a.tituloDetalle,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AgroTexto,
                            lineHeight = 24.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text("${a.ubicacionDetalle} · ${a.hora}", fontSize = 13.sp, color = AgroTextoSuave)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(a.descripcion, fontSize = 14.sp, color = AgroTextoSuave, lineHeight = 21.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Lectura de origen", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            a.lecturas.forEach { l ->
                LecturaTile(l, Modifier.weight(1f).fillMaxHeight())
            }
        }

        Spacer(Modifier.height(14.dp))
        HistorialTarjeta(a.eventos)
        Spacer(Modifier.height(14.dp))
        if (a.atendida) {
            Banner(AgroIconos.CheckCirculo, "Esta alerta ya fue ${a.estado.etiqueta.lowercase()}.", Tono.Verde)
        } else {
            Button(
                onClick = {
                    AgroRepositorio.aceptarAlerta(a.id, SesionManager.nombreUsuario)
                    Toast.makeText(context, "Alerta ${a.id} aceptada", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal, contentColor = Color.White)
            ) {
                Icon(AgroIconos.Atendida, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Aceptar alerta", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { onSimularNotificacion(a.id) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(25.dp),
            border = BorderStroke(1.dp, AgroBorde),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = AgroVerde)
        ) {
            Icon(AgroIconos.Campana, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Simular notificación push", fontWeight = FontWeight.Bold)
        }

        // Formulario: registrar la acción tomada
        Spacer(Modifier.height(18.dp))
        Tarjeta(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Registrar acción tomada", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                Spacer(Modifier.height(4.dp))
                Text("Indica qué se hizo para atender esta alerta.", fontSize = 13.sp, color = AgroTextoSuave)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Revisión en terreno", "Equipo activado", "Aviso a jefatura", "Otra").forEach { opcion ->
                        FilterChip(
                            selected = tipoAccion == opcion,
                            onClick = { tipoAccion = opcion; errorAccion = null },
                            label = { Text(opcion) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = textoAccion,
                    onValueChange = { textoAccion = it; errorAccion = null },
                    label = { Text("Descripción de la acción") },
                    placeholder = { Text("Ej.: Se encendió el sistema anti-heladas") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AgroVerde, unfocusedBorderColor = AgroBorde, cursorColor = AgroVerde
                    )
                )
                if (errorAccion != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(errorAccion!!, color = AgroRojo, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (tipoAccion.isBlank() || textoAccion.isBlank()) {
                            errorAccion = "Elige el tipo de acción y describe lo que hiciste."
                        } else {
                            AgroRepositorio.registrarAccion(a.id, "$tipoAccion: ${textoAccion.trim()}", SesionManager.nombreUsuario)
                            tipoAccion = ""
                            textoAccion = ""
                            avisoFuturo = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
                ) {
                    Icon(AgroIconos.NuevaNota, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar acción", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (avisoFuturo) {
        AvisoFuturaActualizacion(
            onCerrar = { avisoFuturo = false },
            detalle = "La acción quedó anotada en este dispositivo, pero aún no se envía al servidor central."
        )
    }
}

@Composable
private fun LecturaTile(l: Lectura, modifier: Modifier = Modifier) {
    val fondo = if (l.destacada) Tono.Rojo.bg else AgroNeutroSuave
    val color = if (l.destacada) Tono.Rojo.fg else AgroTextoSuave
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(iconoDeLectura(l.tipo), null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(l.etiqueta, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color, lineHeight = 15.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            l.valor,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (l.destacada) Tono.Rojo.fg else AgroTexto
        )
    }
}

@Composable
private fun HistorialTarjeta(eventos: List<EventoAlerta>) {
    Tarjeta(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Historial de acciones", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                Text("${eventos.size} eventos", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AgroVerde)
            }
            Spacer(Modifier.height(14.dp))
            eventos.forEachIndexed { i, e ->
                val ultimo = i == eventos.lastIndex
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    // Línea de tiempo
                    Column(
                        modifier = Modifier.width(18.dp).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .padding(top = 4.dp)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(e.tono.fg)
                        )
                        if (!ultimo) {
                            Box(
                                Modifier
                                    .padding(vertical = 2.dp)
                                    .width(2.dp)
                                    .weight(1f)
                                    .background(AgroBorde)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f).padding(bottom = if (ultimo) 0.dp else 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(e.titulo, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                            Text(e.hora, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = e.tono.fg)
                        }
                        Text(e.detalle, fontSize = 13.sp, color = AgroTextoSuave, lineHeight = 18.sp)
                        if (e.autor != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(e.autor, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AgroTextoSuave)
                        }
                    }
                }
            }
        }
    }
}
