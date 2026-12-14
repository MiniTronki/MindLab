package com.mindlab.app.ui.achievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.domain.AchievementBank
import com.mindlab.app.domain.Snapshot
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen
import com.mindlab.app.ui.module.ResultsViewModel
import com.mindlab.app.ui.theme.MlSuccess
import com.mindlab.app.ui.theme.MlViolet

@Composable
fun AchievementsScreen(onBack: () -> Unit, vm: ResultsViewModel = viewModel()) {
    val results by vm.results.collectAsStateWithLifecycle()
    val snapshot = remember(results) { Snapshot(results) }
    val unlocked = remember(snapshot) { AchievementBank.unlockedIds(snapshot) }
    val ordered = remember(unlocked) { AchievementBank.all.sortedByDescending { it.id in unlocked } }

    SubScreen(title = "Logros", onBack = onBack) {
        Text(
            "${unlocked.size} de ${AchievementBank.all.size} desbloqueados",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { unlocked.size.toFloat() / AchievementBank.all.size },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = MlViolet,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        ordered.forEach { a ->
            val done = a.id in unlocked
            val value = a.value(snapshot).coerceAtMost(a.target)
            MlCard(Modifier.fillMaxWidth().alpha(if (done) 1f else 0.75f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (done) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (done) MlViolet else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            a.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!done && a.target > 1) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { value.toFloat() / a.target },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                "$value / ${a.target}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (done) {
                            Text("Conseguido", style = MaterialTheme.typography.labelSmall, color = MlSuccess)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
