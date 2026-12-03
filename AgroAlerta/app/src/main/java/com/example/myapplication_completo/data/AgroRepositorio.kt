package com.example.myapplication_completo.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myapplication_completo.ui.theme.Tono
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Estado de navegación y alertas de demostración en memoria.
 * Sensores, lecturas y actuadores NO están aquí: vienen de la base de datos del servidor
 * (ver PredioSincronizador).
 */
object AgroRepositorio {

    val alertas = mutableStateListOf<Alerta>().apply { addAll(alertasIniciales()) }

    /**
     * Cuartel que se está mirando (se cambia con el botón "Cambiar" del inicio).
     * Vacío = el primero que entregue la base de datos.
     */
    var cuartelSeleccionadoId by mutableStateOf("")

    fun alerta(id: String?): Alerta? = alertas.firstOrNull { it.id == id }

    // ───────── Alertas derivadas ─────────
    private val ordenUrgencia = compareBy<Alerta>(
        { it.atendida },
        { it.severidad.ordinal }
    ).thenByDescending { it.hora }

    val activas: List<Alerta> get() = alertas.filter { !it.atendida }.sortedWith(ordenUrgencia)
    val atendidas: List<Alerta> get() = alertas.filter { it.atendida }.sortedWith(ordenUrgencia)
    val todas: List<Alerta> get() = alertas.sortedWith(ordenUrgencia)

    // ───────── Acciones (se guardan localmente) ─────────
    fun horaActual(): String = SimpleDateFormat("HH:mm", Locale.US).format(Date())

    private fun actualizar(id: String, cambio: (Alerta) -> Alerta) {
        val i = alertas.indexOfFirst { it.id == id }
        if (i >= 0) alertas[i] = cambio(alertas[i])
    }

    fun registrarAccion(id: String, texto: String, autor: String) {
        val evento = EventoAlerta(
            titulo = "Acción registrada",
            detalle = texto,
            hora = horaActual(),
            autor = "$autor · guardado local",
            tono = Tono.Verde
        )
        actualizar(id) { it.copy(eventos = it.eventos + evento) }
    }

    fun aceptarAlerta(id: String, autor: String) {
        val evento = EventoAlerta(
            titulo = "Alerta aceptada",
            detalle = "Aceptada desde la app. El turno se hace cargo.",
            hora = horaActual(),
            autor = "$autor · guardado local",
            tono = Tono.Verde
        )
        actualizar(id) { it.copy(estado = EstadoAlerta.Aceptada, eventos = it.eventos + evento) }
    }

    fun marcarAtendida(id: String, autor: String) {
        val evento = EventoAlerta(
            titulo = "Alerta atendida",
            detalle = "Marcada como atendida desde la app.",
            hora = horaActual(),
            autor = "$autor · guardado local",
            tono = Tono.Verde
        )
        actualizar(id) { it.copy(estado = EstadoAlerta.Atendida, eventos = it.eventos + evento) }
    }
}

// ───────────────────────── Datos iniciales de alertas ─────────────────────────

