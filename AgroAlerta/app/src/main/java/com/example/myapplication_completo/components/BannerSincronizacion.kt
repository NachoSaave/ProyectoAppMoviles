package com.example.myapplication_completo.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication_completo.data.EstadoConexion
import com.example.myapplication_completo.data.PredioSincronizador
import com.example.myapplication_completo.ui.theme.AgroFondo
import com.example.myapplication_completo.ui.theme.AgroVerde
import com.example.myapplication_completo.ui.theme.Tono

/** Muestra de dónde vienen los datos: el servidor en línea, o la última copia recibida si no hay conexión. */
@Composable
fun BannerSincronizacion() {
    val estado = PredioSincronizador.estado
    val ultima = estado.ultimaSincronizacion
    when (estado.conexion) {
        EstadoConexion.EnLinea ->
            Banner(AgroIconos.NubeOk, "Base de datos del servidor · actualizado $ultima", Tono.Verde)
        EstadoConexion.Conectando ->
            Banner(AgroIconos.NubeOk, "Conectando con el servidor…", Tono.Azul)
        EstadoConexion.SinConexion, EstadoConexion.SinSesion -> Banner(
            AgroIconos.NubeOff,
            (estado.mensaje ?: "Sin conexión con el servidor.") +
                if (ultima != null) " Mostrando datos recibidos a las $ultima." else "",
            Tono.Aviso
        )
    }
}

/** Pantalla de espera mientras llega la primera foto del predio desde el servidor. */
@Composable
fun CargandoPredio() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (PredioSincronizador.estado.conexion == EstadoConexion.Conectando ||
            PredioSincronizador.estado.conexion == EstadoConexion.EnLinea
        ) {
            CircularProgressIndicator(color = AgroVerde)
            Spacer(Modifier.height(16.dp))
        }
        BannerSincronizacion()
    }
}
