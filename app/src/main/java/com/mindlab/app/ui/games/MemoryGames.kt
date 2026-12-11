package com.mindlab.app.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindlab.app.content.WordBank
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.ui.theme.MlBlue
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

/**
 * Mecánica común: se muestran elementos un tiempo, se ocultan y hay que marcar los que se vieron.
 * La usan Memoria visual, espacial y de palabras.
 */
@Composable
fun <T> SelectRecallGame(
    options: List<T>,
    targets: Set<Int>,
    columns: Int,
    showMs: Long,
    showTitle: String,
    recallTitle: String,
    fx: FeedbackManager,
    onFinished: (RoundResult) -> Unit,
    showContent: @Composable () -> Unit,
    optionContent: @Composable (T) -> Unit,
    cellAspect: Float = 1f
) {
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var recallStart by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }
    val k = targets.size

    LaunchedEffect(Unit) {
        delay(showMs)
        recallStart = nowMs()
        phase = Phase.RECALL
    }

    fun toggle(i: Int) {
        selected = if (i in selected) selected - i else if (selected.size < k) selected + i else selected
    }

    fun evaluate() {
        val hits = selected.count { it in targets }
        val ok = hits == k
        result = RoundResult(ok, hits * 100 / k, nowMs() - recallStart)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    GameBody {
        if (phase == Phase.SHOW) {
            GameTitle(showTitle)
            CountdownBar(showMs)
            showContent()
        } else {
            GameTitle(if (phase == Phase.RECALL) "$recallTitle (${selected.size}/$k)" else recallTitle)
            SquareGrid(options, columns, aspect = cellAspect) { index, item ->
                val isTarget = index in targets
                val isSelected = index in selected
                val border = if (phase == Phase.FEEDBACK) {
                    when {
                        isTarget && isSelected -> MlSuccess
                        isTarget -> MlViolet
                        isSelected -> MlError
                        else -> MlBorder
                    }
                } else if (isSelected) MlBlue else MlBorder
                val click: (() -> Unit)? = if (phase == Phase.RECALL) ({ toggle(index) }) else null
                Tile(
                    modifier = Modifier.fillMaxSize(),
                    borderColor = border,
                    fill = if (isSelected) MlBlue.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                    onClick = click
                ) { optionContent(item) }
            }
            if (phase == Phase.RECALL) {
                Button(
                    onClick = { evaluate() },
                    enabled = selected.size == k,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Comprobar") }
            }
            val r = result
            if (r != null) {
                val hits = selected.count { it in targets }
                FeedbackBar(
                    correct = r.correct,
                    title = if (r.correct) "¡Perfecto!" else "Has acertado $hits de $k",
                    detail = "Verde: acertadas. Violeta: se te escaparon. Rojo: no estaban.",
                    onContinue = { onFinished(r) }
                )
            }
        }
    }
}

@Composable
fun VisualMemoryGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember {
        val k = 2 + (level + 1) / 2
        val pool = AllPairs.shuffled()
        val seen = pool.take(k)
        val options = (seen + pool.drop(k).take(k)).shuffled()
        Triple(k, seen, options)
    }
    val k = setup.first
    val seen = setup.second
    val options = setup.third
    val targets = remember { options.indices.filter { options[it] in seen }.toSet() }

    SelectRecallGame(
        options = options,
        targets = targets,
        columns = 4,
        showMs = 1200L + 600L * k,
        showTitle = "Memoriza las figuras",
        recallTitle = "Marca las figuras que viste",
        fx = fx,
        onFinished = onFinished,
        showContent = {
            SquareGrid(seen, columns = 4) { _, pair ->
                Tile(Modifier.fillMaxSize()) { ShapeIcon(pair, Modifier.fillMaxSize().padding(10.dp)) }
            }
        },
        optionContent = { pair -> ShapeIcon(pair, Modifier.fillMaxSize().padding(10.dp)) }
    )
}

