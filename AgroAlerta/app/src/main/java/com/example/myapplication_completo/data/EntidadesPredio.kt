package com.example.myapplication_completo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication_completo.ui.theme.Tono
import java.util.Locale

// Estas tablas de Room son solo una copia local de lo que devuelve el backend (base de datos SQL).
// Las llena PredioSincronizador; las pantallas las observan y nunca escriben en ellas directamente.

@Entity(tableName = "cuarteles")
data class CuartelEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val cultivo: String,
    val sector: String,
    val superficie: String,
    val estacion: String,
    val caudal: Int
)

@Entity(tableName = "sensores")
data class SensorEntity(
    @PrimaryKey val id: String, // ej: "norte_humedad"
    val cuartelId: String,
    val tipoClave: String,      // "humedad", "temperatura", "radiacion", "estanque", "caudal"
    val nombre: String,
    val valorNumerico: Double,
    val unidad: String,
    val estadoMedicion: String, // "Operativo", "Advertencia", "Crítico"
    val estadoTecnico: String,  // "OK", "EN_MANTENCION", "ERROR"
    val horaActualizacion: String? = null, // hora del último cambio de estado técnico
    val actualizadoPor: String? = null,
    val horaLectura: String? = null,       // hora de la última lectura guardada en el servidor
    val serie: String = ""                 // últimas lecturas del servidor, separadas por ';'
) {
    /** Serie de tendencia (más antigua → más nueva) tal como viene de la tabla "lecturas". */
    val serieValores: List<Float>
        get() = serie.split(';').mapNotNull { it.toFloatOrNull() }

    val valorConUnidad: String
        get() = if (unidad == "°C") {
            "${String.format(Locale.US, "%.1f", valorNumerico).replace('.', ',')} $unidad"
        } else {
            "${valorNumerico.toInt()} $unidad"
        }

    val estadoTecnicoEnum: EstadoTecnicoSensor
        get() = runCatching { EstadoTecnicoSensor.valueOf(estadoTecnico) }
            .getOrDefault(EstadoTecnicoSensor.OK)

    val tonoMedicion: Tono
        get() = when (estadoMedicion) {
            "Crítico" -> Tono.Rojo
            "Advertencia" -> Tono.Aviso
            else -> Tono.Verde
        }
}

@Entity(tableName = "actuadores")
data class ActuadorEntity(
    @PrimaryKey val id: String,
    val cuartelId: String,
    val tipo: String,    // "valvula", "bomba", "antihelada"
    val nombre: String,
    val detalle: String,
    val estado: String,  // "Activa", "Encendida", "En espera", "Apagada"
    val tono: String     // "Verde", "Aviso", "Azul", "Rojo"
) {
    val tonoEnum: Tono
        get() = when (tono) {
            "Verde" -> Tono.Verde
            "Aviso" -> Tono.Aviso
            "Azul" -> Tono.Azul
            "Rojo" -> Tono.Rojo
            else -> Tono.Verde
        }
}

@Entity(tableName = "eventos_tecnicos")
data class EventoTecnicoEntity(
    @PrimaryKey val id: Int, // mismo id que en la base del servidor
    val cuartelId: String,
    val cuartelNombre: String,
    val sensorNombre: String,
    val tipoClave: String,
    val estadoAnterior: String,
    val estadoNuevo: String,
    val observacion: String,
    val hora: String,
    val tecnico: String
)