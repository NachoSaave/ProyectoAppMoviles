package com.example.myapplication_completo.screen

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.myapplication_completo.auth.CredencialesDemo
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.auth.UsuarioRepositorio
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.CajaInformativa
import com.example.myapplication_completo.ui.theme.AgroBorde
import com.example.myapplication_completo.ui.theme.AgroFondo
import com.example.myapplication_completo.ui.theme.AgroRojo
import com.example.myapplication_completo.ui.theme.AgroTexto
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerde
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import kotlinx.coroutines.launch

@Composable
fun PantallaLogin(onLoginExitoso: () -> Unit, onRegistro: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Íconos claros en la barra de estado mientras se ve la foto oscura.
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        onDispose { controller?.isAppearanceLightStatusBars = true }
    }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var verClave by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }

    fun ingresar() {
        if (cargando) return
        if (email.isBlank() || password.isBlank()) {
            error = "Ingresa tu correo y contraseña."
            return
        }
        scope.launch {
            cargando = true
            error = null
            val resultado = UsuarioRepositorio.login(context, email, password)
            cargando = false
            when (resultado) {
                is Resultado.Error -> error = resultado.mensaje
                is Resultado.Ok -> {
                    resultado.aviso?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                    onLoginExitoso()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoLogin()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Text("Acceso seguro", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
            Spacer(Modifier.height(6.dp))
            Text(
                "Ingresa con tus credenciales para revisar el estado del predio.",
                fontSize = 15.sp,
                color = AgroTextoSuave,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(20.dp))
            EtiquetaCampo("Correo electrónico")
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                leadingIcon = { Icon(AgroIconos.Correo, null, tint = AgroVerde) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                colors = coloresCampo()
            )

            Spacer(Modifier.height(16.dp))
            EtiquetaCampo("Contraseña")
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                leadingIcon = { Icon(AgroIconos.Candado, null, tint = AgroVerde) },
                trailingIcon = {
                    IconButton(onClick = { verClave = !verClave }) {
                        Icon(
                            if (verClave) AgroIconos.OjoOff else AgroIconos.Ojo,
                            contentDescription = if (verClave) "Ocultar contraseña" else "Mostrar contraseña",
                            tint = AgroTextoSuave
                        )
                    }
                },
                visualTransformation = if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                colors = coloresCampo()
            )

            Spacer(Modifier.height(12.dp))
            Text(
                "La sesión se mantendrá iniciada hasta que cierres sesión.",
                fontSize = 13.sp,
                color = AgroTextoSuave
            )

            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error!!, color = AgroRojo, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { ingresar() },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AgroVerde, contentColor = Color.White)
            ) {
                if (cargando) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                } else {
                    Icon(AgroIconos.Ingresar, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Ingresar a AgroAlerta", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onRegistro, modifier = Modifier.fillMaxWidth()) {
                Text("Crear cuenta nueva", color = AgroVerde, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "Cuentas de demostración (toca para completar)",
                fontSize = 12.sp,
                color = AgroTextoSuave,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        email = CredencialesDemo.EMAIL
                        password = CredencialesDemo.PASSWORD
                        error = null
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    Text("Supervisor", color = AgroVerde, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        email = CredencialesDemo.EMAIL_TECNICO
                        password = CredencialesDemo.PASSWORD_TECNICO
                        error = null
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    Text("Técnico", color = AgroVerde, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        email = CredencialesDemo.EMAIL_GERENTE
                        password = CredencialesDemo.PASSWORD_GERENTE
                        error = null
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    Text("Gerente", color = AgroVerde, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Spacer(Modifier.height(18.dp))
            CajaInformativa(
                icono = AgroIconos.Escudo,
                texto = "Tu cuenta se guarda en el servidor de AgroAlerta con la contraseña cifrada. Si ya ingresaste antes en este teléfono, también puedes entrar sin internet."
            )

            Spacer(Modifier.height(22.dp))
            Text(
                "AgroAlerta MVP · v0.9",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = AgroTextoSuave
            )
        }
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        texto,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = AgroTextoSuave,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = AgroVerde,
    unfocusedBorderColor = AgroBorde,
    cursorColor = AgroVerde,
    focusedTextColor = AgroTexto,
    unfocusedTextColor = AgroTexto
)

/** Encabezado con paisaje de viñedo, logo, nombre de la app y chip de telemetría. */
@Composable
private fun EncabezadoLogin() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(272.dp)
    ) {
        PaisajeVinedo(Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AgroVerde),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(AgroIconos.Planta, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.height(18.dp))
                Text("AgroAlerta", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Monitoreo agrícola · ASTI",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x66000000))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(AgroIconos.Sensores, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Telemetría en terreno, siempre visible",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

/** Ilustración de viñedo con montañas, hileras en perspectiva y degradado oscuro. */
@Composable
private fun PaisajeVinedo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonte = h * 0.46f

        // Cielo
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF9DB3A6), Color(0xFF6F8E7B)),
                startY = 0f,
                endY = horizonte
            ),
            size = androidx.compose.ui.geometry.Size(w, horizonte)
        )

        // Montañas lejanas
        val lejanas = Path().apply {
            moveTo(0f, horizonte)
            lineTo(0f, h * 0.36f)
            lineTo(w * 0.14f, h * 0.30f)
            lineTo(w * 0.30f, h * 0.38f)
            lineTo(w * 0.48f, h * 0.26f)
            lineTo(w * 0.66f, h * 0.37f)
            lineTo(w * 0.84f, h * 0.29f)
            lineTo(w, h * 0.37f)
            lineTo(w, horizonte)
            close()
        }
        drawPath(lejanas, Color(0xFF58786A))

        // Cerros cercanos
        val cercanos = Path().apply {
            moveTo(0f, horizonte)
            lineTo(0f, h * 0.42f)
            lineTo(w * 0.22f, h * 0.38f)
            lineTo(w * 0.45f, h * 0.43f)
            lineTo(w * 0.72f, h * 0.37f)
            lineTo(w, h * 0.42f)
            lineTo(w, horizonte)
            close()
        }
        drawPath(cercanos, Color(0xFF3F6350))

        // Campo
        drawRect(
            color = Color(0xFF2F6A3B),
            topLeft = Offset(0f, horizonte),
            size = androidx.compose.ui.geometry.Size(w, h - horizonte)
        )

        // Hileras en perspectiva (franjas alternadas hacia el punto de fuga)
        val fuga = Offset(w * 0.55f, horizonte)
        val franjas = 18
        val x0 = -w * 1.2f
        val x1 = w * 2.2f
        for (i in 0 until franjas) {
            val a = x0 + (x1 - x0) * i / franjas
            val b = x0 + (x1 - x0) * (i + 1) / franjas
            val franja = Path().apply {
                moveTo(fuga.x, fuga.y)
                lineTo(a, h)
                lineTo(b, h)
                close()
            }
            drawPath(franja, if (i % 2 == 0) Color(0xFF3B7F49) else Color(0xFF28603A))
        }

        // Velo oscuro para que el texto blanco se lea bien
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x660F3D2A), Color(0xCC0F3D2A)),
                startY = 0f,
                endY = h
            )
        )
    }
}