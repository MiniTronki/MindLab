package com.mindlab.app.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.data.DayStat
import com.mindlab.app.data.HomeStats
import com.mindlab.app.domain.ChallengeStatus
import com.mindlab.app.domain.TrainingModule
import com.mindlab.app.ui.common.MindLabLogo
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.theme.MlBorder
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet
import java.time.format.TextStyle as DayTextStyle
import java.util.Locale
import kotlin.math.max

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    onOpenModule: (TrainingModule) -> Unit,
    onOpenStats: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenCoach: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val stats by vm.stats.collectAsStateWithLifecycle()
    val challenges by vm.challenges.collectAsStateWithLifecycle()
    val newAchievements by vm.newAchievements.collectAsStateWithLifecycle()
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        val current = stats
        if (current == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            HomeContent(
                stats = current,
                challenges = challenges,
                padding = padding,
                onOpenSettings = onOpenSettings,
                onOpenModule = onOpenModule,
                onOpenStats = onOpenStats,
                onOpenAchievements = onOpenAchievements,
                onOpenCoach = onOpenCoach
            )
        }
    }
    if (newAchievements.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { vm.markAnnounced(newAchievements.map { it.id }.toSet()) },
            title = { Text(if (newAchievements.size == 1) "¡Nuevo logro!" else "¡Nuevos logros!") },
            text = {
                Column {
                    newAchievements.forEach { a ->
                        Text(a.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            a.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.markAnnounced(newAchievements.map { it.id }.toSet()) }) { Text("Genial") }
            }
        )
    }
}

@Composable
private fun HomeContent(
    stats: HomeStats,
    challenges: List<ChallengeStatus>,
    padding: PaddingValues,
    onOpenSettings: () -> Unit,
    onOpenModule: (TrainingModule) -> Unit,
    onOpenStats: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenCoach: () -> Unit
) {
    val info = stats.level
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding() + 8.dp,
            bottom = padding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MindLabLogo()
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("MindLab", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Entrenamiento cognitivo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Ajustes")
                }
            }
        }

        item {
            MlCard(Modifier.fillMaxWidth()) {
                Text(info.rank.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    info.rank.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Nivel ${info.level}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${info.xpIntoLevel} / ${info.xpSpan} XP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                var target by remember { mutableFloatStateOf(0f) }
                LaunchedEffect(info.progress) { target = info.progress }
                val animated by animateFloatAsState(target, tween(800), label = "xp")
                LinearProgressIndicator(
                    progress = { animated },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "${info.totalXp} XP acumulada",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MlCard(Modifier.weight(1f).fillMaxHeight()) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = MlViolet)
                    Spacer(Modifier.height(6.dp))
                    Text("${stats.streak}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (stats.streak == 1) "día de racha" else "días de racha",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                MlCard(Modifier.weight(1f).fillMaxHeight()) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("${stats.todayCount}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (stats.todayCount == 1) "ejercicio hoy" else "ejercicios hoy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "+${stats.todayXp} XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            MlCard(Modifier.fillMaxWidth()) {
                Text("Retos de hoy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                challenges.forEach { c ->
                    ChallengeRow(c)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        item {
            MlCard(Modifier.fillMaxWidth()) {
                Text("Actividad de los últimos 7 días", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                WeekChart(stats.last7)
                Spacer(Modifier.height(8.dp))
                val weekTotal = stats.last7.sumOf { it.count }
                Text(
                    if (weekTotal == 1) "1 ejercicio esta semana" else "$weekTotal ejercicios esta semana",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickLink("Estadísticas", Icons.Filled.BarChart, Modifier.weight(1f), onOpenStats)
                QuickLink("Logros", Icons.Filled.EmojiEvents, Modifier.weight(1f), onOpenAchievements)
                QuickLink("Coach", Icons.Filled.Lightbulb, Modifier.weight(1f), onOpenCoach)
            }
        }

        item {
            Text("Módulos de entrenamiento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }

        val modules = TrainingModule.values().toList().chunked(2)
        modules.forEach { pair ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { module ->
                        ModuleCard(module, Modifier.weight(1f).fillMaxHeight(), onClick = { onOpenModule(module) })
                    }
                }
            }
        }

        item {
            MlCard(Modifier.fillMaxWidth()) {
                Text("Estadísticas generales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatItem("Ejercicios", "${stats.totalExercises}")
                    StatItem("Aciertos", if (stats.totalExercises == 0) "–" else "${stats.accuracyPct}%")
                    StatItem("Tiempo", formatDuration(stats.totalTimeMs))
                }
                if (stats.totalExercises == 0) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Aún no has completado ningún ejercicio. Elige un módulo para empezar a entrenar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModuleCard(module: TrainingModule, modifier: Modifier, onClick: () -> Unit) {
    val enabled = module.available
    Surface(
        modifier = if (enabled) modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick) else modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MlBorder)
    ) {
        Column(Modifier.padding(14.dp).alpha(if (enabled) 1f else 0.6f)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(module.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(10.dp))
            Text(module.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                module.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!enabled) {
                Spacer(Modifier.height(8.dp))
                Text("Llega en la fase ${module.phase}", style = MaterialTheme.typography.labelMedium, color = MlViolet)
            } else {
                Spacer(Modifier.height(8.dp))
                Text("Toca para entrenar", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun WeekChart(days: List<DayStat>) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(days) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(700))
    }
    val maxCount = max(1, days.maxOf { it.count })
    val barColor = MaterialTheme.colorScheme.primary
    val todayColor = MlViolet
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column {
        Canvas(Modifier.fillMaxWidth().height(100.dp)) {
            val n = days.size
            val gap = 12.dp.toPx()
            val barW = (size.width - gap * (n - 1)) / n
            val radius = CornerRadius(8.dp.toPx())
            days.forEachIndexed { i, day ->
                val x = i * (barW + gap)
                drawRoundRect(trackColor, Offset(x, 0f), Size(barW, size.height), radius)
                if (day.count > 0) {
                    val h = max(8.dp.toPx(), size.height * (day.count.toFloat() / maxCount) * progress.value)
                    drawRoundRect(
                        color = if (i == n - 1) todayColor else barColor,
                        topLeft = Offset(x, size.height - h),
                        size = Size(barW, h),
                        cornerRadius = radius
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            days.forEach { day ->
                Text(
                    day.date.dayOfWeek.getDisplayName(DayTextStyle.NARROW, Locale("es", "ES")),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    return when {
        hours > 0 -> "${hours} h ${minutes} min"
        minutes > 0 -> "${minutes} min"
        else -> "${totalSeconds} s"
    }
}

@Composable
private fun QuickLink(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MlBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ChallengeRow(c: ChallengeStatus) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(c.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            if (c.done) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Completado", tint = MlSuccess)
            } else {
                Text("${c.progress}/${c.target}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { c.progress.toFloat() / c.target },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = if (c.done) MlSuccess else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Text(
            if (c.done) "Completado: +${c.reward} XP" else "Recompensa: +${c.reward} XP",
            style = MaterialTheme.typography.labelSmall,
            color = if (c.done) MlSuccess else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
