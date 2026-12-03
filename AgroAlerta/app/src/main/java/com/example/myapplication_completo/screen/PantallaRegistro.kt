package com.example.myapplication_completo.screen

import android.util.Patterns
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.auth.RolUsuario
import com.example.myapplication_completo.auth.UsuarioRepositorio
import com.example.myapplication_completo.ui.theme.*
import kotlinx.coroutines.launch

/** Registro: crea la cuenta en el servidor (base SQL, contraseña cifrada) con el rol elegido e inicia sesión. */
@Composable
fun PantallaRegistro(onCreado: () -> Unit, onVolver: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var cargo by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(RolUsuario.TECNICO) }
    var error by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    val colores = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
        focusedBorderColor = AgroVerde, unfocusedBorderColor = AgroBorde, cursorColor = AgroVerde
    )

    fun crear() {
        val correo = email.trim().lowercase()
        error = when {
            nombre.isBlank() || correo.isBlank() || password.isBlank() || confirmar.isBlank() || cargo.isBlank() ->
                "Completa todos los campos."
            !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> "Ingresa un correo válido."
            password.length < 8 -> "La contraseña debe tener al menos 8 caracteres."
            password != confirmar -> "Las contraseñas no coinciden."
            else -> null
        }
        if (error != null || guardando) return
        scope.launch {
            guardando = true
            val resultado = UsuarioRepositorio.registrar(context, nombre, correo, password, cargo, rol)
            guardando = false
            when (resultado) {
                is Resultado.Error -> error = resultado.mensaje
                is Resultado.Ok -> onCreado()
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {
        Text("Crear cuenta", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
        Text("Cuenta del personal de Agrícola FRUTIS (requiere conexión)", color = AgroTextoSuave)
        Spacer(Modifier.height(18.dp))

        OutlinedTextField(nombre, { nombre = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Nombre completo") }, singleLine = true, shape = RoundedCornerShape(16.dp), colors = colores)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(email, { email = it.trim(); error = null }, Modifier.fillMaxWidth(), label = { Text("Correo electrónico") }, singleLine = true, shape = RoundedCornerShape(16.dp), colors = colores, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(cargo, { cargo = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Cargo") }, singleLine = true, shape = RoundedCornerShape(16.dp), colors = colores)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(password, { password = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Contraseña (mínimo 8 caracteres)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, shape = RoundedCornerShape(16.dp), colors = colores, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(confirmar, { confirmar = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Repetir contraseña") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, shape = RoundedCornerShape(16.dp), colors = colores, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))

        Spacer(Modifier.height(16.dp))
        Text("Rol de acceso", fontWeight = FontWeight.Bold, color = AgroTexto)

        // Selector dinámico de los 3 roles
        Row(
            modifier = Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RolUsuario.entries.forEach { opcionRol ->
                FilterChip(
                    selected = rol == opcionRol,
                    onClick = { rol = opcionRol },
                    label = { Text(opcionRol.etiqueta) }
                )
            }
        }

        // Descripción dinámica según el rol seleccionado
        val descripcionRol = when (rol) {
            RolUsuario.SUPERVISOR -> "Acceso operativo completo: inicio, alertas, historial y formularios."
            RolUsuario.TECNICO -> "Solo lectura en terreno: lecturas de sensores y su detalle."
            RolUsuario.GERENTE -> "Vista ejecutiva: resumen general del predio, indicadores, alertas e historial."
        }
        Text(
            text = descripcionRol,
            fontSize = 13.sp,
            color = AgroTextoSuave,
            modifier = Modifier.padding(top = 4.dp)
        )

        if (error != null) {
            Spacer(Modifier.height(10.dp))
            Text(error!!, color = AgroRojo, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = { crear() },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(27.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
        ) { Text(if (guardando) "Creando…" else "Crear cuenta", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver al inicio de sesión", color = AgroVerde) }
        Text(
            "La cuenta se guarda en SQLite dentro del teléfono; la contraseña se almacena cifrada (PBKDF2 con sal).",
            fontSize = 12.sp, color = AgroTextoSuave
        )
    }
}