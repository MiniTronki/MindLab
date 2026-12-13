package com.mindlab.app.ui.deduction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.content.CaseBank
import com.mindlab.app.content.CaseFile
import com.mindlab.app.domain.CaseOutcome
import com.mindlab.app.domain.CaseScoring
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SectionTabs
import com.mindlab.app.ui.common.SubScreen
import com.mindlab.app.ui.games.Tile
import com.mindlab.app.ui.games.nowMs
import com.mindlab.app.ui.module.ResultsViewModel
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlError
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun CaseScreen(caseId: String, onBack: () -> Unit, vm: ResultsViewModel = viewModel()) {
    val case = remember(caseId) { CaseBank.byId(caseId) }
    if (case == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    var tab by remember { mutableIntStateOf(0) }
    var marked by remember { mutableStateOf(setOf<String>()) }
    var chosen by remember { mutableIntStateOf(-1) }
    var outcome by remember { mutableStateOf<CaseOutcome?>(null) }
    var xpGained by remember { mutableIntStateOf(0) }
    val start = remember { nowMs() }
    val locked = outcome != null

    fun toggle(id: String) {
        if (locked) return
        marked = if (id in marked) marked - id else marked + id
    }

    fun submit() {
        if (chosen < 0 || locked) return
        val o = CaseScoring.evaluate(case, chosen, marked)
        outcome = o
        xpGained = vm.recordCase(case, o, nowMs() - start)
        if (o.correct) vm.feedback.success() else vm.feedback.failure()
    }

    SubScreen(title = case.title, onBack = onBack) {
        SectionTabs(
            titles = listOf("Caso", "Testimonios", "Cronología", "Pruebas", "Conclusión"),
            selected = tab,
            onSelect = { tab = it }
        )
        Spacer(Modifier.height(14.dp))
        when (tab) {
            0 -> {
                MlCard(Modifier.fillMaxWidth()) {
                    Text(
                        "${CaseScoring.difficultyLabel(case.difficulty)} · ${case.tagline}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MlViolet
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(case.story, style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(12.dp))
                Text("Personajes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                case.people.forEach { p ->
                    MlCard(Modifier.fillMaxWidth()) {
                        Text(p.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(p.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                MlCard(Modifier.fillMaxWidth()) {
                    Text("Cómo investigar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Revisa testimonios, cronología y pruebas. Marca con ★ lo que te parezca relevante y, cuando lo tengas claro, ve a Conclusión. Ojo: alguien puede mentir, y no toda la información es útil.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            1 -> case.statements.forEach { s ->
                EvidenceCard(s.who, "«${s.text}»", s.id in marked, locked) { toggle(s.id) }
            }
            2 -> {
                if (case.timeline.isEmpty()) {
                    Text(
                        "En este caso no hay una cronología fiable: tendrás que deducir con lo que tienes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                case.timeline.forEach { e ->
                    EvidenceCard(e.time, e.text, e.id in marked, locked) { toggle(e.id) }
                }
            }
            3 -> case.clues.forEach { c ->
                EvidenceCard(c.title, c.text, c.id in marked, locked) { toggle(c.id) }
            }
            else -> ConclusionTab(
                case = case,
                marked = marked,
                chosen = chosen,
                outcome = outcome,
                xpGained = xpGained,
                onChoose = { if (!locked) chosen = it },
                onSubmit = { submit() },
                onBack = onBack
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun EvidenceCard(title: String, text: String, marked: Boolean, locked: Boolean, onToggle: () -> Unit) {
    MlCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onToggle, enabled = !locked) {
                Icon(
                    if (marked) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = if (marked) "Quitar de relevantes" else "Marcar como relevante",
                    tint = if (marked) MlViolet else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ConclusionTab(
    case: CaseFile,
    marked: Set<String>,
    chosen: Int,
    outcome: CaseOutcome?,
    xpGained: Int,
    onChoose: (Int) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(case.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        case.hypotheses.forEachIndexed { i, h ->
            val border = when {
                outcome != null && h.correct -> MlSuccess
                outcome != null && i == chosen -> MlError
                outcome == null && i == chosen -> MaterialTheme.colorScheme.primary
                else -> MlBorder
            }
            val click: (() -> Unit)? = if (outcome == null) ({ onChoose(i) }) else null
            Tile(Modifier.fillMaxWidth(), borderColor = border, onClick = click) {
                Text(
                    h.text,
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        MlCard(Modifier.fillMaxWidth()) {
            Text("Pruebas marcadas (${marked.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (marked.isEmpty()) {
                Text(
                    "Aún no has marcado ninguna con ★. Las pruebas que señales cuentan para tu puntuación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                marked.forEach { id ->
                    Text("• ${case.evidenceLabel(id)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (outcome == null) {
            Button(onClick = onSubmit, enabled = chosen >= 0, modifier = Modifier.fillMaxWidth()) {
                Text("Presentar conclusión")
            }
        } else {
            ResultSection(case, chosen, marked, outcome, xpGained, onBack)
        }
    }
}

@Composable
private fun ResultSection(
    case: CaseFile,
    chosen: Int,
    marked: Set<String>,
    outcome: CaseOutcome,
    xpGained: Int,
    onBack: () -> Unit
) {
    val mine = case.hypotheses[chosen]
    val right = case.hypotheses.first { it.correct }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MlCard(Modifier.fillMaxWidth()) {
            Text(
                if (outcome.correct) "¡Caso resuelto!" else "Conclusión incorrecta",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (outcome.correct) MlSuccess else MlError
            )
            Text(
                "Puntuación: ${outcome.score} / 100 · +$xpGained XP",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        MlCard(Modifier.fillMaxWidth()) {
            Text("Tu hipótesis: ${mine.text}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(mine.explanation, style = MaterialTheme.typography.bodyMedium)
        }
        if (!outcome.correct) {
            MlCard(Modifier.fillMaxWidth()) {
                Text("La solución: ${right.text}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MlSuccess)
                Spacer(Modifier.height(4.dp))
                Text(right.explanation, style = MaterialTheme.typography.bodyMedium)
            }
        }
        MlCard(Modifier.fillMaxWidth()) {
            Text("Resumen del razonamiento", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(case.solution, style = MaterialTheme.typography.bodyMedium)
        }
        MlCard(Modifier.fillMaxWidth()) {
            Text(
                "Pruebas clave: ${outcome.keyHit} de ${outcome.keyTotal} marcadas",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            case.keyEvidence.forEach { id ->
                val hit = id in marked
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Icon(
                        if (hit) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = if (hit) MlSuccess else MlError
                    )
                    Text("  ${case.evidenceLabel(id)}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (outcome.extraMarked > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Marcaste ${outcome.extraMarked} prueba(s) de más: seleccionar menos y mejor da más puntos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver a los casos") }
    }
}
