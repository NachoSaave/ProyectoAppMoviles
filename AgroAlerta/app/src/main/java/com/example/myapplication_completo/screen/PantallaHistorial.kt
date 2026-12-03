package com.example.myapplication_completo.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.components.BannerSincronizacion
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.Banner
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.data.historialPorDia
import com.example.myapplication_completo.ui.theme.*

/** Eventos recientes (alertas, lecturas y acciones) agrupados por día. */
@Composable
fun PantallaHistorial() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).predioDao() }
    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val sensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())
    val eventosTecnicos by dao.observarEventosTecnicos().collectAsState(initial = emptyList())
    val dias = historialPorDia(cuarteles, sensores, eventosTecnicos)

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text("Historial", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
        Text("Eventos de hoy: lecturas, bitácora técnica y alertas", fontSize = 14.sp, color = AgroTextoSuave)
        Spacer(Modifier.height(14.dp))
        BannerSincronizacion()

        dias.forEach { dia ->
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(dia.titulo, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                Text("${dia.fecha} · ${dia.eventos.size} eventos", fontSize = 12.sp, color = AgroTextoSuave)
            }
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 14.dp)) {
                    dia.eventos.forEachIndexed { i, e ->
                        if (i > 0) HorizontalDivider(color = AgroBorde)
                        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.Top) {
                            Text(e.hora, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AgroTextoSuave, modifier = Modifier.width(46.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Insignia(e.tipo.etiqueta, e.tipo.tono, tamanoTexto = 11.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(e.titulo, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto, modifier = Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(e.detalle, fontSize = 13.sp, color = AgroTextoSuave, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
