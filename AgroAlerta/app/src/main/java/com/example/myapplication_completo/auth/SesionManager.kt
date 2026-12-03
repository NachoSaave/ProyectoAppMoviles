package com.example.myapplication_completo.auth

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myapplication_completo.remote.UsuarioApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SesionManager {
    private const val PREFS = "agroalerta_sesion"
    private const val KEY_EMAIL = "email_recordado"
    private const val KEY_TOKEN = "token_servidor"

    /** Token de sesión del backend; null si se ingresó sin conexión. */
    var token: String? = null
        private set

    var usuarioActual: Usuario? by mutableStateOf(null)
        private set

    val nombreUsuario: String get() = usuarioActual?.nombre ?: "Operador"
    val primerNombre: String get() = nombreUsuario.substringBefore(" ")

    fun iniciarSesion(context: Context, usuario: Usuario, recordar: Boolean, token: String? = null) {
        usuarioActual = usuario
        this.token = token
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (recordar) prefs.putString(KEY_EMAIL, usuario.email) else prefs.remove(KEY_EMAIL)
        if (recordar && token != null) prefs.putString(KEY_TOKEN, token) else prefs.remove(KEY_TOKEN)
        prefs.apply()
    }

    /** Se llama cuando se edita la cuenta con la sesión abierta. */
    fun actualizarUsuarioActual(context: Context, usuario: Usuario) {
        usuarioActual = usuario
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_EMAIL)) prefs.edit().putString(KEY_EMAIL, usuario.email).apply()
    }

    /** Si el usuario marcó "Recordar sesión", la restaura al abrir la app. */
    suspend fun restaurar(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val email = prefs.getString(KEY_EMAIL, null) ?: return false
        token = prefs.getString(KEY_TOKEN, null)
        val usuario = withContext(Dispatchers.IO) {
            AppDatabase.getInstance(context).usuarioDao().obtenerPorEmail(email)
        }
        usuarioActual = usuario
        return usuario != null
    }

    fun cerrarSesion(context: Context) {
        val tokenAnterior = token
        usuarioActual = null
        token = null
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(KEY_EMAIL).remove(KEY_TOKEN).apply()
        // Invalida el token también en el servidor (si no hay conexión, vence solo).
        if (tokenAnterior != null) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                runCatching { UsuarioApi.logout(tokenAnterior) }
            }
        }
    }
}
