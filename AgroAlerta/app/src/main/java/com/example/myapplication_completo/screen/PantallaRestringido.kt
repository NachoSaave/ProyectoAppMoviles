package com.example.myapplication_completo.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.ui.theme.*

@Composable
fun PantallaRestringido(onVolver: () -> Unit = {}) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(AgroIconos.Candado, null, tint = AgroRojo, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(14.dp))
        Text("Acceso restringido", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AgroRojo)
        Spacer(Modifier.height(8.dp))
        Text(
            "Tu rol de Técnico es de solo lectura: permite consultar únicamente las lecturas y el detalle de los sensores. " +
                "Las alertas, los actuadores y el historial son exclusivos del Supervisor.",
            color = AgroTextoSuave, textAlign = TextAlign.Center, lineHeight = 21.sp
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onVolver,
            colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
        ) { Text("Volver a los sensores", fontWeight = FontWeight.Bold) }
    }
}
