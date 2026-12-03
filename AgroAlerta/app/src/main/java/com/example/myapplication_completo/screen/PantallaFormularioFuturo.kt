package com.example.myapplication_completo.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.auth.UsuarioRepositorio
import com.example.myapplication_completo.components.AvisoFuturaActualizacion
import com.example.myapplication_completo.components.EncabezadoDetalle
import com.example.myapplication_completo.ui.theme.*
import kotlinx.coroutines.launch

private data class Campo(
    val etiqueta: String,
    val numerico: Boolean = false,
    val clave: Boolean = false,
    val multilinea: Boolean = false,
    val inicial: String = ""
)

/**
 * Formularios del Supervisor. Revisan que los datos estén completos y bien formados.
 * "Editar perfil" y "Cambiar contraseña" se guardan en el servidor; el resto todavía
 * muestra "Para una futura actualización".
 */
@Composable
fun PantallaFormularioFuturo(tipo: String, onAtras: () -> Unit) {
    val u = SesionManager.usuarioActual
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val usaServidor = tipo == "perfil" || tipo == "clave"
    var guardando by remember { mutableStateOf(false) }
    val titulo = when (tipo) {
        "reporte" -> "Reporte en terreno"
        "umbrales" -> "Configurar umbrales"
        "perfil" -> "Editar perfil"
        "clave" -> "Cambiar contraseña"
        else -> "Formulario"
    }
    val campos = remember(tipo) {
        when (tipo) {
            "reporte" -> listOf(Campo("Cuartel o sector"), Campo("Descripción del hallazgo", multilinea = true), Campo("Acción sugerida", multilinea = true))
            "umbrales" -> listOf(Campo("Temperatura mínima (°C)", numerico = true, inicial = "1.5"), Campo("Humedad de suelo mínima (%)", numerico = true, inicial = "25"), Campo("Nivel crítico del estanque (%)", numerico = true, inicial = "35"))
            "perfil" -> listOf(Campo("Nombre completo", inicial = u?.nombre.orEmpty()), Campo("Cargo", inicial = u?.cargo.orEmpty()), Campo("Turno", inicial = u?.turno.orEmpty()))
            "clave" -> listOf(Campo("Contraseña actual", clave = true), Campo("Nueva contraseña (mínimo 8 caracteres)", clave = true), Campo("Confirmar nueva contraseña", clave = true))
            else -> listOf(Campo("Detalle"), Campo("Observaciones", multilinea = true))
        }
    }
    val valores = remember(tipo) { mutableStateListOf<String>().also { l -> campos.forEach { l.add(it.inicial) } } }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf(false) }

    fun validar(): String? {
        if (valores.any { it.isBlank() }) return "Completa todos los campos antes de continuar."
        if (tipo == "umbrales") {
            if (valores.any { it.replace(',', '.').toDoubleOrNull() == null }) return "Ingresa solo números en los umbrales."
        }
        if (tipo == "clave") {
            if (valores[1].length < 8) return "La nueva contraseña debe tener al menos 8 caracteres."
            if (valores[1] != valores[2]) return "Las contraseñas nuevas no coinciden."
        }
        return null
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        EncabezadoDetalle(titulo, "Revisa los datos antes de continuar", onAtras)
        Spacer(Modifier.height(18.dp))

        campos.forEachIndexed { i, c ->
            OutlinedTextField(
                value = valores[i],
                onValueChange = { valores[i] = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(c.etiqueta) },
                singleLine = !c.multilinea,
                minLines = if (c.multilinea) 3 else 1,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (c.clave) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(
                    keyboardType = when {
                        c.clave -> KeyboardType.Password
                        c.numerico -> KeyboardType.Decimal
                        else -> KeyboardType.Text
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                    focusedBorderColor = AgroVerde, unfocusedBorderColor = AgroBorde, cursorColor = AgroVerde
                )
            )
            Spacer(Modifier.height(12.dp))
        }

        if (error != null) {
            Text(error!!, color = AgroRojo, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }
        Button(
            onClick = {
                val e = validar()
                when {
                    e != null -> error = e
                    guardando -> Unit
                    usaServidor -> scope.launch {
                        guardando = true
                        val r = if (tipo == "perfil") {
                            UsuarioRepositorio.actualizarPerfil(context, valores[0], valores[1], valores[2])
                        } else {
                            UsuarioRepositorio.cambiarPassword(context, valores[0], valores[1])
                        }
                        guardando = false
                        when (r) {
                            is Resultado.Error -> error = r.mensaje
                            is Resultado.Ok -> {
                                Toast.makeText(context, "Cambios guardados en el servidor.", Toast.LENGTH_SHORT).show()
                                onAtras()
                            }
                        }
                    }
                    else -> aviso = true
                }
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(27.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
        ) { Text(if (guardando) "Guardando…" else "Guardar", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        TextButton(onClick = onAtras, modifier = Modifier.fillMaxWidth()) { Text("Cancelar", color = AgroTextoSuave) }
        Text(
            if (usaServidor) "Los cambios se guardan en el servidor de AgroAlerta."
            else "Esta versión no envía estos datos al servidor central.",
            fontSize = 12.sp, color = AgroTextoSuave, modifier = Modifier.fillMaxWidth()
        )
    }

    if (aviso) AvisoFuturaActualizacion(onCerrar = { aviso = false; onAtras() })
}
