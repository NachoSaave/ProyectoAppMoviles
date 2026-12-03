package com.example.myapplication_completo.remote

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Cuartel tal como lo guarda el backend. */
data class CuartelRemoto(
    val id: String,
    val nombre: String,
    val cultivo: String,
    val sector: String,
    val superficie: String,
    val estacion: String,
    val caudal: Int
)

/** Sensor con su última lectura, su estado técnico y la serie reciente (más antigua → más nueva). */
data class SensorRemoto(
    val id: String,
    val cuartelId: String,
    val tipoClave: String,
    val nombre: String,
    val valor: Double,
    val unidad: String,
    val estadoMedicion: String,
    val lecturaEn: Long?,
    val estadoTecnico: String,
    val estadoTecnicoEn: Long?,
    val estadoTecnicoPor: String?,
    val serie: List<Double>
)

data class ActuadorRemoto(
    val id: String,
    val cuartelId: String,
    val tipo: String,
    val nombre: String,
    val detalle: String,
    val estado: String,
    val tono: String,
    val estadosValidos: List<String>,
    val actualizadoEn: Long?,
    val actualizadoPor: String?
)

data class EventoTecnicoRemoto(
    val id: Long,
    val cuartelId: String,
    val cuartelNombre: String,
    val sensorId: String,
    val sensorNombre: String,
    val tipoClave: String,
    val estadoAnterior: String,
    val estadoNuevo: String,
    val observacion: String,
    val tecnico: String,
    val creadoEn: Long?
)

data class PredioRemoto(
    val cuarteles: List<CuartelRemoto>,
    val sensores: List<SensorRemoto>,
    val actuadores: List<ActuadorRemoto>
)

/**
 * Sensores, lecturas, actuadores y bitácora técnica desde el backend (base de datos SQL).
 * Igual que [UsuarioApi]: funciones bloqueantes, llamarlas desde Dispatchers.IO.
 */
object PredioApi {

    fun predio(token: String): PredioRemoto {
        val json = JSONObject(UsuarioApi.pedir("GET", "/api/predio", token = token))
        return PredioRemoto(
            cuarteles = json.getJSONArray("cuarteles").objetos().map(::cuartel),
            sensores = json.getJSONArray("sensores").objetos().map(::sensor),
            actuadores = json.getJSONArray("actuadores").objetos().map(::actuador)
        )
    }

    fun eventosTecnicos(token: String, limite: Int = 100): List<EventoTecnicoRemoto> =
        JSONArray(UsuarioApi.pedir("GET", "/api/eventos-tecnicos?limite=$limite", token = token))
            .objetos().map(::eventoTecnico)

    fun cambiarEstadoTecnico(token: String, sensorId: String, estado: String, observacion: String?): SensorRemoto {
        val cuerpo = JSONObject().put("estado", estado)
        if (!observacion.isNullOrBlank()) cuerpo.put("observacion", observacion)
        return sensor(JSONObject(UsuarioApi.pedir("PUT", "/api/sensores/${ruta(sensorId)}/estado-tecnico", cuerpo, token)))
    }

    fun registrarNota(token: String, sensorId: String, observacion: String): EventoTecnicoRemoto =
        eventoTecnico(
            JSONObject(
                UsuarioApi.pedir(
                    "POST", "/api/eventos-tecnicos",
                    JSONObject().put("sensorId", sensorId).put("observacion", observacion), token
                )
            )
        )

    fun cambiarEstadoActuador(token: String, actuadorId: String, estado: String): ActuadorRemoto =
        actuador(
            JSONObject(
                UsuarioApi.pedir("PUT", "/api/actuadores/${ruta(actuadorId)}/estado", JSONObject().put("estado", estado), token)
            )
        )

    // ---------- Apoyo ----------

    private fun ruta(segmento: String) = URLEncoder.encode(segmento, "UTF-8").replace("+", "%20")

    private fun JSONArray.objetos(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

    private fun JSONObject.textoONulo(campo: String): String? =
        if (isNull(campo)) null else optString(campo).takeIf { it.isNotBlank() }

    /** Fecha ISO-8601 en UTC del servidor ("2026-12-01T19:24:05.123456Z") → milisegundos epoch. */
    private fun JSONObject.instante(campo: String): Long? = textoONulo(campo)?.let(::isoAMillis)

    internal fun isoAMillis(texto: String): Long? = runCatching {
        val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val base = formato.parse(texto.substring(0, 19))!!.time
        val resto = texto.substring(19)
        val fraccion = if (resto.startsWith(".")) resto.drop(1).takeWhile { it.isDigit() } else ""
        base + (fraccion + "000").take(3).toLong()
    }.getOrNull()

    private fun cuartel(j: JSONObject) = CuartelRemoto(
        id = j.getString("id"),
        nombre = j.getString("nombre"),
        cultivo = j.optString("cultivo"),
        sector = j.optString("sector"),
        superficie = j.optString("superficie"),
        estacion = j.optString("estacion"),
        caudal = j.optInt("caudal")
    )

    private fun sensor(j: JSONObject): SensorRemoto {
        val serie = j.optJSONArray("serie")
        return SensorRemoto(
            id = j.getString("id"),
            cuartelId = j.getString("cuartelId"),
            tipoClave = j.getString("tipoClave"),
            nombre = j.getString("nombre"),
            valor = j.getDouble("valor"),
            unidad = j.optString("unidad"),
            estadoMedicion = j.optString("estadoMedicion", "Operativo"),
            lecturaEn = j.instante("lecturaEn"),
            estadoTecnico = j.optString("estadoTecnico", "OK"),
            estadoTecnicoEn = j.instante("estadoTecnicoEn"),
            estadoTecnicoPor = j.textoONulo("estadoTecnicoPor"),
            serie = if (serie == null) emptyList() else (0 until serie.length()).map { serie.getDouble(it) }
        )
    }

    private fun actuador(j: JSONObject): ActuadorRemoto {
        val validos = j.optJSONArray("estadosValidos")
        return ActuadorRemoto(
            id = j.getString("id"),
            cuartelId = j.getString("cuartelId"),
            tipo = j.getString("tipo"),
            nombre = j.getString("nombre"),
            detalle = j.optString("detalle"),
            estado = j.getString("estado"),
            tono = j.optString("tono", "Verde"),
            estadosValidos = if (validos == null) emptyList() else (0 until validos.length()).map { validos.getString(it) },
            actualizadoEn = j.instante("actualizadoEn"),
            actualizadoPor = j.textoONulo("actualizadoPor")
        )
    }

    private fun eventoTecnico(j: JSONObject) = EventoTecnicoRemoto(
        id = j.getLong("id"),
        cuartelId = j.getString("cuartelId"),
        cuartelNombre = j.optString("cuartelNombre"),
        sensorId = j.getString("sensorId"),
        sensorNombre = j.optString("sensorNombre"),
        tipoClave = j.optString("tipoClave"),
        estadoAnterior = j.optString("estadoAnterior", "OK"),
        estadoNuevo = j.optString("estadoNuevo", "OK"),
        observacion = j.optString("observacion"),
        tecnico = j.optString("tecnico"),
        creadoEn = j.instante("creadoEn")
    )
}
