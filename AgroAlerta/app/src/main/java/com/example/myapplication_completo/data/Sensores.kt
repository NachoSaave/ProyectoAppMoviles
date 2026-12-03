package com.example.myapplication_completo.data

/** Tipos de sensor (misma "tipoClave" que en la tabla "sensores" del servidor). */
enum class TipoSensor(val clave: String) {
    Humedad("humedad"), Temperatura("temperatura"), Radiacion("radiacion"),
    Estanque("estanque"), Caudal("caudal");

    companion object {
        fun deClave(clave: String?) = entries.firstOrNull { it.clave == clave }
    }
}
