package com.mindlab.app.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.domain.Analytics
import com.mindlab.app.domain.CustomTypes
import com.mindlab.app.domain.ExerciseType
import com.mindlab.app.domain.Snapshot
import com.mindlab.app.domain.TrainingModule
import com.mindlab.app.content.ConceptBank
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen
import com.mindlab.app.ui.module.ResultsViewModel
import com.mindlab.app.ui.theme.MlViolet
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatsScreen(onBack: () -> Unit, vm: ResultsViewModel = viewModel()) {
    val results by vm.results.collectAsStateWithLifecycle()
    val snapshot = remember(results) { Snapshot(results) }
    val real = snapshot.real

    SubScreen(title = "Estadísticas", onBack = onBack) {
        if (real.isEmpty()) {
            Text(
                "Todavía no hay datos. Completa algunos ejercicios y aquí verás tu evolución, tus récords y la comparación con tus sesiones anteriores.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            StatsContent(snapshot)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun BigStat(value: String, label: String, modifier: Modifier) {
    MlCard(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatsContent(s: Snapshot) {
    val real = s.real
    val today = LocalDate.now()
    val dayFormat = DateTimeFormatter.ofPattern("d MMM", Locale("es", "ES"))
    val accuracy = if (s.total == 0) 0 else s.correct * 100 / s.total

    // ---- Resumen
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BigStat("${s.total}", "ejercicios", Modifier.weight(1f))
        BigStat("$accuracy %", "de aciertos", Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BigStat(Analytics.formatDuration(real.sumOf { it.durationMs }), "tiempo dedicado", Modifier.weight(1f))
        BigStat("${s.bestStreak}", "días de mejor racha", Modifier.weight(1f))
    }

    // ---- Evolución de la precisión (14 días)
    SectionTitle("Evolución del rendimiento")
    val byDay = real.groupBy { Analytics.dateOf(it) }
    val days14 = (13 downTo 0).map { today.minusDays(it.toLong()) }
    val accuracyByDay: List<Float?> = days14.map { d ->
        val items = byDay[d].orEmpty()
        if (items.isEmpty()) null else items.count { it.correct } * 100f / items.size
    }
    MlCard(Modifier.fillMaxWidth()) {
        Text("Porcentaje de aciertos por día (14 días)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        LineChart(accuracyByDay, days14.map { it.format(dayFormat) })
    }

    // ---- Tiempo dedicado (7 días)
    SectionTitle("Tiempo dedicado")
    val days7 = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val minutes = days7.map { d -> byDay[d].orEmpty().sumOf { it.durationMs } / 60000f }
    MlCard(Modifier.fillMaxWidth()) {
        Text("Minutos de entrenamiento por día (7 días)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        BarChart(minutes, days7.map { it.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale("es", "ES")) }, MlViolet)
    }

    // ---- Por módulos
    SectionTitle("Evolución por módulos")
    val modules = TrainingModule.values()
    MlCard(Modifier.fillMaxWidth()) {
        modules.forEach { m ->
            val items = real.filter { it.module == m.name }
            val acc = if (items.isEmpty()) 0 else items.count { it.correct } * 100 / items.size
            HBar(
                label = m.title,
                valueText = if (items.isEmpty()) "sin datos" else "$acc % · ${items.size} ejercicios",
                fraction = acc / 100f
            )
            Spacer(Modifier.height(10.dp))
        }
    }

    SectionTitle("Aciertos y errores")
    MlCard(Modifier.fillMaxWidth()) {
        modules.forEach { m ->
            val items = real.filter { it.module == m.name }
            StackedBar(m.title, items.count { it.correct }, items.count { !it.correct })
            Spacer(Modifier.height(10.dp))
        }
    }

    // ---- Dificultad alcanzada
    SectionTitle("Dificultad alcanzada")
    MlCard(Modifier.fillMaxWidth()) {
        val played = ExerciseType.values().filter { t -> real.any { it.exerciseType == t.name } }
        if (played.isEmpty()) {
            Text("Aún no has jugado ejercicios por niveles.", style = MaterialTheme.typography.bodyMedium)
        }
        played.forEach { t ->
            val best = real.filter { it.exerciseType == t.name && it.correct }.maxOfOrNull { it.difficulty } ?: 0
            HBar(t.title, "nivel $best de ${t.maxLevel}", best / t.maxLevel.toFloat(), MlViolet)
            Spacer(Modifier.height(10.dp))
        }
        HBar("Casos de Deducción resueltos", "${s.casesSolved} de ${Snapshot.caseCount}", s.casesSolved / Snapshot.caseCount.toFloat())
        Spacer(Modifier.height(10.dp))
        HBar("Conceptos de Psicología", "${s.conceptsDone} de ${Snapshot.conceptCount}", s.conceptsDone / Snapshot.conceptCount.toFloat())
    }

    // ---- Récords
    SectionTitle("Mejores resultados")
    MlCard(Modifier.fillMaxWidth()) {
        val records = mutableListOf<Pair<String, String>>()
        records.add("Mejor racha" to "${s.bestStreak} día(s)")
        if (s.maxCorrectLevel > 0) records.add("Nivel más alto superado" to "${s.maxCorrectLevel}")
        s.bestReactionMs?.let { records.add("Reacción más rápida" to "$it ms") }
        real.filter { it.exerciseType == ExerciseType.ATT_CONCENTRATION.name && it.correct }
            .minOfOrNull { it.durationMs }?.let { records.add("Mejor tabla de concentración" to Analytics.formatDuration(it)) }
        real.filter { it.exerciseType == ExerciseType.ATT_SEARCH.name && it.correct }
            .minOfOrNull { it.durationMs }?.let { records.add("Búsqueda visual más rápida" to "${it / 1000.0} s".replace('.', ',')) }
        real.filter { it.exerciseType == CustomTypes.CASE }.maxOfOrNull { it.score }
            ?.let { records.add("Mejor puntuación en un caso" to "$it / 100") }
        byDay.maxByOrNull { it.value.size }?.let {
            records.add("Más ejercicios en un día" to "${it.value.size} (${it.key.format(dayFormat)})")
        }
        records.forEach { (name, value) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(name, style = MaterialTheme.typography.bodyMedium)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
        }
    }

    // ---- Comparación
    SectionTitle("Comparación con sesiones anteriores")
    val thisWeek = Analytics.week(real, today, 0)
    val lastWeek = Analytics.week(real, today, 1)
    MlCard(Modifier.fillMaxWidth()) {
        Text("Esta semana frente a la anterior", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        CompareRow("Ejercicios", "${thisWeek.count}", "${lastWeek.count}")
        CompareRow("Aciertos", "${thisWeek.accuracy} %", "${lastWeek.accuracy} %")
        CompareRow("Tiempo", Analytics.formatDuration(thisWeek.timeMs), Analytics.formatDuration(lastWeek.timeMs))
    }
    Spacer(Modifier.height(12.dp))
    val sessions = Analytics.sessions(real)
    MlCard(Modifier.fillMaxWidth()) {
        Text("Últimas sesiones", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        sessions.takeLast(5).reversed().forEach { session ->
            val name = ExerciseType.fromId(session.type)?.title
                ?: if (session.type == CustomTypes.CASE) "Caso de Deducción" else "Concepto de Psicología"
            val date = Analytics.dateOf(session.items.first()).format(dayFormat)
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$name · $date", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text("${session.correct}/${session.total}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
        }
        val last = sessions.lastOrNull()
        if (last != null) {
            val before = sessions.dropLast(1).filter { it.type == last.type }
            if (before.isNotEmpty()) {
                val avg = before.map { it.accuracy }.average().toInt()
                val diff = last.accuracy - avg
                val comparison = when {
                    diff > 0 -> "mejor"
                    diff < 0 -> "peor"
                    else -> "igual"
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Tu última sesión de ${ExerciseType.fromId(last.type)?.title ?: "este tipo"}: ${last.accuracy} % de aciertos, $comparison que tu media anterior (${avg} %).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun CompareRow(label: String, now: String, before: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(now, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text("antes: $before", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
