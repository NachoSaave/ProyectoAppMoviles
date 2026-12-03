package com.example.myapplication_completo.auth

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myapplication_completo.data.ActuadorEntity
import com.example.myapplication_completo.data.CuartelEntity
import com.example.myapplication_completo.data.EventoTecnicoEntity
import com.example.myapplication_completo.data.PredioDao
import com.example.myapplication_completo.data.SensorEntity

@Database(
    entities = [
        Usuario::class,
        CuartelEntity::class,
        SensorEntity::class,
        ActuadorEntity::class,
        EventoTecnicoEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun predioDao(): PredioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "agroalerta_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}