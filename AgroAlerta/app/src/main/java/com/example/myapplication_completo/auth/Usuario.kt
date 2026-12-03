package com.example.myapplication_completo.auth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val email: String,
    val password: String, // hash PBKDF2 con sal (nunca texto plano)
    val nombre: String,
    val cargo: String,
    val turno: String,
    val rol: RolUsuario = RolUsuario.TECNICO,
    val activo: Boolean = true
)