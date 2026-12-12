package com.mindlab.app.ui.games

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// ---------------------------------------------------------------- Utilidades

/** Opciones numéricas: la correcta más tres distractores cercanos, barajadas. */
private fun numericOptions(answer: Int, extraCandidates: List<Int> = emptyList()): List<String> {
    val candidates = (extraCandidates + listOf(
        answer + 1, answer - 1, answer + 2, answer - 2, answer + 10, answer - 10, answer + 5, answer - 5, answer * 2
    )).filter { it != answer && (answer < 0 || it >= 0) }.distinct().shuffled()
    return (candidates.take(3) + answer).shuffled().map { it.toString() }
}

// ---------------------------------------------------------------- Series numéricas

private class SeqPuzzle(val shown: List<Int>, val answer: Int, val explanation: String)

private fun makeSeries(level: Int): SeqPuzzle {
    val kinds = when {
        level <= 2 -> listOf(0)
        level <= 4 -> listOf(0, 1, 2)
        level <= 6 -> listOf(1, 2, 3, 4)
        level <= 8 -> listOf(3, 4, 5, 6)
        else -> listOf(5, 6, 7, 2)
    }
    return when (kinds.random()) {
        0 -> {
            val negative = level >= 3 && Random.nextBoolean()
            val d = Random.nextInt(2, 10) * (if (negative) -1 else 1)
            val s = if (negative) Random.nextInt(40, 80) else Random.nextInt(1, 20)
            val seq = List(6) { s + d * it }
            SeqPuzzle(
                seq.take(5), seq[5],
                if (d > 0) "Cada número es el anterior más $d." else "Cada número es el anterior menos ${-d}."
            )
        }
        1 -> {
            val s = Random.nextInt(1, 6)
            val r = Random.nextInt(2, 4)
            val seq = generateSequence(s) { it * r }.take(6).toList()
            SeqPuzzle(seq.take(5), seq[5], "Cada número es el anterior multiplicado por $r.")
        }
        2 -> {
            val k = Random.nextInt(1, 6)
            val seq = List(6) { (k + it) * (k + it) }
            SeqPuzzle(seq.take(5), seq[5], "Son los cuadrados de ${k}, ${k + 1}, ${k + 2}…")
        }
        3 -> {
            val s = Random.nextInt(1, 10)
            val a = Random.nextInt(2, 6)
            val b = a + Random.nextInt(1, 4)
            val seq = mutableListOf(s)
            for (i in 1 until 6) seq.add(seq[i - 1] + if (i % 2 == 1) a else b)
            SeqPuzzle(seq.take(5), seq[5], "Se suma alternativamente $a y $b.")
        }
        4 -> {
            val s = Random.nextInt(1, 10)
            val c = Random.nextInt(1, 4)
            val seq = mutableListOf(s)
            for (i in 1 until 6) seq.add(seq[i - 1] + c + i - 1)
            SeqPuzzle(seq.take(5), seq[5], "Las diferencias aumentan de uno en uno: +$c, +${c + 1}, +${c + 2}…")
        }
        5 -> {
            val a = Random.nextInt(1, 5)
            val b = Random.nextInt(1, 6)
            val seq = mutableListOf(a, b)
            for (i in 2 until 6) seq.add(seq[i - 1] + seq[i - 2])
            SeqPuzzle(seq.take(5), seq[5], "Cada número es la suma de los dos anteriores.")
        }
        6 -> {
            val s = Random.nextInt(1, 4)
            val k = Random.nextInt(-1, 4)
            val seq = mutableListOf(s)
            for (i in 1 until 6) seq.add(seq[i - 1] * 2 + k)
            val rule = when {
                k > 0 -> "Se multiplica por 2 y se suma $k."
                k < 0 -> "Se multiplica por 2 y se resta ${-k}."
                else -> "Se multiplica por 2."
            }
            SeqPuzzle(seq.take(5), seq[5], rule)
        }
        else -> {
            val s1 = Random.nextInt(1, 10)
            val d1 = Random.nextInt(2, 6)
            val s2 = Random.nextInt(30, 50)
            val d2 = -Random.nextInt(2, 6)
            val seq = List(8) { i -> if (i % 2 == 0) s1 + d1 * (i / 2) else s2 + d2 * (i / 2) }
            SeqPuzzle(
                seq.take(7), seq[7],
                "Hay dos series entrelazadas: las posiciones impares suben de $d1 en $d1 y las pares bajan de ${-d2} en ${-d2}."
            )
        }
    }
}