private fun alertasIniciales(): List<Alerta> = listOf(
    Alerta(
        id = "ALT-1048", tipo = TipoAlerta.Helada, severidad = Severidad.Critica,
        estado = EstadoAlerta.SinAtender, hora = "09:36",
        titulo = "Riesgo de helada: temperatura bajo umbral",
        ubicacion = "Cuartel Norte · NOR-01",
        tituloInicio = "Riesgo de helada en Cuartel Norte",
        origenInicio = "Estación Norte",
        categoria = "Riesgo de helada",
        tituloDetalle = "Temperatura bajo umbral de helada",
        ubicacionDetalle = "Cuartel Norte · Estación NOR-01",
        descripcion = "La lectura permaneció bajo 1,5 °C durante 10 minutos. " +
                "Verifica el sistema anti-heladas y registra la acción realizada.",
        lecturas = listOf(
            Lectura("Temperatura", "1,2 °C", TipoLectura.Temperatura, destacada = true),
            Lectura("Umbral configurado", "1,5 °C", TipoLectura.Umbral),
            Lectura("Humedad relativa", "91 %", TipoLectura.HumedadRelativa)
        ),
        eventos = listOf(
            EventoAlerta("Alerta generada", "NOR-01 reportó 1,2 °C durante 10 min.", "09:36", null, Tono.Rojo),
            EventoAlerta("Notificación enviada", "Aviso entregado al turno de operaciones.", "09:38", "Sistema AgroAlerta", Tono.Azul),
            EventoAlerta("Revisión iniciada", "Se verificará el encendido del sistema anti-heladas.", "09:41", "Camila Rojas · guardado local", Tono.Verde)
        )
    ),
    Alerta(
        id = "ALT-1047", tipo = TipoAlerta.Estanque, severidad = Severidad.Critica,
        estado = EstadoAlerta.Escalada, hora = "09:18",
        titulo = "Nivel crítico de agua en estanque principal",
        ubicacion = "Sala de riego · EST-01",
        tituloInicio = "Nivel crítico de agua en estanque",
        origenInicio = "Sala de riego",
        categoria = "Nivel de estanque",
        ubicacionDetalle = "Sala de riego · Estación EST-01",
        descripcion = "El nivel del estanque principal bajó del umbral crítico. " +
                "Revisa el llenado y la bomba de captación.",
        lecturas = listOf(
            Lectura("Nivel estanque", "34 %", TipoLectura.Nivel, destacada = true),
            Lectura("Umbral configurado", "35 %", TipoLectura.Umbral),
            Lectura("Caudal entrada", "6 L/m", TipoLectura.Caudal)
        ),
        eventos = listOf(
            EventoAlerta("Alerta generada", "EST-01 reportó nivel bajo el umbral crítico.", "09:18", null, Tono.Rojo),
            EventoAlerta("Escalada a jefatura", "Aviso enviado a la jefa de operaciones.", "09:25", "Sistema AgroAlerta", Tono.Azul)
        )
    ),
    Alerta(
        id = "ALT-1045", tipo = TipoAlerta.Fuga, severidad = Severidad.Advertencia,
        estado = EstadoAlerta.EnRevision, hora = "08:54",
        titulo = "Posible fuga u obstrucción en línea 2",
        ubicacion = "Cuartel Centro · CEN-02",
        categoria = "Línea de riego",
        ubicacionDetalle = "Cuartel Centro · Estación CEN-02",
        descripcion = "El caudal de la línea 2 cayó respecto del valor esperado. " +
                "Inspecciona mangueras y filtros antes de reanudar el riego.",
        lecturas = listOf(
            Lectura("Caudal línea 2", "9 L/m", TipoLectura.Caudal, destacada = true),
            Lectura("Caudal esperado", "14 L/m", TipoLectura.Umbral),
            Lectura("Presión", "1,9 bar", TipoLectura.Presion)
        ),
        eventos = listOf(
            EventoAlerta("Alerta generada", "CEN-02 detectó caudal bajo lo esperado.", "08:54", null, Tono.Rojo),
            EventoAlerta("Técnico asignado", "Revisión de línea 2 en curso.", "08:58", "Sistema AgroAlerta", Tono.Azul)
        )
    )
) + listOf(
    atendida(1044, TipoAlerta.Sensor, Severidad.Informativa, "Sensor con lectura intermitente", "Cuartel Sur", "SUR-03", "07:48", "Sensor de humedad", EstadoAlerta.SinAtender),
    atendida(1043, TipoAlerta.Presion, Severidad.Advertencia, "Presión baja en bomba principal", "Sala de riego", "BOM-01", "07:12", "Presión de bomba"),
    atendida(1042, TipoAlerta.Estanque, Severidad.Informativa, "Humedad de suelo bajo lo óptimo", "Cuartel Centro", "CEN-02", "06:30", "Humedad de suelo", EstadoAlerta.SinAtender),
    atendida(1041, TipoAlerta.Helada, Severidad.Critica, "Riesgo de helada: temperatura bajo umbral", "Cuartel Sur", "SUR-03", "05:55", "Riesgo de helada"),
    atendida(1040, TipoAlerta.Fuga, Severidad.Advertencia, "Electroválvula 3 sin respuesta", "Cuartel Norte", "NOR-01", "05:20", "Electroválvula"),
    atendida(1039, TipoAlerta.Fuga, Severidad.Informativa, "Caudal fuera de rango", "Cuartel Sur", "SUR-03", "04:41", "Línea de riego"),
    atendida(1038, TipoAlerta.Sensor, Severidad.Informativa, "Batería baja en estación", "Cuartel Centro", "CEN-02", "03:58", "Estación"),
    atendida(1037, TipoAlerta.Sensor, Severidad.Informativa, "Lectura inconsistente de humedad", "Cuartel Norte", "NOR-01", "03:10", "Sensor de humedad")
)

private fun atendida(
    numero: Int,
    tipo: TipoAlerta,
    severidad: Severidad,
    titulo: String,
    lugar: String,
    estacion: String,
    hora: String,
    categoria: String,
    estado: EstadoAlerta = EstadoAlerta.Atendida
) = Alerta(
    id = "ALT-$numero", tipo = tipo, severidad = severidad,
    estado = estado, hora = hora,
    titulo = titulo, ubicacion = "$lugar · $estacion",
    categoria = categoria,
    ubicacionDetalle = "$lugar · Estación $estacion",
    descripcion = if (estado == EstadoAlerta.Atendida)
        "Alerta resuelta por el turno de operaciones. No requiere más acciones."
    else "Lectura fuera de rango detectada por la estación. Revisa el sensor y registra la acción realizada.",
    lecturas = listOf(
        Lectura("Estación", estacion, TipoLectura.Nivel, destacada = true),
        Lectura("Severidad", severidad.etiqueta, TipoLectura.Umbral),
        Lectura("Resolución", "Atendida", TipoLectura.Caudal)
    ),
    eventos = buildList {
        add(EventoAlerta("Alerta generada", "$estacion reportó una lectura fuera de rango.", hora, null, Tono.Rojo))
        if (estado == EstadoAlerta.Atendida)
            add(EventoAlerta("Alerta atendida", "Acción verificada en terreno.", hora, "Camila Rojas", Tono.Verde))
    }
)
