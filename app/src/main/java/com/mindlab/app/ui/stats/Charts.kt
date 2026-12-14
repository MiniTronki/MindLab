package com.mindlab.app.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import kotlin.math.max

/** Gráfico de línea: los valores nulos dejan un hueco. Escala de 0 a maxValue. */
@Composable
fun LineChart(values: List<Float?>, labels: List<String>, maxValue: Float = 100f) {
    val lineColor = MaterialTheme.colorScheme.primary
    Column {
        Canvas(Modifier.fillMaxWidth().height(140.dp)) {
            val inset = 8.dp.toPx()
            val w = size.width - 2 * inset
            val h = size.height
            listOf(0f, 0.5f, 1f).forEach { f ->
                val y = h - h * f
                drawLine(MlBorder, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            }
            val n = values.size
            val step = if (n > 1) w / (n - 1) else 0f
            var previous: Offset? = null
            values.forEachIndexed { i, v ->
                if (v == null) {
                    previous = null
                } else {
                    val point = Offset(inset + i * step, h - h * (v / maxValue).coerceIn(0f, 1f))
                    val from = previous
                    if (from != null) drawLine(lineColor, from, point, 3.dp.toPx())
                    drawCircle(lineColor, 4.dp.toPx(), point)
                    previous = point
                }
            }
        }
        if (labels.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(labels.first(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(labels[labels.size / 2], style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(labels.last(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Gráfico de barras verticales animado. */
@Composable
fun BarChart(values: List<Float>, labels: List<String>, barColor: Color = MaterialTheme.colorScheme.primary) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(700))
    }
    val track = MaterialTheme.colorScheme.surfaceVariant
    val maxValue = max(values.maxOrNull() ?: 0f, 0.0001f)
    Column {
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val n = values.size
            val gap = 10.dp.toPx()
            val barW = (size.width - gap * (n - 1)) / n
            val radius = CornerRadius(6.dp.toPx())
            values.forEachIndexed { i, v ->
                val x = i * (barW + gap)
                drawRoundRect(track, Offset(x, 0f), Size(barW, size.height), radius)
                if (v > 0f) {
                    val bar = max(6.dp.toPx(), size.height * (v / maxValue) * progress.value)
                    drawRoundRect(barColor, Offset(x, size.height - bar), Size(barW, bar), radius)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            labels.forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Barra horizontal con etiqueta y valor. fraction va de 0 a 1. */
@Composable
fun HBar(label: String, valueText: String, fraction: Float, color: Color = MaterialTheme.colorScheme.primary) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().background(color))
        }
    }
}

/** Barra apilada de aciertos (verde) y errores (rojo). */
@Composable
fun StackedBar(label: String, correct: Int, wrong: Int) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("$correct aciertos · $wrong errores", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (correct > 0) Box(Modifier.weight(correct.toFloat()).fillMaxHeight().background(MlSuccess))
            if (wrong > 0) Box(Modifier.weight(wrong.toFloat()).fillMaxHeight().background(MlError))
        }
    }
}