@Composable
fun SeriesGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember {
        val p = makeSeries(level)
        val options = numericOptions(p.answer)
        Triple(p, options, options.indexOf(p.answer.toString()))
    }
    val p = setup.first
    ChoiceGame(
        prompt = "¿Qué número continúa la serie?",
        options = setup.second,
        correctIndex = setup.third,
        explanation = p.explanation + " La respuesta es ${p.answer}.",
        contentId = "",
        fx = fx,
        onFinished = onFinished,
        extra = {
            MlCard(Modifier.fillMaxWidth()) {
                Text(
                    p.shown.joinToString(",  ") + ",  ?",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    )
}

// ---------------------------------------------------------------- Problemas matemáticos

private class MathPuzzle(val prompt: String, val answer: Int, val explanation: String)

private fun makeMath(level: Int): MathPuzzle {
    val kind = when {
        level <= 2 -> Random.nextInt(0, 3)
        level <= 4 -> Random.nextInt(3, 6)
        level <= 6 -> Random.nextInt(6, 9)
        level <= 8 -> Random.nextInt(9, 11)
        else -> Random.nextInt(11, 15)
    }
    return when (kind) {
        0 -> {
            val a = Random.nextInt(10, 100)
            val b = Random.nextInt(10, 100)
            MathPuzzle("¿Cuánto es $a + $b?", a + b, "$a + $b = ${a + b}.")
        }
        1 -> {
            val a = Random.nextInt(30, 100)
            val b = Random.nextInt(10, a)
            MathPuzzle("¿Cuánto es $a − $b?", a - b, "$a − $b = ${a - b}.")
        }
        2 -> {
            val a = Random.nextInt(2, 10)
            val b = Random.nextInt(2, 10)
            MathPuzzle("¿Cuánto es $a × $b?", a * b, "$a × $b = ${a * b}.")
        }
        3 -> {
            val a = Random.nextInt(11, 31)
            val b = Random.nextInt(3, 10)
            MathPuzzle("¿Cuánto es $a × $b?", a * b, "$a × $b = ${a * b}.")
        }
        4 -> {
            val b = Random.nextInt(2, 10)
            val q = Random.nextInt(3, 16)
            MathPuzzle("¿Cuánto es ${b * q} ÷ $b?", q, "${b * q} ÷ $b = $q porque $q × $b = ${b * q}.")
        }
        5 -> {
            val a = Random.nextInt(2, 10)
            val b = Random.nextInt(2, 10)
            val c = Random.nextInt(2, 6)
            MathPuzzle(
                "¿Cuánto es ($a + $b) × $c?", (a + b) * c,
                "Primero el paréntesis: $a + $b = ${a + b}. Después ${a + b} × $c = ${(a + b) * c}."
            )
        }
        6 -> {
            val r = Random.nextInt(2, 13)
            val k = Random.nextInt(3, 13)
            MathPuzzle("¿Qué número falta? ? × $k = ${r * k}", r, "${r * k} ÷ $k = $r.")
        }
        7 -> {
            val pct = listOf(10, 20, 25, 50, 75).random()
            val base = listOf(40, 60, 80, 120, 160, 200, 240).random()
            MathPuzzle(
                "¿Cuánto es el $pct % de $base?", base * pct / 100,
                "$pct % de $base = $base × $pct ÷ 100 = ${base * pct / 100}."
            )
        }
        8 -> {
            val a = Random.nextInt(10, 61)
            val add = Random.nextInt(5, 41)
            MathPuzzle("¿Qué número falta? $a + ? = ${a + add}", add, "${a + add} − $a = $add.")
        }
        9 -> {
            val a = Random.nextInt(2, 13)
            val b = Random.nextInt(2, 10)
            val c = Random.nextInt(2, 10)
            val d = Random.nextInt(1, 10)
            val ans = a + b * c - d
            MathPuzzle(
                "¿Cuánto es $a + $b × $c − $d?", ans,
                "Primero la multiplicación: $b × $c = ${b * c}. Luego $a + ${b * c} − $d = $ans."
            )
        }
        10 -> {
            if (Random.nextBoolean()) {
                val n = Random.nextInt(6, 16)
                MathPuzzle("¿Cuánto es $n²?", n * n, "$n × $n = ${n * n}.")
            } else {
                val n = Random.nextInt(4, 16)
                MathPuzzle("¿Cuál es la raíz cuadrada de ${n * n}?", n, "$n × $n = ${n * n}, así que la raíz es $n.")
            }
        }
        11 -> {
            val p = listOf(40, 60, 80, 120, 200).random()
            val pct = listOf(10, 20, 25, 50).random()
            val price = p * (100 - pct) / 100
            MathPuzzle(
                "Una chaqueta cuesta $p € y tiene un $pct % de descuento. ¿Cuántos euros cuesta ahora?", price,
                "Se paga el ${100 - pct} %: $p × ${100 - pct} ÷ 100 = $price €."
            )
        }
        12 -> {
            val v = listOf(60, 80, 90, 120).random()
            val t = Random.nextInt(2, 6)
            MathPuzzle(
                "Un coche viaja a $v km/h durante $t horas. ¿Cuántos kilómetros recorre?", v * t,
                "Distancia = velocidad × tiempo = $v × $t = ${v * t} km."
            )
        }
        13 -> {
            val x = Random.nextInt(5, 16)
            MathPuzzle(
                "Marta tiene $x años y su madre tiene el triple. ¿Cuántos años suman entre las dos?", 4 * x,
                "La madre tiene ${3 * x}. Suman $x + ${3 * x} = ${4 * x}."
            )
        }
        else -> {
            val t = listOf(
                intArrayOf(4, 18, 6, 12), intArrayOf(3, 10, 6, 5), intArrayOf(2, 18, 4, 9),
                intArrayOf(6, 12, 9, 8), intArrayOf(3, 12, 9, 4), intArrayOf(4, 9, 6, 6)
            ).random()
            MathPuzzle(
                "${t[0]} obreros terminan una obra en ${t[1]} días. ¿Cuántos días tardarán ${t[2]} obreros al mismo ritmo?", t[3],
                "El trabajo total es ${t[0]} × ${t[1]} = ${t[0] * t[1]} jornadas. Con ${t[2]} obreros: ${t[0] * t[1]} ÷ ${t[2]} = ${t[3]} días."
            )
        }
    }
}

@Composable
fun MathGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember {
        val p = makeMath(level)
        val options = numericOptions(p.answer)
        Triple(p, options, options.indexOf(p.answer.toString()))
    }
    val p = setup.first
    ChoiceGame(
        prompt = p.prompt,
        options = setup.second,
        correctIndex = setup.third,
        explanation = p.explanation,
        contentId = "",
        fx = fx,
        onFinished = onFinished
    )
}

// ---------------------------------------------------------------- Deducciones lógicas

private val PeopleNames = listOf(
    "Ana", "Bruno", "Carla", "Diego", "Elena", "Fabián", "Gloria", "Hugo",
    "Irene", "Javier", "Lucía", "Mateo", "Nora", "Óscar"
)

private class Comparison(val comparative: String, val most: String, val least: String)

private val Comparisons = listOf(
    Comparison("mayor que", "de más edad", "de menos edad"),
    Comparison("más fuerte que", "más fuerte", "menos fuerte"),
    Comparison("más veloz que", "más veloz", "menos veloz"),
    Comparison("más ágil que", "más ágil", "menos ágil")
)

@Composable
fun DeductionGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val setup = remember {
        val n = when {
            level <= 3 -> 3
            level <= 6 -> 4
            level <= 8 -> 5
            else -> 6
        }
        val people = PeopleNames.shuffled().take(n)       // people[0] es el primero del orden
        val cmp = Comparisons.random()
        val clues = (0 until n - 1).map { "${people[it]} es ${cmp.comparative} ${people[it + 1]}." }.shuffled()

        val kind = if (n == 3) Random.nextInt(2) else Random.nextInt(3)
        val position = if (kind == 2) Random.nextInt(2, n) else 0
        val question: String
        val answer: String
        when (kind) {
            0 -> {
                question = "¿Quién es la persona ${cmp.most}?"
                answer = people[0]
            }
            1 -> {
                question = "¿Quién es la persona ${cmp.least}?"
                answer = people[n - 1]
            }
            else -> {
                question = "Ordenadas desde la persona ${cmp.most} hasta la persona ${cmp.least}, ¿quién queda en el puesto $position?"
                answer = people[position - 1]
            }
        }
        val options = if (n == 3) {
            (people + "No se puede saber").shuffled()
        } else {
            (people.filter { it != answer }.shuffled().take(3) + answer).shuffled()
        }
        val explanation = "Las pistas forman esta cadena: ${people.joinToString(" → ")} " +
            "(de la persona ${cmp.most} a la persona ${cmp.least}). Por tanto, la respuesta es $answer."
        val prompt = clues.joinToString("\n") + "\n\n" + question
        Triple(prompt, options, Pair(options.indexOf(answer), explanation))
    }
    ChoiceGame(
        prompt = setup.first,
        options = setup.second,
        correctIndex = setup.third.first,
        explanation = setup.third.second,
        contentId = "",
        fx = fx,
        onFinished = onFinished
    )
}

