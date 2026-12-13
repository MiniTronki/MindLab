package com.mindlab.app.ui.psychology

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.content.ConceptBank
import com.mindlab.app.domain.CustomTypes
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen
import com.mindlab.app.ui.module.ResultsViewModel
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun ConceptListScreen(onBack: () -> Unit, onOpen: (String) -> Unit, vm: ResultsViewModel = viewModel()) {
    val results by vm.results.collectAsStateWithLifecycle()
    val done = results.filter { it.exerciseType == CustomTypes.CONCEPT && it.correct }.map { it.exerciseId }.toSet()

    SubScreen(title = "Psicología", onBack = onBack) {
        Text(
            "Conceptos de psicología cognitiva y social, explicados con rigor. Cada uno incluye una actividad interactiva: un experimento o un cuestionario. Los experimentos son demostraciones informales: un solo resultado no prueba nada.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Completados: ${done.size} de ${ConceptBank.concepts.size}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )
        ConceptBank.categories.forEach { category ->
            val items = ConceptBank.concepts.filter { it.category == category }
            if (items.isNotEmpty()) {
                Text(
                    category,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                items.forEach { concept ->
                    Box(Modifier.clip(RoundedCornerShape(20.dp)).clickable { onOpen(concept.id) }) {
                        MlCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (concept.isExperiment) "Experimento" else "Cuestionario",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MlViolet
                                )
                                if (concept.id in done) {
                                    Text("Completado", style = MaterialTheme.typography.labelMedium, color = MlSuccess)
                                }
                            }
                            Text(concept.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                concept.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
