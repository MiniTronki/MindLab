package com.mindlab.app.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.mindlab.app.ui.theme.MlBorder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------- Modelo de escena

enum class ObjKind(val label: String, val plural: String, val feminine: Boolean) {
    TREE("árbol", "árboles", false),
    HOUSE("casa", "casas", true),
    CAR("coche", "coches", false),
    SUN("sol", "soles", false),
    CLOUD("nube", "nubes", true),
    FLOWER("flor", "flores", true),
    FISH("pez", "peces", false),
    STAR("estrella", "estrellas", true),
    BALLOON("globo", "globos", false),
    UMBRELLA("paraguas", "paraguas", false),
    KITE("cometa", "cometas", true),
    BOAT("barco", "barcos", false)
}

val ObjKind.article: String get() = if (feminine) "la" else "el"
val ObjKind.indefinite: String get() = if (feminine) "una" else "un"

private val ColorNamesBase = listOf("azul", "violeta", "verde", "rojo", "amarillo", "cian")

/** Nombre del color (mismo orden que GameColors) con el género adecuado. */
fun colorName(index: Int, feminine: Boolean): String = when (index) {
    3 -> if (feminine) "roja" else "rojo"
    4 -> if (feminine) "amarilla" else "amarillo"
    else -> ColorNamesBase[index]
}

fun String.cap(): String = replaceFirstChar { it.uppercase() }

data class SceneObject(
    val kind: ObjKind,
    val colorIndex: Int,
    val col: Int,
    val row: Int,
    val x: Float,
    val y: Float
)

class Scene(val objects: List<SceneObject>, val cols: Int, val rows: Int, val focus: ObjKind) {
    fun freeSlots(): List<Pair<Int, Int>> {
        val used = objects.map { it.col to it.row }.toSet()
        return (0 until rows).flatMap { r -> (0 until cols).map { c -> c to r } }.filter { it !in used }
    }
}

class SceneDiff(val points: List<Offset>)
class DiffScenes(val a: Scene, val b: Scene, val diffs: List<SceneDiff>)
class MovedScenes(val a: Scene, val b: Scene, val moved: Set<Int>)
class MissingScenes(val a: Scene, val b: Scene, val missing: SceneObject)

object SceneFactory {
    fun layout(level: Int): Pair<Int, Int> = if (level <= 4) 4 to 3 else 5 to 4

    private fun jitter(): Float = Random.nextFloat() * 0.36f - 0.18f

    private fun place(c: Int, r: Int, cols: Int, rows: Int): Offset =
        Offset((c + 0.5f + jitter()) / cols, (r + 0.5f + jitter()) / rows)

    /** Las cuatro esquinas van primero, para que siempre estén ocupadas. */
    private fun slotOrder(cols: Int, rows: Int): List<Pair<Int, Int>> {
        val corners = listOf(0 to 0, (cols - 1) to 0, 0 to (rows - 1), (cols - 1) to (rows - 1))
        val others = (0 until rows).flatMap { r -> (0 until cols).map { c -> c to r } }
            .filter { it !in corners }.shuffled()
        return corners.shuffled() + others
    }

    /** n objetos (máx. 12): un tipo ("focus") se repite focusCount veces y el resto aparece una sola vez. */
    fun generate(n: Int, cols: Int, rows: Int, focusCount: Int): Scene {
        val slots = slotOrder(cols, rows).take(n)
        val kinds = ObjKind.values().toMutableList()
        kinds.shuffle()
        val focus = kinds.removeAt(0)
        val list = mutableListOf<ObjKind>()
        repeat(focusCount) { list.add(focus) }
        var i = 0
        while (list.size < n) {
            list.add(kinds[i % kinds.size])
            i++
        }
        list.shuffle()
        val objects = slots.mapIndexed { idx, slot ->
            val p = place(slot.first, slot.second, cols, rows)
            SceneObject(list[idx], Random.nextInt(GameColors.size), slot.first, slot.second, p.x, p.y)
        }
        return Scene(objects, cols, rows, focus)
    }

