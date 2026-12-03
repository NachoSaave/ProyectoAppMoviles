package com.example.myapplication_completo.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.ToggleOn
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapplication_completo.data.TipoAlerta
import com.example.myapplication_completo.data.TipoEquipo
import com.example.myapplication_completo.data.TipoLectura

/** Todos los íconos de la app en un solo lugar. */
object AgroIconos {
    // Navegación
    val Inicio = Icons.Outlined.Home
    val InicioActivo = Icons.Filled.Home
    val Cuarteles = Icons.Outlined.Map
    val CuartelesActivo = Icons.Filled.Map
    val Sensores = Icons.Outlined.Sensors
    val SensoresActivo = Icons.Filled.Sensors
    val Historial = Icons.Outlined.History
    val HistorialActivo = Icons.Filled.History
    val Alertas = Icons.Outlined.Notifications
    val AlertasActivo = Icons.Filled.Notifications
    val Perfil = Icons.Outlined.Person
    val PerfilActivo = Icons.Filled.Person

    // Usuarios
    val Editar = Icons.Outlined.Edit
    val Eliminar = Icons.Outlined.Delete
    val AgregarUsuario = Icons.Outlined.PersonAdd
    val Usuarios = Icons.Outlined.Group

    // Generales
    val Campana = Icons.Outlined.Notifications
    val Atras = Icons.AutoMirrored.Outlined.ArrowBack
    val Chevron = Icons.AutoMirrored.Outlined.KeyboardArrowRight
    val Desplegar = Icons.Outlined.KeyboardArrowDown
    val Check = Icons.Outlined.Check
    val Buscar = Icons.Outlined.Search
    val Filtros = Icons.Outlined.Tune
    val Reloj = Icons.Outlined.Schedule
    val Sync = Icons.Outlined.Sync
    val Info = Icons.Outlined.Info
    val Planta = Icons.Outlined.Eco
    val Salir = Icons.AutoMirrored.Outlined.Logout

    // Estado / conectividad
    val NubeOk = Icons.Outlined.CloudDone
    val NubeOff = Icons.Outlined.CloudOff
    val Escudo = Icons.Outlined.VerifiedUser

    // Alertas
    val Advertencia = Icons.Outlined.WarningAmber
    val Error = Icons.Outlined.ErrorOutline
    val CheckCirculo = Icons.Outlined.CheckCircle
    val Atendida = Icons.Outlined.TaskAlt
    val NuevaNota = Icons.Outlined.NoteAdd

    // Login
    val Correo = Icons.Outlined.Email
    val Candado = Icons.Outlined.Lock
    val Ojo = Icons.Outlined.Visibility
    val OjoOff = Icons.Outlined.VisibilityOff
    val Ingresar = Icons.AutoMirrored.Outlined.Login

    // Lecturas
    val Temperatura = Icons.Outlined.Thermostat
    val HumedadSuelo = Icons.Outlined.WaterDrop
    val HumedadRelativa = Icons.Outlined.Opacity
    val Radiacion = Icons.Outlined.WbSunny
    val Estanque = Icons.Outlined.Waves
    val Caudal = Icons.Outlined.Speed
}

fun iconoDeAlerta(tipo: TipoAlerta): ImageVector = when (tipo) {
    TipoAlerta.Helada -> Icons.Outlined.AcUnit
    TipoAlerta.Estanque -> Icons.Outlined.Waves
    TipoAlerta.Fuga -> Icons.Outlined.Colorize
    TipoAlerta.Presion -> Icons.Outlined.Speed
    TipoAlerta.Sensor -> Icons.Outlined.Sensors
}

fun iconoDeEquipo(tipo: TipoEquipo): ImageVector = when (tipo) {
    TipoEquipo.Electrovalvulas -> Icons.Outlined.ToggleOn
    TipoEquipo.Bomba -> Icons.Outlined.PowerSettingsNew
    TipoEquipo.AntiHeladas -> Icons.Outlined.AcUnit
}

fun iconoDeLectura(tipo: TipoLectura): ImageVector = when (tipo) {
    TipoLectura.Temperatura -> Icons.Outlined.Thermostat
    TipoLectura.Umbral -> Icons.Outlined.Tune
    TipoLectura.HumedadRelativa -> Icons.Outlined.Opacity
    TipoLectura.Nivel -> Icons.Outlined.Waves
    TipoLectura.Caudal -> Icons.Outlined.Speed
    TipoLectura.Presion -> Icons.Outlined.Speed
}
