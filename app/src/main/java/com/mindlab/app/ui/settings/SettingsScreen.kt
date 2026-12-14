package com.mindlab.app.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindlab.app.data.Difficulty
import com.mindlab.app.data.ThemeMode
import com.mindlab.app.ui.common.MlCard
import com.mindlab.app.ui.common.SubScreen
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit,
    vm: SettingsViewModel = viewModel()
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var confirmReset by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            vm.setReminder(true)
        } else {
            scope.launch { snackbar.showSnackbar("Sin permiso de notificaciones no se puede activar el recordatorio") }
        }
    }

    fun toggleReminder(enabled: Boolean) {
        if (!enabled) {
            vm.setReminder(false)
            return
        }
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.setReminder(true)
    }

    SubScreen(
        title = "Ajustes",
        onBack = onBack,
        snackbarHost = { SnackbarHost(snackbar) }
    ) {
        SectionLabel("Experiencia")
        MlCard(Modifier.fillMaxWidth()) {
            SwitchRow(
                title = "Sonidos",
                subtitle = "Avisos de acierto y error en los ejercicios",
                checked = settings.sound,
                onChecked = vm::setSound
            )
            SwitchRow(
                title = "Vibración",
                subtitle = "Respuesta táctil al responder",
                checked = settings.vibration,
                onChecked = vm::setVibration
            )
            Spacer(Modifier.height(8.dp))
            Text("Dificultad preferida", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Nivel con el que empiezas cada ejercicio la primera vez; después se adapta a tu rendimiento",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Difficulty.values().forEach { option ->
                    if (option == settings.difficulty) {
                        Button(onClick = { vm.setDifficulty(option) }, modifier = Modifier.weight(1f)) {
                            Text(option.label)
                        }
                    } else {
                        OutlinedButton(onClick = { vm.setDifficulty(option) }, modifier = Modifier.weight(1f)) {
                            Text(option.label)
                        }
                    }
                }
            }
        }

        SectionLabel("Apariencia")
        MlCard(Modifier.fillMaxWidth()) {
            Text("Tema", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Oscuro por defecto; también puedes usar el claro o seguir el del sistema",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.values().forEach { option ->
                    if (option == settings.theme) {
                        Button(onClick = { vm.setTheme(option) }, modifier = Modifier.weight(1f)) { Text(option.label) }
                    } else {
                        OutlinedButton(onClick = { vm.setTheme(option) }, modifier = Modifier.weight(1f)) { Text(option.label) }
                    }
                }
            }
        }

        SectionLabel("Notificaciones")
        MlCard(Modifier.fillMaxWidth()) {
            SwitchRow(
                title = "Recordatorio diario",
                subtitle = "Un aviso a la hora que elijas, solo si ese día aún no has entrenado",
                checked = settings.reminderEnabled,
                onChecked = { toggleReminder(it) }
            )
            if (settings.reminderEnabled) {
                Spacer(Modifier.height(8.dp))
                Text("Hora del aviso", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(9, 13, 18, 21).forEach { hour ->
                        val label = "$hour:00"
                        if (hour == settings.reminderHour) {
                            Button(onClick = { vm.setReminderHour(hour) }, modifier = Modifier.weight(1f)) { Text(label) }
                        } else {
                            OutlinedButton(onClick = { vm.setReminderHour(hour) }, modifier = Modifier.weight(1f)) { Text(label) }
                        }
                    }
                }
            }
        }

        SectionLabel("Información")
        MlCard(Modifier.fillMaxWidth()) {
            LinkRow("Política de privacidad", onOpenPrivacy)
            LinkRow("Acerca de MindLab", onOpenAbout)
        }

        SectionLabel("Datos")
        MlCard(Modifier.fillMaxWidth()) {
            Text("Reiniciar progreso", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Borra el historial de ejercicios, la experiencia, el nivel y la racha. Los ajustes se mantienen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { confirmReset = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Reiniciar progreso")
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("¿Reiniciar el progreso?") },
            text = { Text("Se borrará todo tu historial, tu nivel y tu experiencia. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    vm.resetProgress {
                        scope.launch { snackbar.showSnackbar("Progreso reiniciado") }
                    }
                }) { Text("Reiniciar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp, start = 4.dp),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun LinkRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    SubScreen(title = "Política de privacidad", onBack = onBack) {
        PolicyParagraph(
            "Qué datos guarda MindLab",
            "Solo tu progreso en la aplicación: resultados de ejercicios, experiencia, nivel, racha y tus ajustes (sonido, vibración y dificultad). Todo se guarda únicamente en la memoria de tu teléfono."
        )
        PolicyParagraph(
            "Qué datos no recoge",
            "MindLab no te pide nombre, correo, teléfono, ubicación ni ninguna cuenta. No incluye publicidad, analíticas ni rastreadores."
        )
        PolicyParagraph(
            "Conexión a Internet",
            "La aplicación no solicita el permiso de Internet, por lo que no puede enviar tus datos a ningún servidor. Funciona completamente sin conexión."
        )
        PolicyParagraph(
            "Notificaciones",
            "El recordatorio diario es opcional y se programa en tu propio teléfono. No usa servidores ni envía información a ningún sitio."
        )
        PolicyParagraph(
            "Copias de seguridad de Android",
            "Si tienes activada la copia de seguridad de Android en tu cuenta de Google, el sistema puede incluir los datos de MindLab en ella. Es una función de Android que MindLab no controla; puedes desactivarla en los ajustes de tu teléfono."
        )
        PolicyParagraph(
            "Cómo borrar tus datos",
            "En Ajustes > Reiniciar progreso se borra todo el historial. Al desinstalar la aplicación se elimina todo lo que guarda en tu teléfono."
        )
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "-"
    } catch (e: Exception) {
        "-"
    }
    SubScreen(title = "Acerca de MindLab", onBack = onBack) {
        PolicyParagraph(
            "MindLab",
            "Plataforma gratuita de entrenamiento mental: observación, deducción, psicología, memoria, lógica y atención. Sin anuncios, sin suscripciones y sin conexión obligatoria."
        )
        PolicyParagraph("Versión", version)
        PolicyParagraph(
            "Tecnología",
            "Hecha con Kotlin y Jetpack Compose. Usa las bibliotecas de código abierto Room y DataStore de AndroidX (licencia Apache 2.0)."
        )
    }
}

@Composable
private fun PolicyParagraph(title: String, body: String) {
    Column(Modifier.padding(vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