@Composable
fun SpatialMemoryGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val n = when {
        level <= 2 -> 3
        level <= 5 -> 4
        level <= 8 -> 5
        else -> 6
    }
    val k = (2 + (level + 1) / 2).coerceAtMost(n * n / 2)
    val cells = remember { (0 until n * n).toList() }
    val targets = remember { cells.shuffled().take(k).toSet() }

    SelectRecallGame(
        options = cells,
        targets = targets,
        columns = n,
        showMs = 1500L + 350L * k,
        showTitle = "Memoriza las casillas iluminadas",
        recallTitle = "Marca las casillas que se iluminaron",
        fx = fx,
        onFinished = onFinished,
        showContent = {
            SquareGrid(cells, columns = n) { index, _ ->
                val lit = index in targets
                Tile(
                    modifier = Modifier.fillMaxSize(),
                    borderColor = if (lit) MlBlue else MlBorder,
                    fill = if (lit) MlBlue else MaterialTheme.colorScheme.surface
                ) {}
            }
        },
        optionContent = { }
    )
}

@Composable
fun WordMemoryGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val k = 3 + level
    val setup = remember {
        val words = WordBank.words.shuffled().take(2 * k)
        val seen = words.take(k)
        val options = words.shuffled()
        Pair(seen, options)
    }
    val seen = setup.first
    val options = setup.second
    val targets = remember { options.indices.filter { options[it] in seen }.toSet() }

    SelectRecallGame(
        options = options,
        targets = targets,
        columns = 3,
        cellAspect = 2.2f,
        showMs = 1500L + 900L * k,
        showTitle = "Memoriza las palabras",
        recallTitle = "Marca las palabras que viste",
        fx = fx,
        onFinished = onFinished,
        showContent = {
            SquareGrid(seen, columns = 3, aspect = 2.2f) { _, word ->
                Tile(Modifier.fillMaxSize()) {
                    Text(word, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        optionContent = { word -> Text(word, style = MaterialTheme.typography.bodyMedium) }
    )
}

@Composable
fun NumberMemoryGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val digits = 2 + level
    val target = remember { buildString { repeat(digits) { append(Random.nextInt(10)) } } }
    val showMs = 800L + 450L * digits
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var typed by remember { mutableStateOf("") }
    var start by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(Unit) {
        delay(showMs)
        start = nowMs()
        phase = Phase.RECALL
    }

    fun submit() {
        val matches = target.indices.count { typed.getOrNull(it) == target[it] }
        val ok = typed == target
        result = RoundResult(ok, matches * 100 / digits, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    GameBody {
        if (phase == Phase.SHOW) {
            GameTitle("Memoriza el número")
            CountdownBar(showMs)
            Text(
                target.toList().joinToString(" "),
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        } else {
            GameTitle("Escribe el número")
            val shown = (typed + "_".repeat(digits - typed.length)).toList().joinToString(" ")
            Text(
                shown,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            val r = result
            if (r == null) {
                NumberKeypad(
                    onDigit = { ch -> if (typed.length < digits) typed += ch },
                    onBackspace = { if (typed.isNotEmpty()) typed = typed.dropLast(1) },
                    onSubmit = { submit() },
                    canSubmit = typed.length == digits
                )
            } else {
                FeedbackBar(
                    correct = r.correct,
                    title = if (r.correct) "¡Correcto!" else "No coincide",
                    detail = "Era $target. Tú escribiste $typed.",
                    onContinue = { onFinished(r) }
                )
            }
        }
    }
}

@Composable
fun SequenceMemoryGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val length = 2 + level
    val seq = remember { List(length) { Random.nextInt(4) } }
    val onMs = (620L - 30L * level).coerceAtLeast(280L)
    val padColors = remember { listOf(GameColors[0], GameColors[2], GameColors[3], GameColors[4]) }
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var lit by remember { mutableIntStateOf(-1) }
    var progress by remember { mutableIntStateOf(0) }
    var start by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(700)
        for (pad in seq) {
            lit = pad
            delay(onMs)
            lit = -1
            delay(220)
        }
        start = nowMs()
        phase = Phase.RECALL
    }

    fun finish(ok: Boolean) {
        val score = if (ok) 100 else progress * 100 / length
        result = RoundResult(ok, score, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    fun tap(pad: Int) {
        if (phase != Phase.RECALL) return
        fx.tap()
        scope.launch {
            lit = pad
            delay(140)
            if (lit == pad) lit = -1
        }
        if (pad == seq[progress]) {
            progress += 1
            if (progress == length) finish(true)
        } else {
            finish(false)
        }
    }

    GameBody {
        GameTitle(
            when (phase) {
                Phase.SHOW -> "Observa la secuencia"
                Phase.RECALL -> "Repítela ($progress/$length)"
                else -> "Secuencia de $length pasos"
            }
        )
        SquareGrid(listOf(0, 1, 2, 3), columns = 2, spacing = 12.dp) { i, _ ->
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (lit == i) padColors[i] else padColors[i].copy(alpha = 0.25f))
                    .clickable(enabled = phase == Phase.RECALL) { tap(i) }
            )
        }
        val r = result
        if (r != null) {
            FeedbackBar(
                correct = r.correct,
                title = if (r.correct) "¡Secuencia completa!" else "Fallaste en el paso ${progress + 1} de $length",
                detail = "",
                onContinue = { onFinished(r) }
            )
        }
    }
}

@Composable
fun PatternMemoryGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val n = when {
        level <= 3 -> 3
        level <= 7 -> 4
        else -> 5
    }
    val cells = n * n
    val filledCount = max(3, cells * 2 / 5)
    val setup = remember {
        val base = (0 until cells).shuffled().take(filledCount).toSet()
        val moves = if (level <= 3) 3 else if (level <= 7) 2 else 1
        val distractors = mutableListOf<Set<Int>>()
        var tries = 0
        while (distractors.size < 3 && tries < 200) {
            tries++
            val removed = base.shuffled().take(moves).toSet()
            val added = (0 until cells).filter { it !in base }.shuffled().take(moves)
            val candidate = (base - removed) + added
            if (candidate != base && candidate !in distractors) distractors.add(candidate)
        }
        val options = (listOf(base) + distractors).shuffled()
        Pair(base, options)
    }
    val base = setup.first
    val options = setup.second
    val showMs = 1800L + 250L * filledCount
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var chosen by remember { mutableIntStateOf(-1) }
    var start by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(Unit) {
        delay(showMs)
        start = nowMs()
        phase = Phase.RECALL
    }

    fun choose(i: Int) {
        if (phase != Phase.RECALL) return
        chosen = i
        val ok = options[i] == base
        result = RoundResult(ok, if (ok) 100 else 0, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    GameBody {
        if (phase == Phase.SHOW) {
            GameTitle("Memoriza el patrón")
            CountdownBar(showMs)
            PatternGrid(n, base, Modifier.fillMaxWidth(0.85f).aspectRatio(1f))
        } else {
            GameTitle("¿Cuál era el patrón?")
            SquareGrid(options, columns = 2, spacing = 12.dp) { i, pattern ->
                val border = if (phase == Phase.FEEDBACK) {
                    when {
                        pattern == base -> MlSuccess
                        i == chosen -> MlError
                        else -> MlBorder
                    }
                } else MlBorder
                val click: (() -> Unit)? = if (phase == Phase.RECALL) ({ choose(i) }) else null
                Tile(Modifier.fillMaxSize(), borderColor = border, onClick = click) {
                    PatternGrid(n, pattern, Modifier.fillMaxSize().padding(12.dp))
                }
            }
            val r = result
            if (r != null) {
                FeedbackBar(
                    correct = r.correct,
                    title = if (r.correct) "¡Ese era!" else "No era ese",
                    detail = "El patrón correcto está marcado en verde.",
                    onContinue = { onFinished(r) }
                )
            }
        }
    }
}
