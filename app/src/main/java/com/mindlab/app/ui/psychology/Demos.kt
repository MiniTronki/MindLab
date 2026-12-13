package com.mindlab.app.ui.psychology

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindlab.app.content.WordBank
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.games.Tile
import com.mindlab.app.ui.theme.MlBlue
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet
import kotlinx.coroutines.delay
import java.text.Normalizer
import kotlin.math.roundToInt
import kotlin.random.Random

/** Experimentos interactivos. Cada uno avisa con onComplete(puntuación 0-100) al terminar. */
@Composable
fun DemoHost(demoId: String, onComplete: (Int) -> Unit) {
    when (demoId) {
        "wason" -> WasonDemo(onComplete)
        "anchoring" -> AnchoringDemo(onComplete)
        "framing" -> FramingDemo(onComplete)
        "barnum" -> BarnumDemo(onComplete)
        "mullerlyer" -> MullerLyerDemo(onComplete)
        "contrast" -> ContrastDemo(onComplete)
        "inattention" -> InattentionDemo(onComplete)
        "drm" -> DrmDemo(onComplete)
        "serialpos" -> SerialPositionDemo(onComplete)
        "warmcold" -> WarmColdDemo(onComplete)
        else -> Text("Esta actividad no está disponible.")
    }
}

@Composable
private fun Body(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun Note(text: String) {
    MlCard(Modifier.fillMaxWidth()) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

// ---------------------------------------------------------------- Wason (confirmación)

@Composable
private fun WasonDemo(onComplete: (Int) -> Unit) {
    val cards = listOf("A", "K", "4", "7")
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var checked by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Body("Regla: «Si una carta tiene una vocal en una cara, entonces tiene un número par en la otra».")
        Body("Cada carta tiene una letra en una cara y un número en la otra. Solo ves una cara de cada una. ¿Qué cartas hay que girar, como mínimo, para comprobar si la regla se cumple?")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.forEachIndexed { i, label ->
                val border = when {
                    checked && (i == 0 || i == 3) -> MlSuccess
                    checked && i in selected -> MlError
                    i in selected -> MlBlue
                    else -> MlBorder
                }
                val click: (() -> Unit)? = if (checked) null else ({
                    selected = if (i in selected) selected - i else selected + i
                })
                Tile(Modifier.weight(1f).aspectRatio(0.8f), borderColor = border, onClick = click) {
                    Text(label, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (!checked) {
            Button(
                onClick = {
                    val exact = selected == setOf(0, 3)
                    score = when {
                        exact -> 100
                        0 in selected && 3 in selected -> 60
                        0 in selected || 3 in selected -> 30
                        else -> 0
                    }
                    checked = true
                    onComplete(score)
                },
                enabled = selected.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Comprobar") }
        } else {
            Note(
                (if (score == 100) "¡Exacto! " else "Casi nadie acierta a la primera. ") +
                    "Hay que girar la A (si detrás hubiera un número impar, rompería la regla) y el 7 (si detrás hubiera una vocal, también). " +
                    "La K no importa: la regla no dice nada de las consonantes. Y el 4 no puede romper la regla, tenga lo que tenga detrás. " +
                    "Mucha gente elige la A y el 4 porque busca confirmar la regla, en lugar de intentar refutarla."
            )
        }
    }
}

// ---------------------------------------------------------------- Anclaje

@Composable
private fun AnchoringDemo(onComplete: (Int) -> Unit) {
    val anchor = remember { listOf(9, 140).random() }
    var step by remember { mutableIntStateOf(0) }
    var guess by remember { mutableFloatStateOf(60f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (step) {
            0 -> {
                Body("Primera pregunta: ¿murió Mahatma Gandhi antes o después de los $anchor años?")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { step = 1 }, modifier = Modifier.weight(1f)) { Text("Antes") }
                    OutlinedButton(onClick = { step = 1 }, modifier = Modifier.weight(1f)) { Text("Después") }
                }
            }
            1 -> {
                Body("Ahora, ¿a qué edad crees que murió exactamente?")
                Text("${guess.roundToInt()} años", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Slider(value = guess, onValueChange = { guess = it }, valueRange = 1f..150f)
                Button(
                    onClick = {
                        step = 2
                        onComplete(100)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Responder") }
            }
            else -> {
                Note(
                    "Gandhi murió a los 78 años. Tu estimación fue de ${guess.roundToInt()}. " +
                        "La cifra de la primera pregunta ($anchor) se asigna al azar: otras personas ven 9 y otras 140. " +
                        "En el estudio original, quienes vieron el número alto dieron estimaciones sensiblemente mayores que quienes vieron el bajo, " +
                        "aunque el número no tenía relación con la respuesta. Con una sola respuesta no podemos saber si a ti te influyó, " +
                        "pero el efecto aparece de forma consistente al comparar grupos."
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Encuadre

@Composable
private fun FramingDemo(onComplete: (Int) -> Unit) {
    val gain = remember { Random.nextBoolean() }
    var choice by remember { mutableIntStateOf(-1) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Body("Imagina que una enfermedad amenaza a 600 personas. Hay dos programas posibles. ¿Cuál eliges?")
        val a = if (gain) "Programa A: se salvarán con seguridad 200 personas." else "Programa A: morirán con seguridad 400 personas."
        val b = if (gain) "Programa B: hay 1/3 de probabilidad de salvar a las 600 y 2/3 de que no se salve nadie."
        else "Programa B: hay 1/3 de probabilidad de que no muera nadie y 2/3 de que mueran las 600."
        val options = listOf(a, b)
        options.forEachIndexed { i, text ->
            val click: (() -> Unit)? = if (choice >= 0) null else ({
                choice = i
                onComplete(100)
            })
            Tile(
                Modifier.fillMaxWidth(),
                borderColor = if (choice == i) MlBlue else MlBorder,
                onClick = click
            ) { Text(text, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge) }
        }
        if (choice >= 0) {
            Note(
                "Los dos programas son matemáticamente idénticos: 200 salvadas equivalen a 400 muertes, y el programa B tiene el mismo resultado esperado. " +
                    "A ti se te presentó en términos de ${if (gain) "ganancias («se salvan»)" else "pérdidas («mueren»)"}; a otros se les muestra el otro encuadre. " +
                    "En el estudio original, con el encuadre de ganancias cerca de 7 de cada 10 personas eligieron la opción segura (A), y con el encuadre de pérdidas la mayoría eligió la arriesgada (B)."
            )
        }
    }
}

// ---------------------------------------------------------------- Barnum

@Composable
private fun BarnumDemo(onComplete: (Int) -> Unit) {
    var rating by remember { mutableFloatStateOf(5f) }
    var revealed by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Body("Lee esta descripción de personalidad y valora cuánto te describe, de 0 a 10.")
        MlCard(Modifier.fillMaxWidth()) {
            Text(
                "Tienes una gran necesidad de que otras personas te aprecien y te admiren, y sin embargo tiendes a ser crítico contigo mismo. " +
                    "Posees una importante capacidad que todavía no has aprovechado en tu favor. Aunque tienes algunas debilidades de personalidad, " +
                    "generalmente sabes compensarlas. A veces dudas seriamente si has tomado la decisión correcta. Prefieres cierta cantidad de cambio " +
                    "y variedad, y te sientes insatisfecho cuando te ves rodeado de restricciones. Te enorgulleces de pensar de forma independiente. " +
                    "Sin embargo, a veces eres extrovertido, afable y sociable, mientras que otras veces eres introvertido, cauteloso y reservado.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text("${rating.roundToInt()} / 10", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Slider(value = rating, onValueChange = { if (!revealed) rating = it }, valueRange = 0f..10f)
        if (!revealed) {
            Button(
                onClick = {
                    revealed = true
                    onComplete(100)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Ver la verdad") }
        } else {
            Note(
                "Este texto es exactamente el mismo para todo el mundo: no está hecho a tu medida. " +
                    "En el estudio original de Forer, los estudiantes valoraron una descripción así, que creían personal, con una media cercana a 4,3 sobre 5. " +
                    "Si a ti te pareció acertada, no eres especialmente ingenuo: es lo normal con frases vagas que valen para casi todos."
            )
        }
    }
}

// ---------------------------------------------------------------- Müller-Lyer

@Composable
private fun MullerLyerDemo(onComplete: (Int) -> Unit) {
    var answer by remember { mutableIntStateOf(-1) }
    val reveal = answer >= 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Body("Observa las dos líneas horizontales. ¿Cuál es más larga?")
        Canvas(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF141A26))) {
            val w = size.width
            val h = size.height
            val x1 = w * 0.2f
            val x2 = w * 0.8f
            val yTop = h * 0.3f
            val yBottom = h * 0.7f
            val fin = w * 0.07f
            val dx = fin * 0.87f
            val dy = fin * 0.5f
            val stroke = 4.dp.toPx()
            val white = Color.White
            // Arriba: puntas de flecha hacia dentro
            drawLine(white, Offset(x1, yTop), Offset(x2, yTop), stroke)
            drawLine(white, Offset(x1, yTop), Offset(x1 + dx, yTop - dy), stroke)
            drawLine(white, Offset(x1, yTop), Offset(x1 + dx, yTop + dy), stroke)
            drawLine(white, Offset(x2, yTop), Offset(x2 - dx, yTop - dy), stroke)
            drawLine(white, Offset(x2, yTop), Offset(x2 - dx, yTop + dy), stroke)
            // Abajo: aletas hacia fuera
            drawLine(white, Offset(x1, yBottom), Offset(x2, yBottom), stroke)
            drawLine(white, Offset(x1, yBottom), Offset(x1 - dx, yBottom - dy), stroke)
            drawLine(white, Offset(x1, yBottom), Offset(x1 - dx, yBottom + dy), stroke)
            drawLine(white, Offset(x2, yBottom), Offset(x2 + dx, yBottom - dy), stroke)
            drawLine(white, Offset(x2, yBottom), Offset(x2 + dx, yBottom + dy), stroke)
            if (reveal) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                drawLine(MlViolet, Offset(x1, h * 0.1f), Offset(x1, h * 0.9f), 2.dp.toPx(), pathEffect = dash)
                drawLine(MlViolet, Offset(x2, h * 0.1f), Offset(x2, h * 0.9f), 2.dp.toPx(), pathEffect = dash)
            }
        }
        if (!reveal) {
            val options = listOf("La de arriba", "La de abajo", "Son iguales")
            options.forEachIndexed { i, text ->
                OutlinedButton(
                    onClick = {
                        answer = i
                        onComplete(if (i == 2) 100 else 70)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(text) }
            }
        } else {
            Note(
                "Las dos líneas miden exactamente lo mismo: las guías violetas lo muestran. " +
                    (if (answer == 2) "Acertaste: sabes que es una ilusión. " else "Si dijiste que una era más larga, te pasa a casi todo el mundo. ") +
                    "Aunque ahora lo sepas, seguramente la de abajo siga pareciéndote más larga: la percepción es automática y no se corrige con saber la respuesta."
            )
        }
    }
}

// ---------------------------------------------------------------- Contraste simultáneo

@Composable
private fun ContrastDemo(onComplete: (Int) -> Unit) {
    var answer by remember { mutableIntStateOf(-1) }
    val reveal = answer >= 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Body("Hay un cuadrado gris sobre cada fondo. ¿Cuál es más claro?")
        Canvas(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp))) {
            val w = size.width
            val h = size.height
            val gray = Color(0xFF808080)
            val sq = h * 0.4f
            val top = (h - sq) / 2f
            drawRect(Color(0xFFE6E6E6), Offset.Zero, Size(w / 2f, h))
            drawRect(Color(0xFF1E1E1E), Offset(w / 2f, 0f), Size(w / 2f, h))
            drawRect(gray, Offset(w * 0.25f - sq / 2f, top), Size(sq, sq))
            drawRect(gray, Offset(w * 0.75f - sq / 2f, top), Size(sq, sq))
            if (reveal) {
                drawRect(gray, Offset(w * 0.25f + sq / 2f, top + sq * 0.35f), Size(w * 0.5f - sq, sq * 0.3f))
            }
        }
        if (!reveal) {
            val options = listOf("El de la izquierda", "El de la derecha", "Son iguales")
            options.forEachIndexed { i, text ->
                OutlinedButton(
                    onClick = {
                        answer = i
                        onComplete(if (i == 2) 100 else 70)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(text) }
            }
        } else {
            Note(
                "Los dos cuadrados son exactamente del mismo gris: la barra que los une lo demuestra. " +
                    "El cerebro juzga el brillo por comparación con lo que rodea a cada objeto, no de forma absoluta."
            )
        }
    }
}

// ---------------------------------------------------------------- Ceguera por falta de atención

private enum class InPhase { INTRO, PLAY, COUNT, SURPRISE, RESULT }

@Composable
private fun InattentionDemo(onComplete: (Int) -> Unit) {
    val surpriseIndex = 12
    val setup = remember {
        val others = "BCDEFGHKLM".toList().map { it.toString() }
        val total = 24
        val aCount = Random.nextInt(5, 9)
        val positions = (0 until total).filter { it != surpriseIndex }.shuffled().take(aCount).toSet()
        val items = List(total) { i ->
            when {
                i == surpriseIndex -> "SURPRISE"
                i in positions -> "A"
                else -> others.random()
            }
        }
        val wrong = listOf(aCount - 2, aCount - 1, aCount + 1, aCount + 2).filter { it >= 1 }.shuffled().take(3)
        Triple(items, aCount, (wrong + aCount).shuffled())
    }
    val items = setup.first
    val aCount = setup.second
    var phase by remember { mutableStateOf(InPhase.INTRO) }
    var idx by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var countAnswer by remember { mutableIntStateOf(-1) }
    var sawSurprise by remember { mutableStateOf(false) }

    LaunchedEffect(phase) {
        if (phase == InPhase.PLAY) {
            for (i in items.indices) {
                idx = i
                visible = true
                delay(700)
                visible = false
                delay(250)
            }
            phase = InPhase.COUNT
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (phase) {
            InPhase.INTRO -> {
                Body("Van a aparecer letras una a una. Tu tarea: contar cuántas veces aparece la letra A. Concéntrate.")
                Button(onClick = { phase = InPhase.PLAY }, modifier = Modifier.fillMaxWidth()) { Text("Empezar") }
            }
            InPhase.PLAY -> {
                Body("Cuenta las A…")
                Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                    if (visible) {
                        if (items[idx] == "SURPRISE") {
                            Box(Modifier.size(80.dp).clip(CircleShape).background(MlError))
                        } else {
                            Text(items[idx], fontSize = 90.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            InPhase.COUNT -> {
                Body("¿Cuántas veces apareció la letra A?")
                setup.third.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { value ->
                            OutlinedButton(
                                onClick = {
                                    countAnswer = value
                                    phase = InPhase.SURPRISE
                                },
                                modifier = Modifier.weight(1f).height(56.dp)
                            ) { Text(value.toString(), fontSize = 20.sp) }
                        }
                    }
                }
            }
            InPhase.SURPRISE -> {
                Body("Otra pregunta: ¿viste en algún momento algo que no fuera una letra?")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            sawSurprise = true
                            phase = InPhase.RESULT
                            onComplete(100)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Sí") }
                    OutlinedButton(
                        onClick = {
                            sawSurprise = false
                            phase = InPhase.RESULT
                            onComplete(100)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("No") }
                }
            }
            InPhase.RESULT -> {
                Note(
                    "Había $aCount letras A (contaste $countAnswer). " +
                        "En la posición ${surpriseIndex + 1} apareció un círculo rojo en lugar de una letra. " +
                        (if (sawSurprise) "Lo viste: no a todo el mundo le pasa lo mismo, y en esta versión simplificada el círculo destaca bastante. "
                        else "No lo viste: es justo lo que describe el fenómeno, y es muy habitual. ") +
                        "Cuando la atención está ocupada en una tarea exigente, podemos no percibir algo inesperado aunque esté a plena vista."
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Falsos recuerdos (DRM)

private val DrmWords = listOf(
    "cama", "sueño", "descanso", "almohada", "siesta", "despertar",
    "sábana", "pijama", "bostezo", "manta", "cansancio", "noche"
)

private class DrmItem(val word: String, val studied: Boolean, val note: String)

@Composable
private fun DrmDemo(onComplete: (Int) -> Unit) {
    val study = remember { DrmWords.shuffled() }
    val test = remember {
        val studied = DrmWords.shuffled().take(3).map { DrmItem(it, true, "estaba en la lista") }
        val lure = listOf(DrmItem("dormir", false, "señuelo: NO estaba en la lista"))
        val fresh = listOf("tenedor", "montaña", "lámpara").map { DrmItem(it, false, "no estaba en la lista") }
        (studied + lure + fresh).shuffled()
    }
    var phase by remember { mutableIntStateOf(0) }
    var idx by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    val answers = remember { mutableStateListOf<Boolean>() }

    LaunchedEffect(phase) {
        if (phase == 1) {
            for (i in study.indices) {
                idx = i
                visible = true
                delay(1100)
                visible = false
                delay(250)
            }
            idx = 0
            phase = 2
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (phase) {
            0 -> {
                Body("Verás una lista de 12 palabras, de una en una. Intenta memorizarlas. Después te preguntaré por algunas.")
                Button(onClick = { phase = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Empezar") }
            }
            1 -> {
                Body("Memoriza…")
                Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    if (visible) Text(study[idx], fontSize = 40.sp, fontWeight = FontWeight.Bold)
                }
            }
            2 -> {
                Body("¿Esta palabra estaba en la lista? (${idx + 1}/${test.size})")
                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    Text(test[idx].word, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(true to "Sí estaba", false to "No estaba").forEach { option ->
                        OutlinedButton(
                            onClick = {
                                answers.add(option.first)
                                if (idx + 1 < test.size) {
                                    idx += 1
                                } else {
                                    phase = 3
                                    val correct = test.indices.count { answers[it] == test[it].studied }
                                    onComplete(correct * 100 / test.size)
                                }
                            },
                            modifier = Modifier.weight(1f).height(56.dp)
                        ) { Text(option.second) }
                    }
                }
            }
            else -> {
                val lureIndex = test.indexOfFirst { it.word == "dormir" }
                val falseMemory = lureIndex >= 0 && answers.size > lureIndex && answers[lureIndex]
                MlCard(Modifier.fillMaxWidth()) {
                    test.forEachIndexed { i, item ->
                        val said = if (i < answers.size && answers[i]) "dijiste que sí" else "dijiste que no"
                        Text(
                            "${item.word}: $said (${item.note})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (item.word == "dormir") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
                Note(
                    (if (falseMemory) "Reconociste «dormir», pero no estaba en la lista: es un falso recuerdo, y es lo habitual en este experimento. "
                    else "No caíste con «dormir». En el estudio original, la mayoría de las personas sí lo hizo, así que no es un resultado habitual. ") +
                        "Todas las palabras estudiadas estaban asociadas a «dormir», y el cerebro rellena el hueco con el concepto que conecta la lista. " +
                        "Aun así, el recuerdo falso se siente tan real como uno verdadero."
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Posición serial

private fun normalizeWord(s: String): String =
    Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

@Composable
private fun SerialPositionDemo(onComplete: (Int) -> Unit) {
    val words = remember { WordBank.words.shuffled().take(12) }
    var phase by remember { mutableIntStateOf(0) }
    var idx by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    var recalled by remember { mutableStateOf(listOf<Boolean>()) }

    LaunchedEffect(phase) {
        if (phase == 1) {
            for (i in words.indices) {
                idx = i
                visible = true
                delay(1100)
                visible = false
                delay(200)
            }
            phase = 2
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (phase) {
            0 -> {
                Body("Verás 12 palabras, una cada poco más de un segundo. Memorízalas. Después las escribirás en cualquier orden.")
                Button(onClick = { phase = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Empezar") }
            }
            1 -> {
                Body("Memoriza…")
                Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    if (visible) Text(words[idx], fontSize = 40.sp, fontWeight = FontWeight.Bold)
                }
            }
            2 -> {
                Body("Escribe todas las palabras que recuerdes, separadas por espacios o comas.")
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Palabras recordadas") },
                    minLines = 3
                )
                Button(
                    onClick = {
                        val tokens = text.split(Regex("[^\\p{L}]+")).filter { it.isNotBlank() }.map { normalizeWord(it) }.toSet()
                        recalled = words.map { normalizeWord(it) in tokens }
                        phase = 3
                        onComplete(100)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Terminar") }
            }
            else -> {
                Body("Así quedó tu recuerdo, según la posición de cada palabra:")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    recalled.forEachIndexed { i, ok ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (ok) MlSuccess else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${i + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ok) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                val first = recalled.take(4).count { it }
                val middle = recalled.drop(4).take(4).count { it }
                val last = recalled.drop(8).count { it }
                Note(
                    "Recordaste $first de las 4 primeras, $middle de las 4 centrales y $last de las 4 últimas (verde = recordada). " +
                        "En muchos grupos se recuerdan mejor las palabras del principio (primacía) y las del final (recencia) que las del medio. " +
                        "Con una sola prueba tu resultado puede desviarse: es una tendencia de grupo, no una ley para cada persona."
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Impresiones: cálido / frío

@Composable
private fun WarmColdDemo(onComplete: (Int) -> Unit) {
    val warm = remember { Random.nextBoolean() }
    var generous by remember { mutableFloatStateOf(5f) }
    var friendly by remember { mutableFloatStateOf(5f) }
    var sociable by remember { mutableFloatStateOf(5f) }
    var revealed by remember { mutableStateOf(false) }
    val word = if (warm) "cálida" else "fría"

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Body("Una persona es: inteligente, hábil, trabajadora, $word, decidida, práctica y cuidadosa.")
        Body("Imagina cómo es. Valora de 0 a 10 cómo de probable te parece que sea…")
        RatingSlider("Generosa", generous, revealed) { generous = it }
        RatingSlider("Simpática", friendly, revealed) { friendly = it }
        RatingSlider("Sociable", sociable, revealed) { sociable = it }
        if (!revealed) {
            Button(
                onClick = {
                    revealed = true
                    onComplete(100)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Ver el experimento") }
        } else {
            val other = if (warm) "fría" else "cálida"
            Note(
                "A ti te tocó la palabra «$word»; a otras personas se les muestra la misma lista con «$other». " +
                    "En el experimento clásico de Asch, quienes leyeron «cálida» describieron a la persona de forma mucho más favorable " +
                    "en rasgos que no aparecían en la lista (como generosa o sociable) que quienes leyeron «fría». " +
                    "Una sola palabra tiñó toda la impresión. Tu media fue ${((generous + friendly + sociable) / 3f * 10).roundToInt() / 10f} sobre 10."
            )
        }
    }
}

@Composable
private fun RatingSlider(label: String, value: Float, locked: Boolean, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text("${value.roundToInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = { if (!locked) onChange(it) }, valueRange = 0f..10f)
    }
}
