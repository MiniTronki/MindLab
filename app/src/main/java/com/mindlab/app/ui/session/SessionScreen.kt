package com.mindlab.app.ui.session

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.domain.ExerciseType
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.games.GameHost
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun SessionScreen(typeId: String, onExit: () -> Unit, vm: SessionViewModel = viewModel()) {
    val type = remember(typeId) { ExerciseType.fromId(typeId) }
    if (type == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }
    LaunchedEffect(type) { vm.start(type) }
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Filled.Close, contentDescription = "Salir")
                }
                Column(Modifier.weight(1f)) {
                    Text(type.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (!state.loading && !state.finished) {
                        Text(
                            "Ronda ${state.round + 1} de ${type.rounds}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!state.loading && !state.finished) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            "Nivel ${state.level}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            if (!state.loading) {
                LinearProgressIndicator(
                    progress = { state.round.toFloat() / type.rounds },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxSize()) {
                when {
                    state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    state.finished -> SessionSummary(
                        type = type,
                        state = state,
                        onAgain = { vm.playAgain() },
                        onExit = onExit
                    )
                    else -> {
                        val round = state.round
                        key(round) {
                            GameHost(type, state.level, state.seenIds, vm.feedback) { result ->
                                vm.finishRound(round, result)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionSummary(type: ExerciseType, state: SessionState, onAgain: () -> Unit, onExit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Sesión completada", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        MlCard(Modifier.fillMaxWidth()) {
            SummaryRow("Aciertos", "${state.correctCount} de ${type.rounds}")
            SummaryRow("Puntuación media", "${state.scoreSum / type.rounds} / 100")
            SummaryRow("Experiencia ganada", "+${state.xpEarned} XP")
            SummaryRow("Próximo nivel", "${state.level}")
        }
        if (state.maxCorrectLevel > state.bestBefore) {
            MlCard(Modifier.fillMaxWidth()) {
                Text(
                    if (state.bestBefore == 0) "Primer récord registrado" else "¡Nuevo récord de nivel!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MlViolet
                )
                Text(
                    "Has superado el nivel ${state.maxCorrectLevel} en ${type.title}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Button(onClick = onAgain, modifier = Modifier.fillMaxWidth()) { Text("Entrenar de nuevo") }
        OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}
