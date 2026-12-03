package com.example.myapplication_completo.data

import com.example.myapplication_completo.ui.theme.Tono

/** Estado del hardware de un sensor (columna sensores.estado_tecnico en el servidor). */
enum class EstadoTecnicoSensor(
    val etiqueta: String,
    val descripcion: String,
    val tono: Tono
) {
    OK(
        etiqueta = "OK",
        descripcion = "Sensor operativo y calibrado",
        tono = Tono.Verde
    ),
    EN_MANTENCION(
        etiqueta = "En mantención",
        descripcion = "Revisión técnica o limpieza en curso",
        tono = Tono.Aviso
    ),
    ERROR(
        etiqueta = "Error",
        descripcion = "Falla de lectura o hardware detectada",
        tono = Tono.Rojo
    )
}
