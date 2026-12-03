package com.example.myapplication_completo.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.auth.Resultado
import com.example.myapplication_completo.auth.RolUsuario
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.auth.UsuarioRepositorio
import com.example.myapplication_completo.components.AgroIconos
import com.example.myapplication_completo.components.Insignia
import com.example.myapplication_completo.components.Tarjeta
import com.example.myapplication_completo.ui.theme.*

private fun etiquetaRol(rol: RolUsuario?) = rol?.etiqueta ?: RolUsuario.TECNICO.etiqueta

@Composable
fun PantallaPerfil(
    onAbrirFormulario: (String) -> Unit,
    onSimularAlerta: () -> Unit = {},
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val u = SesionManager.usuarioActual
    val esSupervisor = u?.rol == RolUsuario.SUPERVISOR
    val esGerente = u?.rol == RolUsuario.GERENTE
    val iniciales = (u?.nombre ?: "AA").split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }

    // Lista de usuarios: se descarga del servidor, se copia en SQLite y la UI la observa desde ahí.
    val dao = remember { AppDatabase.getInstance(context).usuarioDao() }
    val usuarios = remember(dao) { dao.observarUsuarios() }.collectAsState(initial = emptyList()).value
    var estadoSync by remember { mutableStateOf("Sincronizando…") }
    LaunchedEffect(Unit) {
        estadoSync = when (val r = UsuarioRepositorio.sincronizar(context)) {
            is Resultado.Ok -> "Sincronizado con el servidor"
            is Resultado.Error -> r.mensaje
        }
    }

    val textoAcceso = when (u?.rol) {
        RolUsuario.SUPERVISOR -> "Completo (Operaciones)"
        RolUsuario.GERENTE -> "Ejecutivo (Resumen del predio)"
        RolUsuario.TECNICO, null -> "Solo lectura"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text("Perfil", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
        Text("Cuenta y sesión", fontSize = 14.sp, color = AgroTextoSuave)

        Spacer(Modifier.height(18.dp))
        Tarjeta(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(AgroVerde), contentAlignment = Alignment.Center) {
                        Text(iniciales, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(u?.nombre ?: "Usuario", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                        Text("${u?.cargo ?: ""} · ${etiquetaRol(u?.rol)}", fontSize = 14.sp, color = AgroTextoSuave)
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = AgroBorde)
                FilaPerfil("Correo", u?.email ?: "—")
                HorizontalDivider(color = AgroBorde)
                FilaPerfil("Turno", u?.turno ?: "—")
                HorizontalDivider(color = AgroBorde)
                FilaPerfil("Acceso", textoAcceso)
                HorizontalDivider(color = AgroBorde)
                FilaPerfil("Predio", "Agrícola FRUTIS")
            }
        }

        // Formularios operativos: solo Supervisor
        if (esSupervisor) {
            Spacer(Modifier.height(18.dp))
            Text("Formularios", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
            listOf(
                "reporte" to "Reporte en terreno",
                "umbrales" to "Configurar umbrales",
                "perfil" to "Editar perfil",
                "clave" to "Cambiar contraseña"
            ).forEach { (tipo, etiqueta) ->
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onAbrirFormulario(tipo) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(24.dp)
                ) { Text(etiqueta) }
            }
        }

        // Lista de usuarios registrados: Supervisor y Gerente
        if (esSupervisor || esGerente) {
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Usuarios registrados", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
                Text("${usuarios.size} en total", fontSize = 13.sp, color = AgroTextoSuave)
            }
            Text(estadoSync, fontSize = 12.sp, color = AgroTextoSuave)
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    usuarios.forEachIndexed { i, user ->
                        if (i > 0) HorizontalDivider(color = AgroBorde)
                        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(AgroIconos.Usuarios, null, tint = AgroVerde, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.nombre + if (user.id == u?.id) " (tú)" else "", fontWeight = FontWeight.ExtraBold, color = AgroTexto, fontSize = 15.sp)
                                Text(user.email, fontSize = 12.sp, color = AgroTextoSuave)
                            }
                            val tonoRol = when (user.rol) {
                                RolUsuario.TECNICO -> Tono.Azul
                                RolUsuario.SUPERVISOR -> Tono.Verde
                                RolUsuario.GERENTE -> Tono.Ambar
                            }
                            Insignia(etiquetaRol(user.rol), tonoRol, tamanoTexto = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onSimularAlerta,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AgroVerde,
                contentColor = Color.White
            )
        ) {
            Text("Simular alerta (Mensaje o Llamada)", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                SesionManager.cerrarSesion(context)
                onCerrarSesion()
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(27.dp),
            border = BorderStroke(1.dp, AgroRojo),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = AgroRojo)
        ) {
            Icon(AgroIconos.Salir, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun FilaPerfil(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, fontSize = 14.sp, color = AgroTextoSuave, fontWeight = FontWeight.Medium)
        Text(valor, fontSize = 14.sp, color = AgroTexto, fontWeight = FontWeight.Bold)
    }
}