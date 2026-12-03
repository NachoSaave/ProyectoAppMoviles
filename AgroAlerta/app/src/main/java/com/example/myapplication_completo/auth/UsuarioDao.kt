package com.example.myapplication_completo.auth

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarUsuario(usuario: Usuario): Long

    @Query(
        """
        SELECT * FROM usuarios
        WHERE email = :email
        AND password = :password
        AND activo = 1
        LIMIT 1
        """
    )
    suspend fun obtenerPorCredenciales(email: String, password: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE email = :email AND activo = 1 LIMIT 1")
    suspend fun obtenerPorEmail(email: String): Usuario?

    /** Incluye cuentas desactivadas (se usa para sincronizar con el servidor). */
    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): Usuario?

    @Query("SELECT COUNT(*) FROM usuarios WHERE email = :email")
    suspend fun existeUsuario(email: String): Int

    @Update
    suspend fun actualizarUsuario(usuario: Usuario): Int

    @Query("UPDATE usuarios SET rol = :nuevoRol WHERE id = :usuarioId")
    suspend fun actualizarRol(usuarioId: Int, nuevoRol: RolUsuario): Int

    @Delete
    suspend fun eliminarUsuario(usuario: Usuario): Int

    /** Lista reactiva: la UI se refresca sola cuando cambia la tabla. */
    @Query("SELECT * FROM usuarios ORDER BY nombre COLLATE NOCASE")
    fun observarUsuarios(): Flow<List<Usuario>>

    @Query("SELECT COUNT(*) FROM usuarios WHERE email = :email AND id != :excluirId")
    suspend fun contarEmail(email: String, excluirId: Int): Int

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarUsuarios(): Int
}