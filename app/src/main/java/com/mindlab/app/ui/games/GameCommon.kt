package com.mindlab.app.ui.games

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindlab.app.ui.theme.MlBlue
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess

/** Resultado de una ronda: lo que cada ejercicio devuelve al terminar. score va de 0 a 100. */
class RoundResult(
    val correct: Boolean,
    val score: Int,
    val durationMs: Long,
    /** Identificador del contenido jugado (banco de preguntas). Evita repetir preguntas ya vistas. */
    val contentId: String = ""
)

enum class Phase { READY, SHOW, BLANK, RECALL, FEEDBACK }

val GameColors = listOf(
    Color(0xFF2E90FF), Color(0xFF8B5CF6), Color(0xFF34D399),
    Color(0xFFF87171), Color(0xFFFBBF24), Color(0xFF22D3EE)
)

enum class ShapeKind { CIRCLE, SQUARE, TRIANGLE, DIAMOND, PLUS }

data class GamePair(val kind: ShapeKind, val colorIndex: Int)

val AllPairs: List<GamePair> =
    ShapeKind.values().flatMap { kind -> GameColors.indices.map { c -> GamePair(kind, c) } }

fun nowMs(): Long = SystemClock.elapsedRealtime()

fun formatSeconds(ms: Long): String = "${ms / 1000}.${(ms % 1000) / 100} s"

/** 100 si se tarda la mitad del tiempo de referencia o menos; 50 al igualarlo; 0 al superarlo un 50 %. */
fun speedScore(timeMs: Long, parMs: Long): Int =
    (150f - timeMs * 100f / parMs).coerceIn(0f, 100f).toInt()

@Composable
fun GameBody(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content
    )
}

@Composable
fun GameTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
fun GameHint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun CountdownBar(durationMs: Long, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(durationMs) {
        progress.animateTo(0f, tween(durationMs.toInt(), easing = LinearEasing))
    }
    LinearProgressIndicator(
        progress = { progress.value },
        modifier = modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
}

@Composable
fun FeedbackBar(correct: Boolean, title: String, detail: String, onContinue: () -> Unit) {
    val color = if (correct) MlSuccess else MlError
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, color)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            if (detail.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("Continuar") }
        }
    }
}

@Composable
fun Tile(
    modifier: Modifier = Modifier,
    borderColor: Color = MlBorder,
    fill: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    var m = modifier.clip(shape).background(fill).border(2.dp, borderColor, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Box(modifier = m, contentAlignment = Alignment.Center, content = content)
}

@Composable
fun <T> SquareGrid(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    spacing: Dp = 8.dp,
    aspect: Float = 1f,
    cell: @Composable (Int, T) -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)) {
        items.chunked(columns).forEachIndexed { r, rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                rowItems.forEachIndexed { c, item ->
                    Box(Modifier.weight(1f).aspectRatio(aspect)) { cell(r * columns + c, item) }
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun ShapeIcon(pair: GamePair, modifier: Modifier = Modifier) {
    val color = GameColors[pair.colorIndex]
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        when (pair.kind) {
            ShapeKind.CIRCLE -> drawCircle(color, radius = size.minDimension * 0.38f)
            ShapeKind.SQUARE -> drawRoundRect(
                color,
                Offset(w * 0.14f, h * 0.14f),
                Size(w * 0.72f, h * 0.72f),
                CornerRadius(w * 0.08f)
            )
            ShapeKind.TRIANGLE -> drawPath(
                Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    lineTo(w * 0.9f, h * 0.86f)
                    lineTo(w * 0.1f, h * 0.86f)
                    close()
                },
                color
            )
            ShapeKind.DIAMOND -> drawPath(
                Path().apply {
                    moveTo(w * 0.5f, h * 0.06f)
                    lineTo(w * 0.92f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.94f)
                    lineTo(w * 0.08f, h * 0.5f)
                    close()
                },
                color
            )
            ShapeKind.PLUS -> {
                drawRect(color, Offset(w * 0.38f, h * 0.1f), Size(w * 0.24f, h * 0.8f))
                drawRect(color, Offset(w * 0.1f, h * 0.38f), Size(w * 0.8f, h * 0.24f))
            }
        }
    }
}

@Composable
fun PatternGrid(n: Int, filled: Set<Int>, modifier: Modifier = Modifier, color: Color = MlBlue) {
    Canvas(modifier) {
        val gap = size.minDimension * 0.04f
        val cell = (size.minDimension - gap * (n - 1)) / n
        for (r in 0 until n) {
            for (c in 0 until n) {
                val on = (r * n + c) in filled
                drawRoundRect(
                    if (on) color else Color(0x1AFFFFFF),
                    Offset(c * (cell + gap), r * (cell + gap)),
                    Size(cell, cell),
                    CornerRadius(cell * 0.2f)
                )
            }
        }
    }
}

@Composable
fun NumberKeypad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    canSubmit: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("123", "456", "789").forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { ch ->
                    OutlinedButton(
                        onClick = { onDigit(ch) },
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) { Text(ch.toString(), fontSize = 20.sp) }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBackspace, modifier = Modifier.weight(1f).height(56.dp)) {
                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Borrar")
            }
            OutlinedButton(onClick = { onDigit('0') }, modifier = Modifier.weight(1f).height(56.dp)) {
                Text("0", fontSize = 20.sp)
            }
            Button(onClick = onSubmit, enabled = canSubmit, modifier = Modifier.weight(1f).height(56.dp)) {
                Icon(Icons.Filled.Check, contentDescription = "Comprobar")
            }
        }
    }
}
