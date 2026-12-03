package com.example.myapplication_completo.screen

import android.widget.Toast
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.data.PredioRepositorio
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
fun PantallaBitacoraTecnico() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val eventos by dao.observarEventosTecnicos().collectAsState(initial = emptyList())
    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val todosLosSensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())

    var mostrarDialogo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text("Bitácora técnica", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
        Text("Registro persistente de revisiones y cambios de estado", fontSize = 14.sp, color = AgroTextoSuave)

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { mostrarDialogo = true },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
        ) {
            Icon(Icons.Default.Add, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Registrar nota de mantención", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))
        Text("Movimientos recientes (${eventos.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AgroTexto)
        Spacer(Modifier.height(10.dp))

        eventos.forEach { ev ->
            val estadoEnum = runCatching { EstadoTecnicoSensor.valueOf(ev.estadoNuevo) }
                .getOrDefault(EstadoTecnicoSensor.OK)

            Tarjeta(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Insignia(estadoEnum.etiqueta, estadoEnum.tono, punto = true, tamanoTexto = 11.sp)
                        Text("TEC-${ev.id.toString().padStart(2, '0')} · ${ev.hora}", fontSize = 12.sp, color = AgroTextoSuave)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${ev.sensorNombre} · ${ev.cuartelNombre}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTexto
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(ev.observacion, fontSize = 13.sp, color = AgroTexto)
                    Spacer(Modifier.height(6.dp))
                    Text("Técnico: ${ev.tecnico}", fontSize = 11.sp, color = AgroTextoSuave)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(12.dp))
    }

    if (mostrarDialogo && cuarteles.isNotEmpty()) {
        var cuartelIdSel by remember { mutableStateOf(cuarteles.first().id) }
        var tipoClaveSel by remember { mutableStateOf("humedad") }
        var nota by remember { mutableStateOf("") }

        val cuartelSel = cuarteles.find { it.id == cuartelIdSel } ?: cuarteles.first()
        val sensoresDelCuartel = todosLosSensores.filter { it.cuartelId == cuartelSel.id }

        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            containerColor = Color.White,
            title = { Text("Nueva nota técnica", fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cuartel:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AgroTexto)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        cuarteles.forEach { c ->
                            FilterChip(
                                selected = cuartelIdSel == c.id,
                                onClick = { cuartelIdSel = c.id },
                                label = { Text(c.nombre.removePrefix("Cuartel "), fontSize = 12.sp) }
                            )
                        }
                    }

                    Text("Sensor:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AgroTexto)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        sensoresDelCuartel.forEach { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { tipoClaveSel = s.tipoClave }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = tipoClaveSel == s.tipoClave,
                                    onClick = { tipoClaveSel = s.tipoClave }
                                )
                                Text(s.nombre, fontSize = 13.sp, color = AgroTexto)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nota,
                        onValueChange = { nota = it },
                        label = { Text("Detalle de revisión o reparación") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sensorSel = sensoresDelCuartel.find { it.tipoClave == tipoClaveSel }
                        if (nota.isNotBlank() && sensorSel != null) {
                            val texto = nota.trim()
                            scope.launch {
                                when (val r = PredioRepositorio.registrarNota(context, sensorSel.id, texto)) {
                                    is Resultado.Ok -> { mostrarDialogo = false }
                                    is Resultado.Error -> Toast.makeText(context, r.mensaje, Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
                ) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text("Cancelar", color = AgroTextoSuave)
                }
            }
        )
    }
}