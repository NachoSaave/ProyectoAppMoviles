package com.example.myapplication_completo.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.remote.ActuadorRemoto
import com.example.myapplication_completo.remote.ApiException
import com.example.myapplication_completo.remote.CuartelRemoto
import com.example.myapplication_completo.remote.EventoTecnicoRemoto
import com.example.myapplication_completo.remote.PredioApi
import com.example.myapplication_completo.remote.SensorRemoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.coroutineContext

/** Cada cuánto se vuelve a pedir el predio al servidor. */
const val INTERVALO_SINCRONIZACION_MS = 4000L

enum class EstadoConexion { Conectando, EnLinea, SinConexion, SinSesion }

data class EstadoSincronizacion(
    val conexion: EstadoConexion = EstadoConexion.Conectando,
    /** Hora (HH:mm:ss) de la última foto del predio recibida desde el servidor. */
    val ultimaSincronizacion: String? = null,
    val mensaje: String? = null
)

/**
 * Trae sensores, lecturas, actuadores y bitácora desde el backend (base de datos SQL)
 * y deja una copia en Room para que las pantallas la observen.
 * Si no hay conexión, las pantallas siguen mostrando la última copia recibida (con aviso).
 */
object PredioSincronizador {

    var estado by mutableStateOf(EstadoSincronizacion())
        private set

    private val mutex = Mutex()

    /** Bucle de sincronización: se lanza una vez al abrir la app y sigue mientras la app esté viva. */
    suspend fun ejecutar(context: Context) {
        while (coroutineContext.isActive) {
            sincronizarAhora(context)
            delay(INTERVALO_SINCRONIZACION_MS)
        }
    }

    /** Pide la foto completa del predio y la guarda en Room. Devuelve true si se pudo. */
    suspend fun sincronizarAhora(context: Context): Boolean = withContext(Dispatchers.IO) {
        val token = SesionManager.token
        if (token == null) {
            estado = estado.copy(
                conexion = EstadoConexion.SinSesion,
                mensaje = "Inicia sesión con conexión al servidor para ver los datos del predio."
            )
            return@withContext false
        }
        mutex.withLock {
            try {
                val predio = PredioApi.predio(token)
                val eventos = PredioApi.eventosTecnicos(token)
                AppDatabase.getInstance(context).predioDao().reemplazarPredio(
                    cuarteles = predio.cuarteles.map { it.aEntidad() },
                    sensores = predio.sensores.map { it.aEntidad() },
                    actuadores = predio.actuadores.map { it.aEntidad() },
                    eventos = eventos.map { it.aEntidad() }
                )
                estado = EstadoSincronizacion(EstadoConexion.EnLinea, horaSegundos(System.currentTimeMillis()), null)
                true
            } catch (e: ApiException) {
                estado = estado.copy(
                    conexion = if (e.codigo == 401) EstadoConexion.SinSesion else EstadoConexion.SinConexion,
                    mensaje = e.message
                )
                false
            } catch (e: IOException) {
                estado = estado.copy(
                    conexion = EstadoConexion.SinConexion,
                    mensaje = "Sin conexión con el servidor."
                )
                false
            } catch (e: Exception) {
                estado = estado.copy(conexion = EstadoConexion.SinConexion, mensaje = "Respuesta inesperada del servidor.")
                false
            }
        }
    }
}

/**
 * Cambios hechos desde la app. Se envían primero al servidor; solo si la base de datos los acepta
 * se refresca la copia local. Sin conexión no se guarda nada "a medias" en el teléfono.
 */
object PredioRepositorio {

    suspend fun cambiarEstadoTecnico(
        context: Context,
        sensorId: String,
        nuevoEstado: EstadoTecnicoSensor,
        observacion: String? = null
    ): Resultado<Unit> = enviar(context) { token ->
        PredioApi.cambiarEstadoTecnico(token, sensorId, nuevoEstado.name, observacion)
    }

    suspend fun registrarNota(context: Context, sensorId: String, observacion: String): Resultado<Unit> =
        enviar(context) { token -> PredioApi.registrarNota(token, sensorId, observacion.trim()) }

    suspend fun cambiarEstadoActuador(context: Context, actuadorId: String, nuevoEstado: String): Resultado<Unit> =
        enviar(context) { token -> PredioApi.cambiarEstadoActuador(token, actuadorId, nuevoEstado) }

    private suspend fun enviar(context: Context, accion: (String) -> Unit): Resultado<Unit> =
        withContext(Dispatchers.IO) {
            val token = SesionManager.token
                ?: return@withContext Resultado.Error("Necesitas conexión con el servidor para guardar cambios.")
            try {
                accion(token)
                PredioSincronizador.sincronizarAhora(context)
                Resultado.Ok(Unit)
            } catch (e: ApiException) {
                Resultado.Error(e.message ?: "El servidor rechazó el cambio.")
            } catch (e: IOException) {
                Resultado.Error("Sin conexión con el servidor. El cambio no se guardó.")
            }
        }
}

// ───────────── Conversión servidor → Room ─────────────

private fun hora(millis: Long?): String? =
    millis?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it)) }

private fun horaSegundos(millis: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(millis))

private fun CuartelRemoto.aEntidad() = CuartelEntity(
    id = id, nombre = nombre, cultivo = cultivo, sector = sector,
    superficie = superficie, estacion = estacion, caudal = caudal
)

private fun SensorRemoto.aEntidad() = SensorEntity(
    id = id,
    cuartelId = cuartelId,
    tipoClave = tipoClave,
    nombre = nombre,
    valorNumerico = valor,
    unidad = unidad,
    estadoMedicion = estadoMedicion,
    estadoTecnico = estadoTecnico,
    horaActualizacion = hora(estadoTecnicoEn),
    actualizadoPor = estadoTecnicoPor,
    horaLectura = hora(lecturaEn),
    serie = serie.joinToString(";")
)

private fun ActuadorRemoto.aEntidad() = ActuadorEntity(
    id = id, cuartelId = cuartelId, tipo = tipo, nombre = nombre,
    detalle = detalle, estado = estado, tono = tono
)

private fun EventoTecnicoRemoto.aEntidad() = EventoTecnicoEntity(
    id = id.toInt(),
    cuartelId = cuartelId,
    cuartelNombre = cuartelNombre,
    sensorNombre = sensorNombre,
    tipoClave = tipoClave,
    estadoAnterior = estadoAnterior,
    estadoNuevo = estadoNuevo,
    observacion = observacion,
    hora = hora(creadoEn) ?: "--:--",
    tecnico = tecnico
)
