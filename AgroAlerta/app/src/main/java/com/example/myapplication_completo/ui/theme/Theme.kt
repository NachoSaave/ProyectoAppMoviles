package com.example.myapplication_completo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaAgro = lightColorScheme(
    primary = AgroVerde,
    onPrimary = Color.White,
    primaryContainer = AgroVerdeSuave,
    onPrimaryContainer = AgroVerde,
    secondary = AgroVerde,
    background = AgroFondo,
    onBackground = AgroTexto,
    surface = Color.White,
    onSurface = AgroTexto,
    surfaceVariant = AgroNeutroSuave,
    onSurfaceVariant = AgroTextoSuave,
    outline = AgroBorde,
    outlineVariant = AgroBorde,
    error = AgroRojo,
    errorContainer = AgroRojoSuave,
    onErrorContainer = AgroRojo
)

/** La app usa siempre el tema claro verde del diseño (sin color dinámico). */
@Composable
fun AgroAlertaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaAgro,
        typography = AgroTypography,
        content = content
    )
}
