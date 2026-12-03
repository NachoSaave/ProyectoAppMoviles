package com.example.myapplication_completo.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Copia local (caché) de los datos del servidor. Solo [PredioSincronizador] y [PredioRepositorio]
 * escriben aquí, siempre con lo que respondió el backend: la app no crea ni modifica lecturas por su cuenta.
 */
@Dao
abstract class PredioDao {

    // ───── Lecturas reactivas (Flow) ─────
    @Query("SELECT * FROM cuarteles ORDER BY estacion")
    abstract fun observarCuarteles(): Flow<List<CuartelEntity>>

    @Query("SELECT * FROM sensores")
    abstract fun observarTodosLosSensores(): Flow<List<SensorEntity>>

    @Query("SELECT * FROM sensores WHERE cuartelId = :cuartelId")
    abstract fun observarSensoresPorCuartel(cuartelId: String): Flow<List<SensorEntity>>

    @Query("SELECT * FROM actuadores WHERE cuartelId = :cuartelId")
    abstract fun observarActuadoresPorCuartel(cuartelId: String): Flow<List<ActuadorEntity>>

    @Query("SELECT * FROM actuadores")
    abstract fun observarTodosLosActuadores(): Flow<List<ActuadorEntity>>

    @Query("SELECT * FROM eventos_tecnicos ORDER BY id DESC")
    abstract fun observarEventosTecnicos(): Flow<List<EventoTecnicoEntity>>

    // ───── Escritura de la copia local ─────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarCuarteles(cuarteles: List<CuartelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarSensores(sensores: List<SensorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarActuadores(actuadores: List<ActuadorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarEventosTecnicos(eventos: List<EventoTecnicoEntity>)

    @Query("DELETE FROM cuarteles")
    abstract suspend fun borrarCuarteles()

    @Query("DELETE FROM sensores")
    abstract suspend fun borrarSensores()

    @Query("DELETE FROM actuadores")
    abstract suspend fun borrarActuadores()

    @Query("DELETE FROM eventos_tecnicos")
    abstract suspend fun borrarEventosTecnicos()

    /** Reemplaza la copia local por la foto que entregó el servidor (lo borrado allá desaparece acá). */
    @Transaction
    open suspend fun reemplazarPredio(
        cuarteles: List<CuartelEntity>,
        sensores: List<SensorEntity>,
        actuadores: List<ActuadorEntity>,
        eventos: List<EventoTecnicoEntity>
    ) {
        borrarSensores()
        borrarActuadores()
        borrarCuarteles()
        borrarEventosTecnicos()
        guardarCuarteles(cuarteles)
        guardarSensores(sensores)
        guardarActuadores(actuadores)
        guardarEventosTecnicos(eventos)
    }
}
