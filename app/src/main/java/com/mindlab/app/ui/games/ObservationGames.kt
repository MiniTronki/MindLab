package com.mindlab.app.ui.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.theme.MlBlue
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

// ---------------------------------------------------------------- Recuerda la escena

private class SceneQuestion(val text: String, val options: List<String>, val correct: Int, val detail: String)

private fun question(text: String, correct: String, wrong: List<String>, detail: String): SceneQuestion {
    val options = (listOf(correct) + wrong).shuffled()
    return SceneQuestion(text, options, options.indexOf(correct), detail)
}

private fun buildQuestions(scene: Scene): List<SceneQuestion> {
    val all = mutableListOf<SceneQuestion>()
    val focus = scene.focus

    // Cuántos
    val count = scene.objects.count { it.kind == focus }
    val countWrong = listOf(count - 2, count - 1, count + 1, count + 2).filter { it >= 1 }.shuffled().take(3)
    val howMany = if (focus.feminine) "Cuántas" else "Cuántos"
    all.add(
        question(
            "¿$howMany ${focus.plural} había?", count.toString(), countWrong.map { it.toString() },
            "Había $count ${focus.plural}."
        )
    )

    // Color de un objeto único
    val single = scene.objects.filter { it.kind != focus }.random()
    val fem = single.kind.feminine
    val colorWrong = GameColors.indices.filter { it != single.colorIndex }.shuffled().take(3).map { colorName(it, fem) }
    all.add(
        question(
            "¿De qué color era ${single.kind.article} ${single.kind.label}?",
            colorName(single.colorIndex, fem), colorWrong,
            "${single.kind.article.cap()} ${single.kind.label} era ${colorName(single.colorIndex, fem)}."
        )
    )

    // ¿Había…?
    val absent = ObjKind.values().filter { k -> scene.objects.none { it.kind == k } }
    val askPresent = Random.nextBoolean() || absent.isEmpty()
    val kind = if (askPresent) scene.objects.filter { it.kind != focus }.random().kind else absent.random()
    all.add(
        question(
            "¿Había ${kind.indefinite} ${kind.label} en la escena?",
            if (askPresent) "Sí" else "No",
            listOf(if (askPresent) "No" else "Sí"),
            if (askPresent) "Sí: había ${kind.indefinite} ${kind.label}." else "No: no había ${kind.indefinite} ${kind.label}."
        )
    )

    // Esquinas
    val corners = listOf(
        Triple(0, 0, "superior izquierda"),
        Triple(scene.cols - 1, 0, "superior derecha"),
        Triple(0, scene.rows - 1, "inferior izquierda"),
        Triple(scene.cols - 1, scene.rows - 1, "inferior derecha")
    )
    val corner = corners.random()
    val occupant = scene.objects.first { it.col == corner.first && it.row == corner.second }
    val wrongKinds = ObjKind.values().filter { it != occupant.kind }.shuffled().take(3).map { "${it.article} ${it.label}" }
    all.add(
        question(
            "¿Qué había en la esquina ${corner.third}?",
            "${occupant.kind.article} ${occupant.kind.label}", wrongKinds,
            "En esa esquina estaba ${occupant.kind.article} ${occupant.kind.label}."
        )
    )
    return all.shuffled().take(3)
}