    fun makeDifferences(level: Int, count: Int): DiffScenes {
        val (cols, rows) = layout(level)
        val n = (5 + level / 2).coerceAtMost(11)
        val a = generate(n, cols, rows, 1)
        val free = a.freeSlots().shuffled().toMutableList()
        val indices = a.objects.indices.shuffled().toMutableList()
        val bObjects = ArrayList<SceneObject?>(a.objects)
        val added = mutableListOf<SceneObject>()
        val diffs = mutableListOf<SceneDiff>()
        // 0 quitar, 1 añadir, 2 cambiar color, 3 mover, 4 cambiar de objeto
        val types = if (level <= 4) listOf(0, 1, 4, 2) else listOf(2, 3, 4, 1, 0)

        repeat(count) {
            var type = types.random()
            if ((type == 1 || type == 3) && free.isEmpty()) type = 2
            if (type != 1 && indices.isEmpty()) {
                if (free.isEmpty()) return@repeat
                type = 1
            }
            if (type == 1) {
                val slot = free.removeAt(0)
                val p = place(slot.first, slot.second, cols, rows)
                added.add(SceneObject(ObjKind.values().random(), Random.nextInt(GameColors.size), slot.first, slot.second, p.x, p.y))
                diffs.add(SceneDiff(listOf(p)))
            } else {
                val idx = indices.removeAt(0)
                val o = a.objects[idx]
                val here = Offset(o.x, o.y)
                when (type) {
                    0 -> {
                        bObjects[idx] = null
                        diffs.add(SceneDiff(listOf(here)))
                    }
                    2 -> {
                        bObjects[idx] = o.copy(colorIndex = GameColors.indices.filter { it != o.colorIndex }.random())
                        diffs.add(SceneDiff(listOf(here)))
                    }
                    4 -> {
                        bObjects[idx] = o.copy(kind = ObjKind.values().filter { it != o.kind }.random())
                        diffs.add(SceneDiff(listOf(here)))
                    }
                    else -> {
                        val slot = free.removeAt(0)
                        val p = place(slot.first, slot.second, cols, rows)
                        bObjects[idx] = o.copy(col = slot.first, row = slot.second, x = p.x, y = p.y)
                        diffs.add(SceneDiff(listOf(here, p)))
                    }
                }
            }
        }
        val b = Scene(bObjects.filterNotNull() + added, cols, rows, a.focus)
        return DiffScenes(a, b, diffs)
    }

    fun makeMoved(level: Int): MovedScenes {
        val cols = 5
        val rows = 4
        val n = (5 + level).coerceAtMost(12)
        val k = (1 + (level - 1) / 3).coerceAtMost(3)
        val a = generate(n, cols, rows, if (n <= 6) 2 else Random.nextInt(2, 4))
        val free = a.freeSlots().shuffled().toMutableList()
        val moved = a.objects.indices.shuffled().take(k).toSet()
        val bObjects = a.objects.mapIndexed { i, o ->
            if (i in moved) {
                val slot = free.removeAt(0)
                val p = place(slot.first, slot.second, cols, rows)
                o.copy(col = slot.first, row = slot.second, x = p.x, y = p.y)
            } else {
                o
            }
        }
        return MovedScenes(a, Scene(bObjects, cols, rows, a.focus), moved)
    }

    fun makeMissing(level: Int): MissingScenes {
        val (cols, rows) = layout(level)
        val n = (5 + level).coerceAtMost(12)
        val a = generate(n, cols, rows, if (n <= 6) 2 else Random.nextInt(2, 4))
        val missing = a.objects.filter { it.kind != a.focus }.random()
        val b = Scene(a.objects.filter { it !== missing }, cols, rows, a.focus)
        return MissingScenes(a, b, missing)
    }
}

// ---------------------------------------------------------------- Dibujo

class Marker(val x: Float, val y: Float, val color: Color)

