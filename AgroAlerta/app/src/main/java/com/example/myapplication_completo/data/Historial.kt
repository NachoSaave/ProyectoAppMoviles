package com.example.myapplication_completo.data

import com.example.myapplication_completo.ui.theme.Tono
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class TipoEvento(val etiqueta: String, val tono: Tono) {
    Alerta("Alerta", Tono.Rojo),
    Lectura("Lectura", Tono.Azul),
    Accion("Acción", Tono.Verde)
}

data class EventoHistorial(
    val hora: String,
    val tipo: TipoEvento,
    val titulo: String,
    val detalle: String
)

data class DiaHistorial(val titulo: String, val fecha: String, val eventos: List<EventoHistorial>)

private val LOCALE_CL: Locale = Locale.forLanguageTag("es-CL")

private fun fechaHace(dias: Int): String {
    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -dias) }
    val texto = SimpleDateFormat("EEEE d 'de' MMMM", LOCALE_CL).format(cal.time)
    return texto.replaceFirstChar { it.uppercase() }
}

/**
 * Historial del día. Las lecturas y la bitácora técnica vienen de la base de datos del servidor
 * (copia en Room); las alertas, del registro de alertas de la app.
 */
fun historialPorDia(
    cuarteles: List<CuartelEntity>,
    sensores: List<SensorEntity>,
    eventosTecnicos: List<EventoTecnicoEntity>
): List<DiaHistorial> {
    val hoy = buildList {
        AgroRepositorio.alertas.forEach { a ->
            a.eventos.forEach { e ->
                val tipo = when (e.titulo) {
                    "Alerta generada" -> TipoEvento.Alerta
                    "Notificación enviada", "Escalada a jefatura", "Técnico asignado" -> TipoEvento.Alerta
                    else -> TipoEvento.Accion
                }
                add(EventoHistorial(e.hora, tipo, "${e.titulo} · ${a.id}", "${a.titulo}. ${e.detalle}"))
            }
        }
        // Última lectura guardada de cada estación
        cuarteles.forEach { c ->
            val delCuartel = sensores.filter { it.cuartelId == c.id }
            val hora = delCuartel.mapNotNull { it.horaLectura }.maxOrNull() ?: return@forEach
            val detalle = delCuartel.joinToString(" · ") { "${it.nombre.lowercase()} ${it.valorConUnidad}" }
                .replaceFirstChar { it.uppercase() }
            add(EventoHistorial(hora, TipoEvento.Lectura, "Lectura ${c.estacion}", detalle))
        }
        eventosTecnicos.forEach { e ->
            add(
                EventoHistorial(
                    e.hora, TipoEvento.Accion, "${e.sensorNombre} · ${e.cuartelNombre}",
                    "${e.observacion} (${e.tecnico})"
                )
            )
        }
    }.sortedByDescending { it.hora }

    return listOf(DiaHistorial("Hoy", fechaHace(0), hoy))
}
