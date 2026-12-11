package com.mindlab.app.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Los seis módulos. [available] pasa a true cuando el módulo está completo y jugable;
 * [phase] indica en qué fase de desarrollo se entrega.
 */
enum class TrainingModule(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val phase: Int,
    val available: Boolean
) {
    OBSERVATION(
        "Observación",
        "Detalles, diferencias y escenas que cambian.",
        Icons.Filled.Visibility, phase = 3, available = false
    ),
    DEDUCTION(
        "Deducción",
        "Casos de investigación con pruebas y testimonios.",
        Icons.Filled.Search, phase = 4, available = false
    ),
    PSYCHOLOGY(
        "Psicología",
        "Sesgos, percepción y memoria, con actividades.",
        Icons.Filled.Psychology, phase = 4, available = false
    ),
    MEMORY(
        "Memoria",
        "Números, secuencias, espacios y palabras.",
        Icons.Filled.Memory, phase = 2, available = false
    ),
    LOGIC(
        "Lógica",
        "Acertijos, series y razonamiento.",
        Icons.Filled.Extension, phase = 3, available = false
    ),
    ATTENTION(
        "Atención",
        "Concentración, reacción y búsqueda visual.",
        Icons.Filled.CenterFocusStrong, phase = 2, available = false
    )
}
