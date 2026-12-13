package com.mindlab.app.ui.deduction

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.content.CaseBank
import com.mindlab.app.domain.CaseScoring
import com.mindlab.app.domain.CustomTypes
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen
import com.mindlab.app.ui.module.ResultsViewModel
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun CaseListScreen(onBack: () -> Unit, onOpenCase: (String) -> Unit, vm: ResultsViewModel = viewModel()) {
    val results by vm.results.collectAsStateWithLifecycle()
    val caseResults = results.filter { it.exerciseType == CustomTypes.CASE }
    val solved = caseResults.filter { it.correct }.map { it.exerciseId }.toSet()

    SubScreen(title = "Deducción", onBack = onBack) {
        Text(
            "Investiga casos ficticios: lee los testimonios, la cronología y las pruebas, marca lo relevante con ★ y presenta tu conclusión. Resolver casos desbloquea otros más difíciles.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Casos resueltos: ${solved.size} de ${CaseBank.cases.size}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
        )
        CaseBank.cases.forEachIndexed { index, case ->
            val isSolved = case.id in solved
            val required = CaseBank.requiredSolved(index)
            val locked = !isSolved && solved.size < required
            val best = caseResults.filter { it.exerciseId == case.id }.maxOfOrNull { it.score }
            val attempts = caseResults.count { it.exerciseId == case.id }
            Box(
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .then(if (locked) Modifier else Modifier.clickable { onOpenCase(case.id) })
            ) {
                MlCard(Modifier.fillMaxWidth().alpha(if (locked) 0.55f else 1f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Caso ${index + 1}", style = MaterialTheme.typography.labelLarge, color = MlViolet)
                        Text(
                            CaseScoring.difficultyLabel(case.difficulty),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(case.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        case.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    when {
                        locked -> Text(
                            "Bloqueado: resuelve ${required - solved.size} caso(s) más para abrirlo.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MlViolet
                        )
                        isSolved -> Text(
                            "Resuelto · mejor puntuación $best/100 · $attempts intento(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MlSuccess
                        )
                        attempts > 0 -> Text(
                            "Sin resolver · $attempts intento(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        else -> Text(
                            "Toca para investigar",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