// ---------------------------------------------------------------- Patrones lógicos (visuales)

private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
private fun lcm(a: Int, b: Int): Int = a / gcd(a, b) * b

private class PatternPuzzle(
    val shown: List<GamePair>,
    val options: List<GamePair>,
    val answer: GamePair,
    val explanation: String
)

private fun makePattern(level: Int): PatternPuzzle {
    val combos = when {
        level <= 2 -> listOf(2 to 1, 1 to 2)
        level <= 4 -> listOf(3 to 1, 1 to 3, 2 to 2)
        level <= 6 -> listOf(2 to 3, 3 to 2)
        level <= 8 -> listOf(2 to 4, 4 to 2, 3 to 3)
        else -> listOf(4 to 3, 3 to 4, 4 to 2)
    }
    val (p1, p2) = combos.random()
    val shapes = ShapeKind.values().toList().shuffled().take(p1)
    val colors = GameColors.indices.toList().shuffled().take(p2)
    fun item(i: Int) = GamePair(shapes[i % p1], colors[i % p2])

    val shownCount = max(5, min(10, lcm(p1, p2) + 1))
    val shown = List(shownCount) { item(it) }
    val answer = item(shownCount)

    val otherKind = ShapeKind.values().filter { it != answer.kind }.random()
    val otherColor = GameColors.indices.filter { it != answer.colorIndex }.random()
    val candidates = listOf(
        GamePair(otherKind, answer.colorIndex),
        GamePair(answer.kind, otherColor),
        item(shownCount - 1),
        item(shownCount + 1),
        GamePair(otherKind, otherColor)
    ).filter { it != answer }.distinct()
    val options = (candidates.shuffled().take(3) + answer).shuffled()

    val shapeRule = if (p1 == 1) "la forma no cambia" else "la forma sigue un ciclo de $p1 figuras"
    val colorRule = if (p2 == 1) "el color no cambia" else "el color sigue un ciclo de $p2 colores"
    return PatternPuzzle(shown, options, answer, "En este patrón $shapeRule y $colorRule.")
}

