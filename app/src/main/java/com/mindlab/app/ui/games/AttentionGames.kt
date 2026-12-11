package com.mindlab.app.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.random.Random

// ---------------------------------------------------------------- Concentración (tabla de Schulte)

@Composable
fun SchulteGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val n = when {
        level <= 2 -> 3
        level <= 5 -> 4
        level <= 8 -> 5
        else -> 6
    }
    val total = n * n
    val numbers = remember { (1..total).shuffled() }
    var phase by remember { mutableStateOf(Phase.READY) }
    var next by remember { mutableIntStateOf(1) }
    var errors by remember { mutableIntStateOf(0) }
    var startTime by remember { mutableLongStateOf(0L) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(phase) {
        if (phase == Phase.RECALL) {
            while (true) {
                elapsed = nowMs() - startTime
                delay(100)
            }
        }
    }

    fun press(num: Int) {
        if (phase != Phase.RECALL) return
        if (num == next) {
            fx.tap()
            next += 1
            if (next > total) {
                val time = nowMs() - startTime
                val par = total * 1100L
                val timeScore = if (time <= par) 100 else max(0, 100 - ((time - par) * 100 / par).toInt())
                val score = max(0, timeScore - 8 * errors)
                val ok = score >= 60
                result = RoundResult(ok, score, time)
                elapsed = time
                if (ok) fx.success() else fx.failure()
                phase = Phase.FEEDBACK
            }
        } else {
            errors += 1
            fx.failure()
        }
    }

    GameBody {
        when (phase) {
            Phase.READY -> {
                GameTitle("Toca los números del 1 al $total en orden")
                GameHint("El cronómetro empieza al pulsar Empezar. Cada error resta puntos.")
                Button(
                    onClick = {
                        startTime = nowMs()
                        phase = Phase.RECALL
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Empezar") }
            }
            Phase.RECALL -> {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GameTitle("Busca el $next")
                    Text(formatSeconds(elapsed), style = MaterialTheme.typography.titleMedium)
                }
                SquareGrid(numbers, columns = n, spacing = 6.dp) { _, num ->
                    val done = num < next
                    val click: (() -> Unit)? = if (done) null else ({ press(num) })
                    Tile(
                        modifier = Modifier.fillMaxSize(),
                        fill = if (done) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                        onClick = click
                    ) {
                        Text(
                            num.toString(),
                            fontSize = if (n >= 5) 16.sp else 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            else -> {
                val r = result
                if (r != null) {
                    FeedbackBar(
                        correct = r.correct,
                        title = if (r.correct) "¡Bien concentrado!" else "Puedes hacerlo más rápido",
                        detail = "Tiempo: ${formatSeconds(r.durationMs)}. Errores: $errors. Puntuación: ${r.score}.",
                        onContinue = { onFinished(r) }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Identificación (contar objetivos)

private class CountSetup(
    val target: GamePair,
    val items: List<GamePair>,
    val count: Int,
    val options: List<Int>,
    val showMs: Long
)

@Composable
fun CountGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember {
        val total = (10 + 3 * level).coerceAtMost(40)
        val count = (2 + level).coerceAtMost(total / 2)
        val target = AllPairs.random()
        val pool = if (level >= 4) {
            AllPairs.filter { it != target && (it.kind == target.kind || it.colorIndex == target.colorIndex) }
        } else {
            AllPairs.filter { it != target }
        }
        val items = (List(count) { target } + List(total - count) { pool.random() }).shuffled()
        val wrong = ((count - 3)..(count + 3)).filter { it != count && it >= 1 }.shuffled().take(3)
        CountSetup(target, items, count, (wrong + count).shuffled(), 2500L + 120L * total)
    }
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var chosen by remember { mutableIntStateOf(-1) }
    var start by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(Unit) {
        delay(setup.showMs)
        start = nowMs()
        phase = Phase.RECALL
    }

    fun answer(value: Int) {
        if (phase != Phase.RECALL) return
        chosen = value
        val ok = value == setup.count
        result = RoundResult(ok, if (ok) 100 else 0, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    GameBody {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GameTitle(if (phase == Phase.SHOW) "Cuenta cuántos hay de" else "¿Cuántos había de")
            ShapeIcon(setup.target, Modifier.size(34.dp))
            if (phase != Phase.SHOW) GameTitle("?")
        }
        if (phase == Phase.SHOW) {
            CountdownBar(setup.showMs)
            SquareGrid(setup.items, columns = 6, spacing = 4.dp) { _, pair ->
                ShapeIcon(pair, Modifier.fillMaxSize().padding(2.dp))
            }
        } else {
            setup.options.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { value ->
                        OutlinedButton(
                            onClick = { answer(value) },
                            enabled = phase == Phase.RECALL,
                            modifier = Modifier.weight(1f).height(64.dp)
                        ) { Text(value.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            val r = result
            if (r != null) {
                FeedbackBar(
                    correct = r.correct,
                    title = if (r.correct) "¡Exacto!" else "Había ${setup.count}",
                    detail = if (r.correct) "" else "Tu respuesta fue $chosen.",
                    onContinue = { onFinished(r) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Reconocimiento de cambios

@Composable
private fun DotGrid(colors: List<Int>, columns: Int, highlight: Int, onTap: ((Int) -> Unit)?) {
    SquareGrid(colors, columns = columns, spacing = 6.dp) { i, colorIndex ->
        var m = Modifier.fillMaxSize().padding(4.dp).clip(CircleShape).background(GameColors[colorIndex])
        if (i == highlight) m = m.border(3.dp, Color.White, CircleShape)
        if (onTap != null) m = m.clickable { onTap(i) }
        Box(m)
    }
}

@Composable
fun ChangeDetectionGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val c = when {
        level <= 2 -> 3
        level <= 5 -> 4
        level <= 8 -> 5
        else -> 6
    }
    val colorsCount = (3 + level / 3).coerceAtMost(GameColors.size)
    val setup = remember {
        val cells = c * c
        val a = List(cells) { Random.nextInt(colorsCount) }
        val idx = Random.nextInt(cells)
        val b = a.toMutableList()
        b[idx] = (0 until colorsCount).filter { it != a[idx] }.random()
        Triple(a, b.toList(), idx)
    }
    val sceneA = setup.first
    val sceneB = setup.second
    val changed = setup.third
    val showMs = (2200L - 120L * level).coerceAtLeast(900L)
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var start by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(Unit) {
        delay(showMs)
        phase = Phase.BLANK
        delay(700)
        start = nowMs()
        phase = Phase.RECALL
    }

    fun tap(i: Int) {
        if (phase != Phase.RECALL) return
        val ok = i == changed
        result = RoundResult(ok, if (ok) 100 else 0, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    GameBody {
        when (phase) {
            Phase.SHOW -> {
                GameTitle("Memoriza la escena")
                CountdownBar(showMs)
                DotGrid(sceneA, c, -1, null)
            }
            Phase.BLANK -> {
                GameTitle("Prepárate…")
                Spacer(Modifier.height(280.dp))
            }
            Phase.RECALL -> {
                GameTitle("Toca el punto que ha cambiado de color")
                DotGrid(sceneB, c, -1) { i -> tap(i) }
            }
            else -> {
                GameTitle("Resultado")
                DotGrid(sceneB, c, changed, null)
                val r = result
                if (r != null) {
                    FeedbackBar(
                        correct = r.correct,
                        title = if (r.correct) "¡Lo viste!" else "No era ese",
                        detail = "El punto que cambió está marcado con un borde blanco.",
                        onContinue = { onFinished(r) }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Atención selectiva (Stroop)

private val StroopNames = listOf("AZUL", "VERDE", "ROJO", "AMARILLO")

@Composable
fun StroopGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val total = (8 + level).coerceAtMost(16)
    val limit = (3200L - 150L * level).coerceAtLeast(1500L)
    val inks = remember { listOf(GameColors[0], GameColors[2], GameColors[3], GameColors[4]) }
    val trials = remember {
        val congruent = (0.4f - 0.03f * level).coerceAtLeast(0.1f)
        List(total) {
            val word = Random.nextInt(4)
            val ink = if (Random.nextFloat() < congruent) word else (0 until 4).filter { it != word }.random()
            Pair(word, ink)
        }
    }
    var phase by remember { mutableStateOf(Phase.READY) }
    var index by remember { mutableIntStateOf(0) }
    var hits by remember { mutableIntStateOf(0) }
    var start by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    fun finishAll() {
        val score = hits * 100 / total
        val ok = score >= 80
        result = RoundResult(ok, score, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    fun advance() {
        if (index + 1 >= total) finishAll() else index += 1
    }

    fun answer(choice: Int) {
        if (phase != Phase.RECALL) return
        if (choice == trials[index].second) {
            hits += 1
            fx.tap()
        } else {
            fx.failure()
        }
        advance()
    }

    LaunchedEffect(index, phase) {
        if (phase == Phase.RECALL) {
            delay(limit)
            fx.failure()
            advance()
        }
    }

    GameBody {
        when (phase) {
            Phase.READY -> {
                GameTitle("Toca el color de la tinta")
                GameHint("No leas la palabra: elige el color con el que está escrita. Cada palabra tiene poco tiempo.")
                Button(
                    onClick = {
                        start = nowMs()
                        phase = Phase.RECALL
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Empezar") }
            }
            Phase.RECALL -> {
                GameHint("Palabra ${index + 1} de $total")
                key(index) { CountdownBar(limit) }
                Text(
                    StroopNames[trials[index].first],
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = inks[trials[index].second]
                )
                listOf(listOf(0, 1), listOf(2, 3)).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { i ->
                            OutlinedButton(
                                onClick = { answer(i) },
                                modifier = Modifier.weight(1f).height(64.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) { Text(StroopNames[i], fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            else -> {
                val r = result
                if (r != null) {
                    FeedbackBar(
                        correct = r.correct,
                        title = "$hits de $total correctas",
                        detail = "Tiempo total: ${formatSeconds(r.durationMs)}. Para superar la ronda necesitas un 80 %.",
                        onContinue = { onFinished(r) }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Tiempo de reacción

private enum class RState { READY, WAIT, GO, EARLY, DONE }

@Composable
fun ReactionGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val threshold = 700L - 50L * level
    var state by remember { mutableStateOf(RState.READY) }
    var goTime by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(state) {
        if (state == RState.WAIT) {
            delay(Random.nextLong(1200L, 3800L))
            goTime = nowMs()
            state = RState.GO
        }
    }

    fun press() {
        when (state) {
            RState.WAIT -> {
                result = RoundResult(false, 0, 0L)
                fx.failure()
                state = RState.EARLY
            }
            RState.GO -> {
                val rt = nowMs() - goTime
                val score = (150L - rt * 100L / threshold).coerceIn(0L, 100L).toInt()
                val ok = rt <= threshold
                result = RoundResult(ok, score, rt)
                if (ok) fx.success() else fx.failure()
                state = RState.DONE
            }
            else -> {}
        }
    }

    GameBody {
        if (state == RState.READY) {
            GameTitle("Toca en cuanto la pantalla se ponga verde")
            GameHint("Si tocas antes de tiempo, la ronda cuenta como fallo. Objetivo de este nivel: menos de $threshold ms.")
            Button(onClick = { state = RState.WAIT }, modifier = Modifier.fillMaxWidth()) { Text("Empezar") }
        } else {
            val boxColor = when (state) {
                RState.WAIT -> MlError
                RState.GO -> MlSuccess
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val label = when (state) {
                RState.WAIT -> "Espera…"
                RState.GO -> "¡Ahora!"
                RState.EARLY -> "Demasiado pronto"
                else -> "${result?.durationMs ?: 0} ms"
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(boxColor)
                    .clickable(enabled = state == RState.WAIT || state == RState.GO) { press() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state == RState.WAIT || state == RState.GO) Color.Black else MaterialTheme.colorScheme.onSurface
                )
            }
            val r = result
            if (r != null) {
                FeedbackBar(
                    correct = r.correct,
                    title = if (state == RState.EARLY) "Te has anticipado" else if (r.correct) "¡Rápido!" else "Un poco lento",
                    detail = if (state == RState.EARLY) "Espera a que la pantalla se ponga verde."
                    else "Tu tiempo: ${r.durationMs} ms. Objetivo: menos de $threshold ms.",
                    onContinue = { onFinished(r) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Búsqueda visual

private class SearchSetup(val target: GamePair, val items: List<GamePair>, val targetIndex: Int)

@Composable
fun VisualSearchGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val total = (12 + 4 * level).coerceAtMost(48)
    val setup = remember {
        val target = AllPairs.random()
        val similar = AllPairs.filter { it != target && (it.kind == target.kind || it.colorIndex == target.colorIndex) }
        val different = AllPairs.filter { it.kind != target.kind && it.colorIndex != target.colorIndex }
        val types = if (level <= 2) {
            different.shuffled().take(1)
        } else {
            similar.shuffled().take(if (level <= 5) 2 else 3)
        }
        val items = (List(total - 1) { types.random() } + target).shuffled()
        SearchSetup(target, items, items.indexOf(target))
    }
    val start = remember { nowMs() }
    var phase by remember { mutableStateOf(Phase.RECALL) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var tapped by remember { mutableIntStateOf(-1) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(phase) {
        if (phase == Phase.RECALL) {
            while (true) {
                elapsed = nowMs() - start
                delay(100)
            }
        }
    }

    fun tap(i: Int) {
        if (phase != Phase.RECALL) return
        tapped = i
        val time = nowMs() - start
        elapsed = time
        val ok = i == setup.targetIndex
        val par = 2000L + 150L * total
        result = RoundResult(ok, if (ok) max(10, speedScore(time, par)) else 0, time)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    GameBody {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GameTitle("Encuentra")
                ShapeIcon(setup.target, Modifier.size(36.dp))
            }
            Text(formatSeconds(elapsed), style = MaterialTheme.typography.titleMedium)
        }
        SquareGrid(setup.items, columns = 6, spacing = 4.dp) { i, pair ->
            var m = Modifier.fillMaxSize()
            if (phase == Phase.FEEDBACK && i == setup.targetIndex) {
                m = m.border(3.dp, MlSuccess, RoundedCornerShape(8.dp))
            } else if (phase == Phase.FEEDBACK && i == tapped) {
                m = m.border(3.dp, MlError, RoundedCornerShape(8.dp))
            }
            Box(m.clickable(enabled = phase == Phase.RECALL) { tap(i) }) {
                ShapeIcon(pair, Modifier.fillMaxSize().padding(3.dp))
            }
        }
        val r = result
        if (r != null) {
            FeedbackBar(
                correct = r.correct,
                title = if (r.correct) "¡Encontrado!" else "Ese no era",
                detail = "Tiempo: ${formatSeconds(r.durationMs)}.",
                onContinue = { onFinished(r) }
            )
        }
    }
}
