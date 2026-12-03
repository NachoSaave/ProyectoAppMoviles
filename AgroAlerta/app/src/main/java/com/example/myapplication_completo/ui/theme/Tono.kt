package com.example.myapplication_completo.ui.theme

import androidx.compose.ui.graphics.Color

/** Pareja de colores (texto/icono + fondo) usada por insignias, banners y tarjetas. */
enum class Tono(val fg: Color, val bg: Color) {
    Verde(AgroVerde, AgroVerdeSuave),
    Ambar(AgroAmbar, AgroAmbarSuave),
    Rojo(AgroRojo, AgroRojoSuave),
    Azul(AgroAzul, AgroAzulSuave),
    Aviso(AgroAvisoTexto, AgroAvisoFondo),
    Neutro(AgroTextoSuave, AgroNeutroSuave)
}
