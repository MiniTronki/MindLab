package com.mindlab.app.ui.games

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mindlab.app.content.ContentPicker
import com.mindlab.app.content.Puzzle
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess

/**
 * Pregunta de opción múltiple con explicación. La usan acertijos, razonamiento, lateral,
 * series, matemáticas, deducciones y "¿Qué falta?".
 */
@Composable
fun ChoiceGame(
    prompt: String,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    contentId: String,
    fx: FeedbackManager,
    onFinished: (RoundResult) -> Unit,
    extra: @Composable () -> Unit = {}
) {
    val start = remember { nowMs() }
    var chosen by remember { mutableIntStateOf(-1) }
    var result by remember { mutableStateOf<RoundResult?>(null) }

    fun choose(i: Int) {
        if (result != null) return
        chosen = i
        val ok = i == correctIndex
        result = RoundResult(ok, if (ok) 100 else 0, nowMs() - start, contentId)
        if (ok) fx.success() else fx.failure()
    }

    GameBody {
        MlCard(Modifier.fillMaxWidth()) {
            Text(prompt, style = MaterialTheme.typography.bodyLarge)
        }
        extra()
        val answered = result != null
        options.forEachIndexed { i, text ->
            val border = when {
                !answered -> MlBorder
                i == correctIndex -> MlSuccess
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
        val r = result
        if (r != null) {
            FeedbackBar(
                correct = r.correct,
                title = if (r.correct) "¡Correcto!" else "No es esa",
                detail = explanation,
                onContinue = { onFinished(r) }
            )
        }
    }
}

/** Elige una pregunta del banco (sin repetir las ya vistas) y la juega como [ChoiceGame]. */
@Composable
fun PuzzleGame(
    bank: List<Puzzle>,
    level: Int,
    seen: Set<String>,
    fx: FeedbackManager,
    onFinished: (RoundResult) -> Unit
) {
    val setup = remember {
        val puzzle = ContentPicker.pick(bank, seen, ContentPicker.tierForLevel(level))
        val options = (listOf(puzzle.correct) + puzzle.wrong).shuffled()
        Triple(puzzle, options, options.indexOf(puzzle.correct))
    }
    val puzzle = setup.first
    ChoiceGame(
        prompt = puzzle.prompt,
        options = setup.second,
        correctIndex = setup.third,
        explanation = puzzle.explanation,
        contentId = puzzle.id,
        fx = fx,
        onFinished = onFinished
    )
}
