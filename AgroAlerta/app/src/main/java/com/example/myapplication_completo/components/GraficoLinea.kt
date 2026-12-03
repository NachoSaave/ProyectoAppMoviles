package com.example.myapplication_completo.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication_completo.ui.theme.AgroBorde
import com.example.myapplication_completo.ui.theme.AgroVerde

/** Línea suavizada con dos guías horizontales tenues (sin ejes numéricos). */
@Composable
fun GraficoLinea(
    puntos: List<Float>,
    modifier: Modifier = Modifier,
    alto: Dp = 90.dp,
    color: Color = AgroVerde
) {
    Canvas(modifier = modifier.fillMaxWidth().height(alto)) {
        val margen = 8.dp.toPx()
        val area = size.height - margen * 2

        // Guías
        listOf(1f / 3f, 2f / 3f).forEach { f ->
            val y = margen + area * f
            drawLine(
                color = AgroBorde,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (puntos.size < 2) return@Canvas
        val min = puntos.min()
        val max = puntos.max()
        val rango = (max - min).takeIf { it > 0f } ?: 1f
        val paso = size.width / (puntos.size - 1)

        fun x(i: Int) = paso * i
        fun y(v: Float) = margen + area * (1f - (v - min) / rango)

        val path = Path().apply {
            moveTo(x(0), y(puntos[0]))
            for (i in 1 until puntos.size) {
                val x0 = x(i - 1)
                val y0 = y(puntos[i - 1])
                val x1 = x(i)
                val y1 = y(puntos[i])
                val medio = (x1 - x0) / 2f
                cubicTo(x0 + medio, y0, x1 - medio, y1, x1, y1)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
