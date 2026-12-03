package com.example.myapplication_completo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication_completo.auth.AppDatabase
import com.example.myapplication_completo.auth.SesionManager
import com.example.myapplication_completo.auth.UsuarioInicializador
import com.example.myapplication_completo.data.PredioSincronizador
import com.example.myapplication_completo.nav.AppNavegar
import com.example.myapplication_completo.nav.BarraNavegacion
import com.example.myapplication_completo.nav.Rutas
import com.example.myapplication_completo.nav.rutaInicioDeRol
import com.example.myapplication_completo.ui.theme.AgroAlertaTheme
import com.example.myapplication_completo.ui.theme.AgroFondo
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AgroAlertaTheme {
                var destinoInicial by remember { mutableStateOf<String?>(null) }
                var mensajeError by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    try {
                        // 1. Abrir Room (caché local)  2. Sembrar usuarios demo para el ingreso sin conexión
                        AppDatabase.getInstance(applicationContext)
                        UsuarioInicializador.crearUsuarioDemoSiNoExiste(applicationContext)

                        // 3. Restaurar sesión recordada
                        destinoInicial = if (SesionManager.restaurar(applicationContext)) {
                            rutaInicioDeRol()
                        } else {
                            Rutas.LOGIN
                        }

                        // 4. Traer sensores, lecturas y actuadores desde la base de datos del servidor
                        //    cada pocos segundos (la copia local en Room solo sirve sin conexión)
                        launch {
                            PredioSincronizador.ejecutar(applicationContext)
                        }
                    } catch (e: Exception) {
                        mensajeError = e.message ?: "Error al iniciar la aplicación"
                    }
                }

                val navController = rememberNavController()
                val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = AgroFondo,
                    // Cada pantalla gestiona su propio inset superior.
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (destinoInicial != null) {
                            BarraNavegacion(rutaActual = rutaActual, navController = navController)
                        }
                    }
                ) { innerPadding ->
                    val contenido = Modifier
                        .fillMaxSize()
                        .padding(PaddingValues(bottom = innerPadding.calculateBottomPadding()))

                    val destino = destinoInicial
                    when {
                        destino != null -> AppNavegar(
                            navController = navController,
                            destinoInicial = destino,
                            modifier = contenido
                        )

                        mensajeError != null -> Box(contenido, contentAlignment = Alignment.Center) {
                            Text(
                                "Error al iniciar AgroAlerta:\n$mensajeError",
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        else -> Box(contenido, contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
//Test numero 5