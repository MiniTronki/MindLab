package com.mindlab.app.ui.module

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.mindlab.app.data.ExerciseResult
import com.mindlab.app.domain.Adaptive
import com.mindlab.app.domain.ExerciseType
import com.mindlab.app.domain.TrainingModule
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen

@Composable
fun ModuleScreen(
    module: TrainingModule,
    onBack: () -> Unit,
    onPlay: (ExerciseType) -> Unit,
    vm: ResultsViewModel = viewModel()
) {
    val results by vm.results.collectAsStateWithLifecycle()
    SubScreen(title = module.title, onBack = onBack) {
        Text(
            module.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        ExerciseType.values().filter { it.module == module }.forEach { type ->
            ExerciseCard(
                type = type,
                results = results.filter { it.exerciseType == type.name },
                onClick = { onPlay(type) }
            )
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ExerciseCard(type: ExerciseType, results: List<ExerciseResult>, onClick: () -> Unit) {
    val last = results.firstOrNull()
    val current = if (last == null) "Nuevo" else "${Adaptive.next(last.difficulty, last.correct, type.maxLevel)}"
    val best = results.filter { it.correct }.maxOfOrNull { it.difficulty }
    val accuracy = if (results.isEmpty()) "–" else "${results.count { it.correct } * 100 / results.size}%"

    Box(Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)) {
        MlCard(Modifier.fillMaxWidth()) {
            Text(type.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                type.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Nivel actual", current)
                Stat("Mejor nivel", best?.toString() ?: "–")
                Stat("Aciertos", accuracy)
                Stat("Intentos", "${results.size}")
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
