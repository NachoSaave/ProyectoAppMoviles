package com.example.myapplication_completo.data

import com.example.myapplication_completo.ui.theme.Tono
import java.util.Locale

private val LOCALE_CL: Locale = Locale.forLanguageTag("es-CL")

/** Formatea con coma decimal: 6.2 -> "6,2". */
fun Double.coma(decimales: Int = 1): String =
    String.format(LOCALE_CL, "%.${decimales}f", this)

// ───────────────────────── Cuarteles ─────────────────────────

enum class TipoEquipo { Electrovalvulas, Bomba, AntiHeladas }

// ───────────────────────── Alertas ─────────────────────────

enum class Severidad(val etiqueta: String, val plural: String, val tono: Tono) {
    Critica("Crítica", "Críticas", Tono.Rojo),
    Advertencia("Advertencia", "Advertencias", Tono.Ambar),
    Informativa("Informativa", "Informativas", Tono.Azul)
}

enum class EstadoAlerta(val etiqueta: String, val tono: Tono) {
    SinAtender("Sin atender", Tono.Rojo),
    Escalada("Escalada", Tono.Rojo),
    EnRevision("En revisión", Tono.Ambar),
    Aceptada("Aceptada", Tono.Verde),
    Atendida("Atendida", Tono.Verde)
}

enum class TipoAlerta { Helada, Estanque, Fuga, Presion, Sensor }

enum class TipoLectura { Temperatura, Umbral, HumedadRelativa, Nivel, Caudal, Presion }

data class Lectura(
    val etiqueta: String,
    val valor: String,
    val tipo: TipoLectura,
    val destacada: Boolean = false
)

data class EventoAlerta(
    val titulo: String,
    val detalle: String,
    val hora: String,
    val autor: String?,
    val tono: Tono
)

data class Alerta(
    val id: String,
    val tipo: TipoAlerta,
    val severidad: Severidad,
    val estado: EstadoAlerta,
    val hora: String,
    // Vista de lista
    val titulo: String,
    val ubicacion: String,
    // Vista resumida del inicio
    val tituloInicio: String = titulo,
    val origenInicio: String = ubicacion,
    // Vista de detalle
    val categoria: String,
    val tituloDetalle: String = titulo,
    val ubicacionDetalle: String = ubicacion,
    val descripcion: String,
    val lecturas: List<Lectura>,
    val eventos: List<EventoAlerta>
) {
    val atendida get() = estado == EstadoAlerta.Atendida || estado == EstadoAlerta.Aceptada
}
