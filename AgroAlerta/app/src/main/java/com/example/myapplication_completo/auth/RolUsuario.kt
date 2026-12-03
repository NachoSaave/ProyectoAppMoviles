package com.example.myapplication_completo.auth

enum class RolUsuario(val etiqueta: String) {
    TECNICO("Técnico"),
    SUPERVISOR("Supervisor"),
    GERENTE("Gerente");

    companion object {
        fun desdeTexto(valor: String?): RolUsuario {
            return entries.find { it.name.equals(valor, ignoreCase = true) } ?: TECNICO
        }
    }
}