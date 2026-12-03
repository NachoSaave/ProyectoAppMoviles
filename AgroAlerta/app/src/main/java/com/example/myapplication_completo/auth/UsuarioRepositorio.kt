package com.example.myapplication_completo.auth

import android.content.Context
import androidx.room.withTransaction
import com.example.myapplication_completo.remote.ApiException
import com.example.myapplication_completo.remote.UsuarioApi
import com.example.myapplication_completo.remote.UsuarioRemoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/** Resultado de una operación de cuenta, listo para mostrar en pantalla. */
sealed interface Resultado<out T> {
    data class Ok<T>(val valor: T, val aviso: String? = null) : Resultado<T>
    data class Error(val mensaje: String) : Resultado<Nothing>
}

/**
 * Punto único de acceso a los datos de usuario.
 *
 * - La fuente de verdad es el backend Spring Boot (base SQL en el servidor).
 * - Room (SQLite del teléfono) queda como caché: permite restaurar la sesión al abrir la app
 *   y entrar sin conexión con una cuenta que ya ingresó antes en este teléfono.
 */
object UsuarioRepositorio {

    const val SIN_CONEXION =
        "No se pudo conectar con el servidor. Revisa tu conexión o que el backend esté encendido."

    /** Marca para usuarios copiados del servidor cuya contraseña no se conoce en este teléfono. */
    private const val SIN_CLAVE_LOCAL = "remoto:sin-clave-local"

    private fun dao(context: Context) = AppDatabase.getInstance(context).usuarioDao()

    // ---------- Inicio de sesión y registro ----------

    /** Datos de una sesión recién iniciada (token null = ingreso sin conexión). */
    private data class Ingreso(val usuario: Usuario, val token: String?, val aviso: String? = null)

    suspend fun login(context: Context, email: String, password: String): Resultado<Usuario> {
        val correo = email.trim().lowercase()
        val resultado: Resultado<Ingreso> = withContext(Dispatchers.IO) {
            try {
                val sesion = UsuarioApi.login(correo, password)
                Resultado.Ok(Ingreso(guardarEnCache(context, sesion.usuario, password), sesion.token))
            } catch (e: IOException) {
                // Sin servidor: se permite entrar solo si esta cuenta ya ingresó antes en este teléfono.
                val local = dao(context).obtenerPorEmail(correo)?.takeIf { HashUtils.verify(password, it.password) }
                if (local == null) Resultado.Error(SIN_CONEXION)
                else Resultado.Ok(Ingreso(local, null, "Sin conexión con el servidor: ingresaste con los datos guardados en este teléfono."))
            } catch (e: Exception) {
                Resultado.Error(mensajeDe(e))
            }
        }
        return iniciar(context, resultado)
    }

    suspend fun registrar(
        context: Context,
        nombre: String,
        email: String,
        password: String,
        cargo: String,
        rol: RolUsuario
    ): Resultado<Usuario> {
        val resultado: Resultado<Ingreso> = withContext(Dispatchers.IO) {
            try {
                val sesion = UsuarioApi.registrar(nombre.trim(), email.trim().lowercase(), password, cargo.trim(), rol)
                Resultado.Ok(Ingreso(guardarEnCache(context, sesion.usuario, password), sesion.token))
            } catch (e: Exception) {
                Resultado.Error(mensajeDe(e))
            }
        }
        return iniciar(context, resultado)
    }

    /** Se ejecuta en el hilo de quien llama (UI), porque SesionManager guarda estado de Compose. */
    private fun iniciar(context: Context, resultado: Resultado<Ingreso>): Resultado<Usuario> = when (resultado) {
        is Resultado.Error -> resultado
        is Resultado.Ok -> {
            val ingreso = resultado.valor
            SesionManager.iniciarSesion(context, ingreso.usuario, recordar = true, token = ingreso.token)
            Resultado.Ok(ingreso.usuario, ingreso.aviso)
        }
    }

    // ---------- Cuenta propia ----------

