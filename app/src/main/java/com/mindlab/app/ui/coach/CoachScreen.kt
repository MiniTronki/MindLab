package com.mindlab.app.ui.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.domain.Coach
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen
import com.mindlab.app.ui.module.ResultsViewModel
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun CoachScreen(onBack: () -> Unit, onNavigate: (String) -> Unit, vm: ResultsViewModel = viewModel()) {
    val results by vm.results.collectAsStateWithLifecycle()
    val report = remember(results) { Coach.build(results) }

    SubScreen(title = "MindLab Coach", onBack = onBack) {
        Text(
            "Tu entrenador local: analiza tu historial con reglas y estadísticas para decirte qué practicar. No es una inteligencia artificial generativa y tus datos no salen de tu teléfono.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        CoachSection("Resumen del rendimiento") {
            report.summary.forEach { Bullet(it) }
        }

        if (report.strengths.isNotEmpty()) {
            CoachSection("Tus puntos fuertes", MlSuccess) {
                report.strengths.forEach { Bullet(it) }
            }
        }
        if (report.weaknesses.isNotEmpty()) {
            CoachSection("Habilidades que conviene practicar", MlViolet) {
                report.weaknesses.forEach { Bullet(it) }
            }
        }

        Text(
            "Ejercicios recomendados",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        report.recommendations.forEach { r ->
            MlCard(Modifier.fillMaxWidth()) {
                Text(r.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(r.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Button(onClick = { onNavigate(r.route) }) { Text("Entrenar") }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (report.hasData) {
            CoachSection("Análisis de errores") {
                report.errorInsights.forEach { Bullet(it) }
            }
        }

        CoachSection("Explicaciones de respuestas") {
            Bullet("Al terminar cada ejercicio, lógica, deducción y psicología te explican por qué una respuesta es correcta o incorrecta. Léelas: es donde más se aprende.")
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun CoachSection(title: String, accent: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary, content: @Composable () -> Unit) {
    MlCard(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.height(6.dp))
        content()
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun Bullet(text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
        Text("•  ", style = MaterialTheme.typography.bodyMedium)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
