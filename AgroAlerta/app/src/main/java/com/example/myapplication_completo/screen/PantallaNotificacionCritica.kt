package com.example.myapplication_completo.screen

import android.Manifest
import android.content.pm.PackageManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.data.EstadoTecnicoSensor
import com.example.myapplication_completo.data.NotificacionAlertaHelper
import com.example.myapplication_completo.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun PantallaNotificacionCritica(onVolver: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).predioDao() }

    val cuarteles by dao.observarCuarteles().collectAsState(initial = emptyList())
    val sensores by dao.observarTodosLosSensores().collectAsState(initial = emptyList())

    // Toma la novedad más crítica desde SQLite
    val sensorCritico = sensores.firstOrNull {
        it.estadoTecnicoEnum == EstadoTecnicoSensor.ERROR || it.estadoMedicion == "Crítico"
    } ?: sensores.firstOrNull {
        it.estadoMedicion != "Operativo" || it.estadoTecnicoEnum != EstadoTecnicoSensor.OK
    } ?: sensores.firstOrNull()

    val cuartelAfectado = cuarteles.find { it.id == sensorCritico?.cuartelId }

    val tituloAlerta = if (sensorCritico != null) {
        "Alerta crítica: ${sensorCritico.nombre} (${cuartelAfectado?.nombre ?: "Predio"})"
    } else {
        "Alerta crítica en Agrícola FRUTIS"
    }

    val cuerpoMensaje = if (sensorCritico != null) {
        val motivo = if (sensorCritico.estadoTecnicoEnum != EstadoTecnicoSensor.OK) {
            "equipo reportado en estado ${sensorCritico.estadoTecnicoEnum.etiqueta}"
        } else {
            "lectura fuera de rango (${sensorCritico.valorConUnidad} · ${sensorCritico.estadoMedicion})"
        }
        "AGROALERTA ASTI: ${cuartelAfectado?.nombre ?: "Cuartel"} (${cuartelAfectado?.estacion ?: "EST-01"}) presenta $motivo. Destinatario: ${SesionManager.nombreUsuario} (${SesionManager.usuarioActual?.rol?.etiqueta ?: "Usuario"})."
    } else {
        "AGROALERTA ASTI: Revisión requerida en el sistema de monitoreo del predio."
    }

    val textoVozLlamada = if (sensorCritico != null) {
        "Llamada de emergencia de Agrícola Frutis. Atención ${SesionManager.primerNombre}. " +
                "En ${cuartelAfectado?.nombre ?: "el predio"}, el sensor de ${sensorCritico.nombre} " +
                "registra ${sensorCritico.valorConUnidad} en estado ${sensorCritico.estadoMedicion}. " +
                "Por favor revisar de inmediato."
    } else {
        "Llamada de emergencia de Agrícola Frutis. Se ha detectado una alerta activa en el predio."
    }

    // 0 = Modo Mensaje, 1 = Modo Llamada
    var modoSeleccionado by remember { mutableIntStateOf(0) }
    var mensajeEnviadoConfirmado by remember { mutableStateOf(false) }

    // Estados de llamada simulada
    var llamadaContestada by remember { mutableStateOf(false) }
    var llamadaFinalizada by remember { mutableStateOf(false) }
    var segundosLlamada by remember { mutableIntStateOf(0) }

    val launcherPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            NotificacionAlertaHelper.enviarNotificacionMensaje(context, tituloAlerta, cuerpoMensaje)
            mensajeEnviadoConfirmado = true
        }
    }

    fun dispararMensaje() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            launcherPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            NotificacionAlertaHelper.enviarNotificacionMensaje(context, tituloAlerta, cuerpoMensaje)
            mensajeEnviadoConfirmado = true
        }
    }

    // Síntesis de voz (TextToSpeech) para reproducir el reporte al contestar la llamada
    var ttsListo by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale("es", "CL")
                ttsListo = true
            }
        }
        engine
    }

    // Tono de llamada entrante
    val ringtone: Ringtone? = remember {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            RingtoneManager.getRingtone(context, uri)
        }.getOrNull()
    }

    // Control de tono y temporizador cuando se activa la pestaña Llamada
    LaunchedEffect(modoSeleccionado, llamadaContestada, llamadaFinalizada) {
        if (modoSeleccionado == 1 && !llamadaContestada && !llamadaFinalizada) {
            runCatching { ringtone?.play() }
        } else {
            runCatching { if (ringtone?.isPlaying == true) ringtone.stop() }
        }

        if (modoSeleccionado == 1 && llamadaContestada && !llamadaFinalizada) {
            if (ttsListo) {
                tts?.speak(textoVozLlamada, TextToSpeech.QUEUE_FLUSH, null, "alerta_llamada")
            }
            while (true) {
                delay(1000L)
                segundosLlamada++
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { ringtone?.stop() }
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (modoSeleccionado == 1) Color(0xFF102A20) else AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = if (modoSeleccionado == 1) Color.White else AgroVerdeOscuro
                )
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text(
                    text = "Centro de Alertas",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (modoSeleccionado == 1) Color.White else AgroVerdeOscuro
                )
                Text(
                    text = "${SesionManager.nombreUsuario} · ${SesionManager.usuarioActual?.rol?.etiqueta ?: ""}",
                    fontSize = 13.sp,
                    color = if (modoSeleccionado == 1) Color.White.copy(alpha = 0.75f) else AgroTextoSuave
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Selector de canal: Mensaje o Llamada
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    modoSeleccionado = 0
                    llamadaContestada = false
                    llamadaFinalizada = false
                    segundosLlamada = 0
                },
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (modoSeleccionado == 0) AgroVerde else Color.White.copy(alpha = 0.15f),
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Email, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Mensaje", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    modoSeleccionado = 1
                    llamadaContestada = false
                    llamadaFinalizada = false
                    segundosLlamada = 0
                },
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (modoSeleccionado == 1) AgroRojo else Color.White,
                    contentColor = if (modoSeleccionado == 1) Color.White else AgroTexto
                )
            ) {
                Icon(Icons.Default.Call, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Llamada", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(20.dp))

        if (modoSeleccionado == 0) {
            // ───── VISTA 1: ALERTA POR MENSAJE (SMS / NOTIFICACIÓN PUSH) ─────
            val horaActual = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }

            Tarjeta(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, null, tint = AgroRojo, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("SMS / Notificación Push", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = AgroTexto)
                        }
                        Insignia("Recibido · $horaActual", Tono.Rojo, punto = true, tamanoTexto = 11.sp)
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = AgroBorde.copy(alpha = 0.6f))
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = tituloAlerta,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroVerdeOscuro
                    )
                    Spacer(Modifier.height(8.dp))

                    Surface(
                        color = AgroFondo,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = cuerpoMensaje,
                            fontSize = 14.sp,
                            color = AgroTexto,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { dispararMensaje() },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Notifications, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Enviar notificación al teléfono", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    if (mensajeEnviadoConfirmado) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Notificación enviada a la barra de estado del dispositivo.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroVerde,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            // ───── VISTA 2: ALERTA POR LLAMADA ENTRANTE DE EMERGENCIA ─────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(AgroRojo.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Central AgroAlerta ASTI",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))

                val subtituloLlamada = when {
                    llamadaFinalizada -> "Llamada finalizada"
                    llamadaContestada -> "En llamada · 00:${segundosLlamada.toString().padStart(2, '0')}"
                    else -> "Llamada de emergencia entrante..."
                }
                Text(
                    text = subtituloLlamada,
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Spacer(Modifier.height(24.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = if (llamadaContestada) "Mensaje de voz en curso:" else "Motivo de llamada:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (llamadaContestada) "\"$textoVozLlamada\"" else tituloAlerta,
                            fontSize = 15.sp,
                            color = Color.White,
                            lineHeight = 21.sp
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))
                if (!llamadaFinalizada) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Colgar / Rechazar
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    tts?.stop()
                                    llamadaFinalizada = true
                                },
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(AgroRojo)
                            ) {
                                Icon(Icons.Default.Close, "Colgar", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(if (llamadaContestada) "Colgar" else "Rechazar", color = Color.White, fontSize = 13.sp)
                        }

                        // Contestar (solo si aún no se contesta)
                        if (!llamadaContestada) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(
                                    onClick = { llamadaContestada = true },
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(AgroVerde)
                                ) {
                                    Icon(Icons.Default.Call, "Contestar", tint = Color.White, modifier = Modifier.size(32.dp))
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("Contestar", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            llamadaContestada = false
                            llamadaFinalizada = false
                            segundosLlamada = 0
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Volver a simular llamada", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}