    suspend fun actualizarPerfil(context: Context, nombre: String, cargo: String, turno: String): Resultado<Usuario> {
        val token = SesionManager.token ?: return Resultado.Error(REQUIERE_SERVIDOR)
        val resultado: Resultado<Usuario> = withContext(Dispatchers.IO) {
            try {
                Resultado.Ok(guardarEnCache(context, UsuarioApi.actualizarPerfil(token, nombre.trim(), cargo.trim(), turno.trim()), null))
            } catch (e: Exception) {
                Resultado.Error(mensajeDe(e))
            }
        }
        if (resultado is Resultado.Ok) SesionManager.actualizarUsuarioActual(context, resultado.valor)
        return resultado
    }

    suspend fun cambiarPassword(context: Context, actual: String, nueva: String): Resultado<Unit> {
        val token = SesionManager.token ?: return Resultado.Error(REQUIERE_SERVIDOR)
        val email = SesionManager.usuarioActual?.email ?: return Resultado.Error(REQUIERE_SERVIDOR)
        return withContext(Dispatchers.IO) {
            try {
                UsuarioApi.cambiarPassword(token, actual, nueva)
                // Mantener la copia local al día para poder entrar sin conexión con la clave nueva.
                val dao = dao(context)
                dao.buscarPorEmail(email)?.let { dao.actualizarUsuario(it.copy(password = HashUtils.hashPassword(nueva))) }
                Resultado.Ok(Unit)
            } catch (e: Exception) {
                Resultado.Error(mensajeDe(e))
            }
        }
    }

    // ---------- Sincronización ----------

    /**
     * Trae del servidor los datos frescos de la cuenta actual y, para Supervisor y Gerente,
     * la lista completa de usuarios; todo queda copiado en Room (la UI lo observa desde ahí).
     */
    suspend fun sincronizar(context: Context): Resultado<Int> {
        val token = SesionManager.token ?: return Resultado.Error("Sesión sin conexión: mostrando datos guardados en el teléfono.")
        val resultado: Resultado<Pair<Usuario, Int>> = withContext(Dispatchers.IO) {
            try {
                val yo = guardarEnCache(context, UsuarioApi.yo(token), null)
                var total = 1
                if (yo.rol == RolUsuario.SUPERVISOR || yo.rol == RolUsuario.GERENTE) {
                    val lista = UsuarioApi.listarUsuarios(token)
                    AppDatabase.getInstance(context).withTransaction {
                        lista.forEach { guardarEnCache(context, it, null) }
                    }
                    total = lista.size
                }
                Resultado.Ok(yo to total)
            } catch (e: Exception) {
                Resultado.Error(mensajeDe(e))
            }
        }
        return when (resultado) {
            is Resultado.Error -> resultado
            is Resultado.Ok -> {
                SesionManager.actualizarUsuarioActual(context, resultado.valor.first)
                Resultado.Ok(resultado.valor.second)
            }
        }
    }

    // ---------- Apoyo ----------

    private const val REQUIERE_SERVIDOR =
        "Ingresaste sin conexión. Cierra sesión y vuelve a ingresar con conexión al servidor para guardar cambios."

    /** Inserta o actualiza (por correo) la copia local del usuario del servidor. */
    private suspend fun guardarEnCache(context: Context, remoto: UsuarioRemoto, clavePlana: String?): Usuario {
        val dao = dao(context)
        val existente = dao.buscarPorEmail(remoto.email)
        val hash = clavePlana?.let { HashUtils.hashPassword(it) } ?: existente?.password ?: SIN_CLAVE_LOCAL
        val usuario = Usuario(
            id = existente?.id ?: 0,
            email = remoto.email,
            password = hash,
            nombre = remoto.nombre,
            cargo = remoto.cargo,
            turno = remoto.turno,
            rol = remoto.rol,
            activo = remoto.activo
        )
        return if (existente == null) {
            usuario.copy(id = dao.insertarUsuario(usuario).toInt())
        } else {
            dao.actualizarUsuario(usuario)
            usuario
        }
    }

    private fun mensajeDe(e: Exception): String = when (e) {
        is ApiException -> e.message ?: "El servidor rechazó la operación."
        is IOException -> SIN_CONEXION
        else -> "Respuesta inesperada del servidor. Revisa la dirección configurada en agroalerta.apiUrl."
    }
}
