package com.example.myapplication_completo.auth

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Cuentas de demostración (se crean en SQLite la primera vez que se abre la app). */
object CredencialesDemo {
    const val EMAIL = "operaciones@frutis.cl"
    const val PASSWORD = "Frutis.2026!"
    const val EMAIL_TECNICO = "tecnico@frutis.cl"
    const val PASSWORD_TECNICO = "Tecnico.2026!"
    const val EMAIL_GERENTE = "gerente@frutis.cl"
    const val PASSWORD_GERENTE = "Gerente.2026!"
}

object UsuarioInicializador {

    suspend fun crearUsuarioDemoSiNoExiste(context: Context) {
        withContext(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(context).usuarioDao()

            if (dao.existeUsuario(CredencialesDemo.EMAIL) == 0) {
                dao.insertarUsuario(
                    Usuario(
                        email = CredencialesDemo.EMAIL,
                        password = HashUtils.hashPassword(CredencialesDemo.PASSWORD),
                        nombre = "Camila Rojas",
                        cargo = "Jefa de operaciones",
                        turno = "Turno mañana",
                        rol = RolUsuario.SUPERVISOR
                    )
                )
            }

            if (dao.existeUsuario(CredencialesDemo.EMAIL_TECNICO) == 0) {
                dao.insertarUsuario(
                    Usuario(
                        email = CredencialesDemo.EMAIL_TECNICO,
                        password = HashUtils.hashPassword(CredencialesDemo.PASSWORD_TECNICO),
                        nombre = "Diego Soto",
                        cargo = "Técnico de campo",
                        turno = "Turno tarde",
                        rol = RolUsuario.TECNICO
                    )
                )
            }

            if (dao.existeUsuario(CredencialesDemo.EMAIL_GERENTE) == 0) {
                dao.insertarUsuario(
                    Usuario(
                        email = CredencialesDemo.EMAIL_GERENTE,
                        password = HashUtils.hashPassword(CredencialesDemo.PASSWORD_GERENTE),
                        nombre = "Roberto Méndez",
                        cargo = "Gerente general",
                        turno = "Administrativo",
                        rol = RolUsuario.GERENTE
                    )
                )
            }
        }
    }
}