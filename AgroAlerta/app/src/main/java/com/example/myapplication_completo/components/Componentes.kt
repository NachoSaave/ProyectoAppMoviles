package com.example.myapplication_completo.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication_completo.data.Alerta
import com.example.myapplication_completo.data.Severidad
import com.example.myapplication_completo.ui.theme.AgroBorde
import com.example.myapplication_completo.ui.theme.AgroRojoBorde
import com.example.myapplication_completo.ui.theme.AgroNeutroSuave
import com.example.myapplication_completo.ui.theme.AgroTexto
import com.example.myapplication_completo.ui.theme.AgroTextoSuave
import com.example.myapplication_completo.ui.theme.AgroVerde
import com.example.myapplication_completo.ui.theme.AgroVerdeOscuro
import com.example.myapplication_completo.ui.theme.AgroVerdeSuave
import com.example.myapplication_completo.ui.theme.Tono

/** Insignia redondeada ("Crítica", "Normal", "Sin atender"...). */
@Composable
fun Insignia(
    texto: String,
    tono: Tono,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    punto: Boolean = false,
    tamanoTexto: TextUnit = 12.sp
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(tono.bg)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = tono.fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
        }
        if (punto) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(tono.fg))
            Spacer(Modifier.width(7.dp))
        }
        Text(texto, color = tono.fg, fontSize = tamanoTexto, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** Tarjeta blanca con borde fino y, opcionalmente, una barra de acento a la izquierda. */
@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    colorBorde: Color = AgroBorde,
    acento: Color? = null,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(16.dp)
    val base = modifier
        .clip(forma)
        .background(Color.White)
        .border(BorderStroke(1.dp, colorBorde), forma)
    val conClick = if (onClick != null) base.clickable(onClick = onClick) else base
    Row(conClick.height(IntrinsicSize.Min)) {
        if (acento != null) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(acento))
        }
        Column(modifier = Modifier.weight(1f), content = contenido)
    }
}

/** Cuadrado redondeado con ícono tintado. */
@Composable
fun IconoCuadro(
    icono: ImageVector,
    tono: Tono,
    modifier: Modifier = Modifier,
    tamano: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(RoundedCornerShape(12.dp))
            .background(tono.bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = tono.fg, modifier = Modifier.size(tamano * 0.55f))
    }
}

/** Franja informativa (en línea, sin señal, sincronizado...). */
@Composable
fun Banner(
    icono: ImageVector,
    texto: String,
    tono: Tono,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(tono.bg)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = tono.fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto, color = tono.fg, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

/** Botón circular de la campana de notificaciones. */
@Composable
fun BotonCampana(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(AgroNeutroSuave)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(AgroIconos.Campana, contentDescription = "Notificaciones", tint = AgroTexto, modifier = Modifier.size(22.dp))
    }
}

/** Botón circular de volver. */
@Composable
fun BotonAtras(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(AgroNeutroSuave)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(AgroIconos.Atras, contentDescription = "Volver", tint = AgroTexto, modifier = Modifier.size(22.dp))
    }
}

/** Encabezado de pantallas principales: título, subtítulo y campana. */
@Composable
fun EncabezadoPantalla(
    titulo: String,
    subtitulo: String,
    onCampana: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
            Text(subtitulo, fontSize = 14.sp, color = AgroTextoSuave)
        }
        BotonCampana(onCampana)
    }
}

/** Encabezado de pantallas de detalle: botón atrás, título y subtítulo. */
@Composable
fun EncabezadoDetalle(
    titulo: String,
    subtitulo: String,
    onAtras: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BotonAtras(onAtras)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(titulo, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AgroVerdeOscuro)
            Text(subtitulo, fontSize = 13.sp, color = AgroTextoSuave)
        }
    }
}

/** Título de sección con acción opcional a la derecha. */
@Composable
fun TituloSeccion(
    texto: String,
    modifier: Modifier = Modifier,
    accion: String? = null,
    onAccion: (() -> Unit)? = null,
    insigniaConteo: Int? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(texto, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (insigniaConteo != null) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Tono.Rojo.bg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(insigniaConteo.toString(), color = Tono.Rojo.fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.width(10.dp))
            }
            if (accion != null) {
                val m = if (onAccion != null) Modifier.clickable(onClick = onAccion) else Modifier
                Text(accion, color = AgroVerde, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = m)
            }
        }
    }
}

/** Tarjeta de lectura (temperatura, humedad, etc.). */
@Composable
fun MetricaTarjeta(
    icono: ImageVector,
    tonoIcono: Tono,
    etiqueta: String,
    valor: String,
    estado: String,
    tonoEstado: Tono,
    modifier: Modifier = Modifier,
    compacta: Boolean = false
) {
    Tarjeta(modifier = modifier) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = if (compacta) 12.dp else 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCuadro(icono, tonoIcono, tamano = if (compacta) 26.dp else 30.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    etiqueta,
                    fontSize = if (compacta) 12.sp else 13.sp,
                    color = AgroTextoSuave,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    valor,
                    fontSize = if (compacta) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AgroTexto,
                    maxLines = 1
                )
                Text(estado, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tonoEstado.fg, maxLines = 1)
            }
        }
    }
}

/** Chip de filtro ("Todos 3", "Atención 1"...). */
@Composable
fun FiltroChip(
    texto: String,
    conteo: Int,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo = if (seleccionado) AgroVerdeOscuro else Color.White
    val contenido = if (seleccionado) Color.White else AgroTexto
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(fondo)
            .border(1.dp, if (seleccionado) AgroVerdeOscuro else AgroBorde, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (seleccionado) {
            Icon(AgroIconos.Check, contentDescription = null, tint = contenido, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(texto, color = contenido, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(6.dp))
        Text(
            conteo.toString(),
            color = if (seleccionado) Color.White.copy(alpha = 0.85f) else AgroTextoSuave,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Tarjeta/ítem de alerta usada en el inicio y en el listado de alertas. */
@Composable
fun AlertaItem(
    alerta: Alerta,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val critica = alerta.severidad == Severidad.Critica && !alerta.atendida
    Tarjeta(
        modifier = modifier.fillMaxWidth(),
        colorBorde = if (critica) AgroRojoBorde else AgroBorde,
        acento = if (critica) AgroRojoBorde else null,
        onClick = onClick
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            IconoCuadro(iconoDeAlerta(alerta.tipo), alerta.severidad.tono, tamano = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Insignia(alerta.severidad.etiqueta, alerta.severidad.tono)
                    Text(alerta.hora, fontSize = 13.sp, color = AgroTextoSuave, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = AgroTexto, lineHeight = 21.sp)
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        subtitulo,
                        fontSize = 13.sp,
                        color = AgroTextoSuave,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        alerta.estado.etiqueta,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = alerta.estado.tono.fg
                    )
                }
            }
        }
    }
}

/** Fondo verde suave reutilizable (p. ej. aviso de conexión protegida). */
@Composable
fun CajaInformativa(
    icono: ImageVector,
    texto: String,
    modifier: Modifier = Modifier,
    fondo: Color = AgroVerdeSuave,
    colorTexto: Color = AgroVerdeOscuro,
    colorIcono: Color = AgroVerde
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(fondo)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(texto, color = colorTexto, fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 18.sp)
    }
}
