package com.mindlab.app.ui.psychology

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.content.Concept
import com.mindlab.app.content.ConceptBank
import com.mindlab.app.content.DemoActivity
import com.mindlab.app.content.QuizActivity
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen
import com.mindlab.app.ui.games.FeedbackBar
import com.mindlab.app.ui.games.Tile
import com.mindlab.app.ui.games.nowMs
import com.mindlab.app.ui.module.ResultsViewModel
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun ConceptScreen(conceptId: String, onBack: () -> Unit, vm: ResultsViewModel = viewModel()) {
    val concept = remember(conceptId) { ConceptBank.byId(conceptId) }
    if (concept == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val start = remember { nowMs() }
    var finishedScore by remember { mutableIntStateOf(-1) }
    var xpGained by remember { mutableIntStateOf(0) }

    val onComplete: (Int) -> Unit = { score ->
        if (finishedScore < 0) {
            finishedScore = score
            xpGained = vm.recordConcept(concept, score, nowMs() - start)
        }
    }

    SubScreen(title = concept.title, onBack = onBack) {
        Text(
            "${concept.category} · ${if (concept.isExperiment) "Experimento" else "Cuestionario"}",
            style = MaterialTheme.typography.labelLarge,
            color = MlViolet
        )
        Spacer(Modifier.height(8.dp))
        concept.paragraphs.forEach { p ->
            Text(p, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(10.dp))
        }
        MlCard(Modifier.fillMaxWidth()) {
            Text("Idea clave", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MlViolet)
            Spacer(Modifier.height(4.dp))
            Text(concept.keyIdea, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Fuentes: ${concept.sources}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        Text("Actividad", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        when (val activity = concept.activity) {
            is QuizActivity -> QuizRunner(activity, vm, onComplete)
            is DemoActivity -> DemoHost(activity.demoId, onComplete)
        }
        if (finishedScore >= 0) {
            Spacer(Modifier.height(14.dp))
            MlCard(Modifier.fillMaxWidth()) {
                Text("Actividad completada", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MlSuccess)
                Text(
                    "Puntuación: $finishedScore / 100 · +$xpGained XP",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun QuizRunner(activity: QuizActivity, vm: ResultsViewModel, onComplete: (Int) -> Unit) {
    var qi by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableIntStateOf(-1) }
    var hits by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val total = activity.questions.size

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!finished) {
            val q = activity.questions[qi]
            val order = remember(qi) {
                if (q.options.size > 2) q.options.indices.shuffled() else q.options.indices.toList()
            }
            val shownCorrect = order.indexOf(q.correct)
            Text(
                "${activity.intro} (${qi + 1}/$total)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MlCard(Modifier.fillMaxWidth()) {
                Text(q.prompt, style = MaterialTheme.typography.bodyLarge)
            }
            order.forEachIndexed { shownIndex, originalIndex ->
                val answered = chosen >= 0
                val border = when {
                    !answered -> MlBorder
                    shownIndex == shownCorrect -> MlSuccess
                    shownIndex == chosen -> MlError
                    else -> MlBorder
                }
                val click: (() -> Unit)? = if (answered) null else ({
                    chosen = shownIndex
                    if (shownIndex == shownCorrect) {
                        hits += 1
                        vm.feedback.success()
                    } else {
                        vm.feedback.failure()
                    }
                })
                Tile(Modifier.fillMaxWidth(), borderColor = border, onClick = click) {
                    Text(
                        q.options[originalIndex],
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            if (chosen >= 0) {
                FeedbackBar(
                    correct = chosen == shownCorrect,
                    title = if (chosen == shownCorrect) "¡Correcto!" else "No exactamente",
                    detail = q.explanation,
                    onContinue = {
                        if (qi < total - 1) {
                            qi += 1
                            chosen = -1
                        } else {
                            finished = true
                            onComplete(hits * 100 / total)
                        }
                    }
                )
            }
        } else {
            MlCard(Modifier.fillMaxWidth()) {
                Text("Aciertos: $hits de $total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
