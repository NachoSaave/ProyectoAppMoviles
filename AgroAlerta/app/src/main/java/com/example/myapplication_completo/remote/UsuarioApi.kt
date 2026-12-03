package com.example.myapplication_completo.remote

import com.example.myapplication_completo.BuildConfig
import com.example.myapplication_completo.auth.RolUsuario
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Usuario tal como lo devuelve el backend Spring Boot (sin contraseña). */
data class UsuarioRemoto(
    val id: Long,
    val email: String,
    val nombre: String,
    val cargo: String,
    val turno: String,
    val rol: RolUsuario,
    val activo: Boolean
)

data class SesionRemota(val token: String, val usuario: UsuarioRemoto)

/** El servidor respondió con un error (credenciales malas, correo repetido, sesión vencida...). */
class ApiException(val codigo: Int, mensaje: String) : Exception(mensaje)

/**
 * Cliente HTTP del backend (carpeta /backend). Usa solo HttpURLConnection y org.json,
 * que vienen con Android, así que no agrega dependencias.
 * Todas las funciones son bloqueantes: llamarlas desde Dispatchers.IO.
 * Lanzan [IOException] si no hay conexión y [ApiException] si el servidor rechaza la petición.
 */
object UsuarioApi {

    private val baseUrl: String = BuildConfig.API_URL.trimEnd('/')

    fun login(email: String, password: String): SesionRemota =
        sesion(pedir("POST", "/api/auth/login", JSONObject().put("email", email).put("password", password)))

    fun registrar(nombre: String, email: String, password: String, cargo: String, rol: RolUsuario): SesionRemota =
        sesion(
            pedir(
                "POST", "/api/auth/registro",
                JSONObject()
                    .put("nombre", nombre).put("email", email).put("password", password)
                    .put("cargo", cargo).put("rol", rol.name)
            )
        )

    fun logout(token: String) {
        pedir("POST", "/api/auth/logout", token = token)
    }

    fun yo(token: String): UsuarioRemoto = usuario(JSONObject(pedir("GET", "/api/usuarios/me", token = token)))

    fun listarUsuarios(token: String): List<UsuarioRemoto> {
        val arreglo = JSONArray(pedir("GET", "/api/usuarios", token = token))
        return (0 until arreglo.length()).map { usuario(arreglo.getJSONObject(it)) }
    }

    fun actualizarPerfil(token: String, nombre: String, cargo: String, turno: String): UsuarioRemoto =
        usuario(
            JSONObject(
                pedir(
                    "PUT", "/api/usuarios/me",
                    JSONObject().put("nombre", nombre).put("cargo", cargo).put("turno", turno),
                    token
                )
            )
        )

    fun cambiarPassword(token: String, actual: String, nueva: String) {
        pedir("PUT", "/api/usuarios/me/password", JSONObject().put("actual", actual).put("nueva", nueva), token)
    }

    // ---------- Apoyo ----------

    private fun sesion(texto: String): SesionRemota {
        val json = JSONObject(texto)
        return SesionRemota(json.getString("token"), usuario(json.getJSONObject("usuario")))
    }

    private fun usuario(json: JSONObject) = UsuarioRemoto(
        id = json.getLong("id"),
        email = json.getString("email"),
        nombre = json.getString("nombre"),
        cargo = json.optString("cargo"),
        turno = json.optString("turno"),
        rol = RolUsuario.desdeTexto(json.optString("rol")),
        activo = json.optBoolean("activo", true)
    )

    internal fun pedir(metodo: String, ruta: String, cuerpo: JSONObject? = null, token: String? = null): String {
        val conexion = URL(baseUrl + ruta).openConnection() as HttpURLConnection
        try {
            conexion.requestMethod = metodo
            conexion.connectTimeout = 6_000
            conexion.readTimeout = 10_000
            conexion.setRequestProperty("Accept", "application/json")
            if (token != null) conexion.setRequestProperty("Authorization", "Bearer $token")
            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conexion.outputStream.use { it.write(cuerpo.toString().toByteArray(Charsets.UTF_8)) }
            }

            val codigo = conexion.responseCode
            val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val texto = flujo?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (codigo !in 200..299) {
                val mensaje = runCatching { JSONObject(texto).optString("mensaje") }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: "El servidor respondió con un error ($codigo)."
                throw ApiException(codigo, mensaje)
            }
            return texto
        } finally {
            conexion.disconnect()
        }
    }
}
