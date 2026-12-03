package com.example.myapplication_completo.auth

import androidx.room.TypeConverter

class Converters {
    // 1. Cuando guardas un Usuario en Room, convierte el Enum a String ("TECNICO", "SUPERVISOR" o "GERENTE")
    @TypeConverter
    fun desdeRol(rol: RolUsuario): String {
        return rol.name
    }

    // 2. Cuando lees un Usuario desde Room, convierte el String de vuelta al Enum RolUsuario
    @TypeConverter
    fun haciaRol(valor: String): RolUsuario {
        return RolUsuario.desdeTexto(valor)
    }
}