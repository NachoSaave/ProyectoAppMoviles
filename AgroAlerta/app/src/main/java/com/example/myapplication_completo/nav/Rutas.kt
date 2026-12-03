package com.example.myapplication_completo.nav

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RESTRINGIDO = "restringido"

    // Pantallas de ambos roles
    const val SENSORES = "sensores"
    const val SENSOR = "sensor/{tipo}"
    fun sensor(tipo: String) = "sensor/$tipo"
    const val PERFIL = "perfil"



    // Solo supervisor
    const val INICIO = "inicio"
    const val ALERTAS = "alertas"
    const val ALERTA = "alerta/{id}"
    fun alerta(id: String) = "alerta/$id"
    const val NOTIFICACION = "notificacion_critica/{id}"
    fun notificacion(id: String) = "notificacion_critica/$id"
    const val HISTORIAL = "historial"
    const val FORMULARIO = "formulario/{tipo}"
    fun formulario(tipo: String) = "formulario/$tipo"

    //Vista gerente
    const val INICIO_GERENTE = "inicio_gerente"

    const val RESUMEN_PREDIO = "resumen_predio"

    const val ALERTAS_PREDIO = "alertas_predio"
}