@Composable
fun SceneRecallGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember {
        val layout = SceneFactory.layout(level)
        val n = (5 + level).coerceAtMost(12)
        val scene = SceneFactory.generate(n, layout.first, layout.second, Random.nextInt(2, 4))
        Pair(scene, buildQuestions(scene))
    }
    val scene = setup.first
    val questions = setup.second
    val showMs = 2500L + 300L * scene.objects.size
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var qi by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableIntStateOf(-1) }
    var hits by remember { mutableIntStateOf(0) }
    var start by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        delay(showMs)
        start = nowMs()
        phase = Phase.RECALL
    }

    fun choose(i: Int) {
        if (chosen >= 0) return
        chosen = i
        if (i == questions[qi].correct) {
            hits += 1
            fx.success()
        } else {
            fx.failure()
        }
    }

    fun next() {
        if (qi < questions.size - 1) {
            qi += 1
            chosen = -1
        } else {
            onFinished(RoundResult(hits >= 2, hits * 100 / questions.size, nowMs() - start))
        }
    }

    GameBody {
        if (phase == Phase.SHOW) {
            GameTitle("Memoriza la escena")
            CountdownBar(showMs)
            SceneView(scene)
        } else {
            val q = questions[qi]
            GameTitle("Pregunta ${qi + 1} de ${questions.size}")
            MlCard(Modifier.fillMaxWidth()) {
                Text(q.text, style = MaterialTheme.typography.bodyLarge)
            }
            q.options.forEachIndexed { i, text ->
                val answered = chosen >= 0
                val border = when {
                    !answered -> MlBorder
                    i == q.correct -> MlSuccess
                    i == chosen -> MlError
                    else -> MlBorder
                }
                val click: (() -> Unit)? = if (answered) null else ({ choose(i) })
                Tile(Modifier.fillMaxWidth(), borderColor = border, onClick = click) {
                    Text(
                        text,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            if (chosen >= 0) {
                FeedbackBar(
                    correct = chosen == q.correct,
                    title = if (chosen == q.correct) "¡Correcto!" else "No era esa",
                    detail = q.detail,
                    onContinue = { next() }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Encuentra las diferencias

@Composable
fun DifferencesGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val count = (2 + level / 2).coerceAtMost(7)
    val setup = remember { SceneFactory.makeDifferences(level, count) }
    val total = setup.diffs.size
    val limitMs = 25000L + 7000L * count
    val tolX = 0.55f / setup.a.cols
    val tolY = 0.55f / setup.a.rows
    val start = remember { nowMs() }
    var phase by remember { mutableStateOf(Phase.RECALL) }
    var found by remember { mutableStateOf(setOf<Int>()) }
    var errors by remember { mutableIntStateOf(0) }
    var remaining by remember { mutableLongStateOf(limitMs) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    fun finish() {
        if (phase != Phase.RECALL) return
        val ok = found.size == total
        val score = max(0, found.size * 100 / total - errors * 10)
        result = RoundResult(ok, score, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    fun matches(d: Int, x: Float, y: Float): Boolean =
        setup.diffs[d].points.any { abs(it.x - x) < tolX && abs(it.y - y) < tolY }

    fun tap(x: Float, y: Float) {
        if (phase != Phase.RECALL) return
        if (found.any { matches(it, x, y) }) return
        val hit = setup.diffs.indices.firstOrNull { it !in found && matches(it, x, y) }
        if (hit != null) {
            found = found + hit
            fx.tap()
            if (found.size == total) finish()
        } else {
            errors += 1
            fx.failure()
            if (errors >= 3) finish()
        }
    }

    LaunchedEffect(phase) {
        if (phase == Phase.RECALL) {
            while (true) {
                remaining = (limitMs - (nowMs() - start)).coerceAtLeast(0L)
                if (remaining <= 0L) {
                    finish()
                    return@LaunchedEffect
                }
                delay(100)
            }
        }
    }

    GameBody {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            GameTitle("Diferencias: ${found.size}/$total")
            Text("Fallos: $errors/3", style = MaterialTheme.typography.bodyMedium)
            Text(formatSeconds(remaining), style = MaterialTheme.typography.titleMedium)
        }
        GameHint("Toca en la imagen de abajo lo que sea distinto a la de arriba.")
        SceneView(setup.a)
        val markers = mutableListOf<Marker>()
        found.forEach { d -> setup.diffs[d].points.forEach { markers.add(Marker(it.x, it.y, MlSuccess)) } }
        if (phase == Phase.FEEDBACK) {
            setup.diffs.indices.filter { it !in found }.forEach { d ->
                setup.diffs[d].points.forEach { markers.add(Marker(it.x, it.y, MlViolet)) }
            }
        }
        val onTap: ((Float, Float) -> Unit)? = if (phase == Phase.RECALL) ({ x, y -> tap(x, y) }) else null
        SceneView(setup.b, markers = markers, onTap = onTap)
        if (phase == Phase.RECALL) {
            OutlinedButton(onClick = { finish() }, modifier = Modifier.fillMaxWidth()) { Text("Ya no veo más: terminar") }
        }
        val r = result
        if (r != null) {
            FeedbackBar(
                correct = r.correct,
                title = if (r.correct) "¡Las encontraste todas!" else "Encontraste ${found.size} de $total",
                detail = "Verde: encontradas. Violeta: las que se escaparon. Tiempo: ${formatSeconds(r.durationMs)}.",
                onContinue = { onFinished(r) }
            )
        }
    }
}

// ---------------------------------------------------------------- Objetos que se movieron

@Composable
fun MovedObjectsGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember { SceneFactory.makeMoved(level) }
    val k = setup.moved.size
    val showMs = 2500L + 350L * setup.a.objects.size
    val tolX = 0.55f / setup.b.cols
    val tolY = 0.55f / setup.b.rows
    var phase by remember { mutableStateOf(Phase.SHOW) }
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var start by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    LaunchedEffect(Unit) {
        delay(showMs)
        start = nowMs()
        phase = Phase.RECALL
    }

    fun tap(x: Float, y: Float) {
        if (phase != Phase.RECALL) return
        val objs = setup.b.objects
        val idx = objs.indices
            .filter { abs(objs[it].x - x) < tolX && abs(objs[it].y - y) < tolY }
            .minByOrNull { (objs[it].x - x) * (objs[it].x - x) + (objs[it].y - y) * (objs[it].y - y) }
            ?: return
        selected = if (idx in selected) selected - idx else if (selected.size < k) selected + idx else selected
        fx.tap()
    }

    fun evaluate() {
        val hits = selected.count { it in setup.moved }
        val ok = hits == k
        result = RoundResult(ok, hits * 100 / k, nowMs() - start)
        if (ok) fx.success() else fx.failure()
        phase = Phase.FEEDBACK
    }

    GameBody {
        if (phase == Phase.SHOW) {
            GameTitle("Memoriza dónde está cada objeto")
            CountdownBar(showMs)
            SceneView(setup.a)
        } else {
            GameTitle(
                if (phase == Phase.RECALL) "Toca los $k objeto(s) que han cambiado de sitio (${selected.size}/$k)"
                else "Resultado"
            )
            val objs = setup.b.objects
            val markers = mutableListOf<Marker>()
            if (phase == Phase.RECALL) {
                selected.forEach { markers.add(Marker(objs[it].x, objs[it].y, MlBlue)) }
            } else {
                objs.indices.forEach { i ->
                    val isMoved = i in setup.moved
                    val isSelected = i in selected
                    when {
                        isMoved && isSelected -> markers.add(Marker(objs[i].x, objs[i].y, MlSuccess))
                        isMoved -> markers.add(Marker(objs[i].x, objs[i].y, MlViolet))
                        isSelected -> markers.add(Marker(objs[i].x, objs[i].y, MlError))
                        else -> {}
                    }
                }
            }
            val onTap: ((Float, Float) -> Unit)? = if (phase == Phase.RECALL) ({ x, y -> tap(x, y) }) else null
            SceneView(setup.b, markers = markers, onTap = onTap)
            if (phase == Phase.RECALL) {
                Button(onClick = { evaluate() }, enabled = selected.size == k, modifier = Modifier.fillMaxWidth()) {
                    Text("Comprobar")
                }
            }
            val r = result
            if (r != null) {
                val hits = selected.count { it in setup.moved }
                FeedbackBar(
                    correct = r.correct,
                    title = if (r.correct) "¡Perfecto!" else "Acertaste $hits de $k",
                    detail = "Verde: bien. Violeta: se movieron y no los marcaste. Rojo: no se habían movido.",
                    onContinue = { onFinished(r) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- ¿Qué falta?

@Composable
fun MissingObjectGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember { SceneFactory.makeMissing(level) }
    val withColor = level >= 6
    val showMs = 2500L + 320L * setup.a.objects.size
    var phase by remember { mutableStateOf(Phase.SHOW) }

    LaunchedEffect(Unit) {
        delay(showMs)
        phase = Phase.RECALL
    }

    val quiz = remember {
        fun label(o: SceneObject): String =
            if (withColor) "${o.kind.article} ${o.kind.label} ${colorName(o.colorIndex, o.kind.feminine)}"
            else "${o.kind.article} ${o.kind.label}"

        val missing = setup.missing
        val wrong = setup.b.objects.filter { it.kind != setup.a.focus }.shuffled().take(3).map { label(it) }
        val options = (listOf(label(missing)) + wrong).shuffled()
        Triple(options, options.indexOf(label(missing)), "Faltaba ${label(missing)}.")
    }

    if (phase == Phase.SHOW) {
        GameBody {
            GameTitle("Memoriza la escena")
            CountdownBar(showMs)
            SceneView(setup.a)
        }
    } else {
        ChoiceGame(
            prompt = "Ha desaparecido un objeto de la escena. ¿Cuál era?",
            options = quiz.first,
            correctIndex = quiz.second,
            explanation = quiz.third,
            contentId = "",
            fx = fx,
            onFinished = onFinished,
            extra = { SceneView(setup.b) }
        )
    }
}