@Composable
fun PatternSequenceGame(level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    val puzzle = remember { makePattern(level) }
    val start = remember { nowMs() }
    var chosen by remember { mutableIntStateOf(-1) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    fun choose(i: Int) {
        if (result != null) return
        chosen = i
        val ok = puzzle.options[i] == puzzle.answer
        result = RoundResult(ok, if (ok) 100 else 0, nowMs() - start)
        if (ok) fx.success() else fx.failure()
    }

    GameBody {
        GameTitle("¿Qué figura continúa el patrón?")
        val cells: List<GamePair?> = puzzle.shown + listOf<GamePair?>(null)
        SquareGrid(cells, columns = min(6, cells.size), spacing = 6.dp) { _, pair ->
            Tile(Modifier.fillMaxSize()) {
                if (pair != null) {
                    ShapeIcon(pair, Modifier.fillMaxSize().padding(6.dp))
                } else {
                    Text("?", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        GameHint("Elige la opción correcta:")
        SquareGrid(puzzle.options, columns = 4, spacing = 10.dp) { i, pair ->
            val answered = result != null
            val border = when {
                !answered -> MlBorder
                pair == puzzle.answer -> MlSuccess
                i == chosen -> MlError
                else -> MlBorder
            }
            val click: (() -> Unit)? = if (answered) null else ({ choose(i) })
            Tile(Modifier.fillMaxSize(), borderColor = border, onClick = click) {
                ShapeIcon(pair, Modifier.fillMaxSize().padding(8.dp))
            }
        }
        val r = result
        if (r != null) {
            FeedbackBar(
                correct = r.correct,
                title = if (r.correct) "¡Correcto!" else "No es esa",
                detail = puzzle.explanation,
                onContinue = { onFinished(r) }
            )
        }
    }
}