@Composable
fun SceneView(
    scene: Scene,
    modifier: Modifier = Modifier,
    markers: List<Marker> = emptyList(),
    onTap: ((Float, Float) -> Unit)? = null
) {
    val tapState = rememberUpdatedState(onTap)
    val shape = RoundedCornerShape(16.dp)
    var m = modifier
        .fillMaxWidth()
        .aspectRatio(scene.cols.toFloat() / scene.rows)
        .clip(shape)
        .border(1.dp, MlBorder, shape)
    if (onTap != null) {
        m = m.pointerInput(scene) {
            detectTapGestures { offset ->
                tapState.value?.invoke(offset.x / size.width, offset.y / size.height)
            }
        }
    }
    Canvas(m) {
        drawRect(Color(0xFF141A26))
        drawRect(Color(0xFF1B2A22), Offset(0f, size.height * 0.82f), Size(size.width, size.height * 0.18f))
        val cell = min(size.width / scene.cols, size.height / scene.rows)
        scene.objects.forEach { o ->
            drawSceneObject(o.kind, GameColors[o.colorIndex], Offset(o.x * size.width, o.y * size.height), cell * 0.8f)
        }
        markers.forEach { mk ->
            drawCircle(
                color = mk.color,
                radius = cell * 0.5f,
                center = Offset(mk.x * size.width, mk.y * size.height),
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

private val TrunkColor = Color(0xFF8B5E3C)
private val DarkPart = Color(0xFF2B2F3A)
private val LightPart = Color(0xFFE5E7EB)
private val StemColor = Color(0xFF3F9B5B)
private val CenterColor = Color(0xFFFFE08A)

/** Dibuja un objeto de la escena con formas sencillas. c = centro, s = tamaño aproximado. */
fun DrawScope.drawSceneObject(kind: ObjKind, color: Color, c: Offset, s: Float) {
    val h = s / 2f
    when (kind) {
        ObjKind.TREE -> {
            drawRect(TrunkColor, Offset(c.x - s * 0.07f, c.y), Size(s * 0.14f, h * 0.95f))
            drawCircle(color, s * 0.34f, Offset(c.x, c.y - h * 0.25f))
        }
        ObjKind.HOUSE -> {
            drawRect(color, Offset(c.x - h * 0.8f, c.y - h * 0.1f), Size(h * 1.6f, h * 1.0f))
            drawPath(
                Path().apply {
                    moveTo(c.x - h * 0.95f, c.y - h * 0.1f)
                    lineTo(c.x, c.y - h * 0.95f)
                    lineTo(c.x + h * 0.95f, c.y - h * 0.1f)
                    close()
                },
                LightPart
            )
            drawRect(DarkPart, Offset(c.x - h * 0.15f, c.y + h * 0.35f), Size(h * 0.3f, h * 0.55f))
        }
        ObjKind.CAR -> {
            drawRoundRect(color, Offset(c.x - h * 0.95f, c.y - h * 0.1f), Size(h * 1.9f, h * 0.6f), CornerRadius(h * 0.15f))
            drawRoundRect(color, Offset(c.x - h * 0.5f, c.y - h * 0.55f), Size(h * 1.0f, h * 0.5f), CornerRadius(h * 0.15f))
            drawCircle(DarkPart, h * 0.22f, Offset(c.x - h * 0.5f, c.y + h * 0.55f))
            drawCircle(DarkPart, h * 0.22f, Offset(c.x + h * 0.5f, c.y + h * 0.55f))
        }
        ObjKind.SUN -> {
            for (i in 0 until 8) {
                val angle = (i * PI / 4).toFloat()
                val start = Offset(c.x + cos(angle) * h * 0.65f, c.y + sin(angle) * h * 0.65f)
                val end = Offset(c.x + cos(angle) * h * 0.95f, c.y + sin(angle) * h * 0.95f)
                drawLine(color, start, end, strokeWidth = s * 0.07f, cap = StrokeCap.Round)
            }
            drawCircle(color, h * 0.5f, c)
        }
        ObjKind.CLOUD -> {
            drawCircle(color, h * 0.35f, Offset(c.x - h * 0.45f, c.y + h * 0.1f))
            drawCircle(color, h * 0.5f, Offset(c.x, c.y - h * 0.1f))
            drawCircle(color, h * 0.35f, Offset(c.x + h * 0.5f, c.y + h * 0.1f))
            drawRect(color, Offset(c.x - h * 0.45f, c.y + h * 0.1f), Size(h * 0.95f, h * 0.35f))
        }
        ObjKind.FLOWER -> {
            drawLine(StemColor, Offset(c.x, c.y), Offset(c.x, c.y + h * 0.9f), strokeWidth = s * 0.06f)
            for (i in 0 until 5) {
                val angle = (i * 2 * PI / 5).toFloat()
                drawCircle(color, h * 0.28f, Offset(c.x + cos(angle) * h * 0.4f, c.y - h * 0.2f + sin(angle) * h * 0.4f))
            }
            drawCircle(CenterColor, h * 0.2f, Offset(c.x, c.y - h * 0.2f))
        }
        ObjKind.FISH -> {
            drawOval(color, Offset(c.x - h * 0.8f, c.y - h * 0.4f), Size(h * 1.4f, h * 0.8f))
            drawPath(
                Path().apply {
                    moveTo(c.x + h * 0.5f, c.y)
                    lineTo(c.x + h * 1.0f, c.y - h * 0.4f)
                    lineTo(c.x + h * 1.0f, c.y + h * 0.4f)
                    close()
                },
                color
            )
            drawCircle(DarkPart, h * 0.07f, Offset(c.x - h * 0.45f, c.y - h * 0.1f))
        }
        ObjKind.STAR -> {
            val path = Path()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) h * 0.95f else h * 0.4f
                val angle = (-PI / 2 + i * PI / 5).toFloat()
                val px = c.x + cos(angle) * r
                val py = c.y + sin(angle) * r
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color)
        }
        ObjKind.BALLOON -> {
            drawOval(color, Offset(c.x - h * 0.45f, c.y - h * 0.85f), Size(h * 0.9f, h * 1.1f))
            drawLine(LightPart, Offset(c.x, c.y + h * 0.25f), Offset(c.x, c.y + h * 0.95f), strokeWidth = s * 0.03f)
        }
        ObjKind.UMBRELLA -> {
            drawArc(color, 180f, 180f, true, Offset(c.x - h * 0.9f, c.y - h * 0.8f), Size(h * 1.8f, h * 1.6f))
            drawLine(LightPart, Offset(c.x, c.y), Offset(c.x, c.y + h * 0.8f), strokeWidth = s * 0.05f)
        }
        ObjKind.KITE -> {
            drawPath(
                Path().apply {
                    moveTo(c.x, c.y - h * 0.95f)
                    lineTo(c.x + h * 0.55f, c.y - h * 0.1f)
                    lineTo(c.x, c.y + h * 0.5f)
                    lineTo(c.x - h * 0.55f, c.y - h * 0.1f)
                    close()
                },
                color
            )
            drawLine(LightPart, Offset(c.x, c.y + h * 0.5f), Offset(c.x - h * 0.3f, c.y + h * 0.95f), strokeWidth = s * 0.03f)
        }
        ObjKind.BOAT -> {
            drawPath(
                Path().apply {
                    moveTo(c.x - h * 0.9f, c.y + h * 0.3f)
                    lineTo(c.x + h * 0.9f, c.y + h * 0.3f)
                    lineTo(c.x + h * 0.6f, c.y + h * 0.8f)
                    lineTo(c.x - h * 0.6f, c.y + h * 0.8f)
                    close()
                },
                TrunkColor
            )
            drawPath(
                Path().apply {
                    moveTo(c.x, c.y - h * 0.9f)
                    lineTo(c.x, c.y + h * 0.2f)
                    lineTo(c.x + h * 0.7f, c.y + h * 0.2f)
                    close()
                },
                color
            )
        }
    }
}
