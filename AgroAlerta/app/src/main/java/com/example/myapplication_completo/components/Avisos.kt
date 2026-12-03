package com.example.myapplication_completo.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerde

/**
 * Mensaje que muestran todos los formularios una vez validados: todavía no hay
 * servidor central al que enviar los datos.
 */
@Composable
fun AvisoFuturaActualizacion(onCerrar: () -> Unit, detalle: String = "Los datos están completos, pero este formulario aún no está conectado al servidor central.") {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Para una futura actualización", fontWeight = FontWeight.ExtraBold) },
        text = { Text(detalle, color = AgroTextoSuave) },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Entendido", color = AgroVerde, fontWeight = FontWeight.Bold) }
        },
        containerColor = Color.White
    )
}
