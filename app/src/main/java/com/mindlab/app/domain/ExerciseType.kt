package com.mindlab.app.domain

import com.mindlab.app.data.Difficulty
import com.mindlab.app.data.ExerciseResult
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Cada tipo de ejercicio jugable. Para añadir uno nuevo: una entrada aquí + su pantalla en GameHost. */
enum class ExerciseType(
    val module: TrainingModule,
    val title: String,
    val description: String,
    val rounds: Int = 5,
    val maxLevel: Int = 10
) {
    MEM_VISUAL(TrainingModule.MEMORY, "Memoria visual", "Memoriza figuras de colores y reconócelas entre otras."),
    MEM_NUMBERS(TrainingModule.MEMORY, "Memoria numérica", "Recuerda series de dígitos cada vez más largas."),
    MEM_SEQUENCE(TrainingModule.MEMORY, "Secuencias", "Repite en el mismo orden la secuencia de luces."),
    MEM_SPATIAL(TrainingModule.MEMORY, "Memoria espacial", "Recuerda qué casillas se iluminaron."),
    MEM_PATTERNS(TrainingModule.MEMORY, "Reconocimiento de patrones", "Elige entre varios el patrón que acabas de ver."),
    MEM_WORDS(TrainingModule.MEMORY, "Memorización de palabras", "Aprende una lista de palabras y reconócelas después."),

    ATT_CONCENTRATION(TrainingModule.ATTENTION, "Concentración", "Toca los números en orden lo más rápido posible."),
    ATT_IDENTIFY(TrainingModule.ATTENTION, "Identificación de elementos", "Cuenta cuántos elementos objetivo hay entre muchos."),
    ATT_CHANGE(TrainingModule.ATTENTION, "Reconocimiento de cambios", "Detecta qué ha cambiado entre dos escenas."),
    ATT_SELECTIVE(TrainingModule.ATTENTION, "Atención selectiva", "Indica el color de la tinta e ignora lo que dice la palabra."),
    ATT_REACTION(TrainingModule.ATTENTION, "Tiempo de reacción", "Toca en cuanto la pantalla cambie de color.", rounds = 6, maxLevel = 8),
    ATT_SEARCH(TrainingModule.ATTENTION, "Búsqueda visual", "Encuentra el símbolo objetivo entre los distractores."),

    LOG_SERIES(TrainingModule.LOGIC, "Series numéricas", "Descubre la regla y continúa la serie."),
    LOG_PATTERNS(TrainingModule.LOGIC, "Patrones lógicos", "Encuentra la figura que continúa el patrón."),
    LOG_MATH(TrainingModule.LOGIC, "Problemas matemáticos", "Cálculo mental, porcentajes y problemas con enunciado."),
    LOG_RIDDLES(TrainingModule.LOGIC, "Acertijos", "Adivinanzas y trampas del lenguaje, con explicación."),
    LOG_REASONING(TrainingModule.LOGIC, "Problemas de razonamiento", "Silogismos, mentirosos y problemas clásicos."),
    LOG_LATERAL(TrainingModule.LOGIC, "Pensamiento lateral", "Situaciones extrañas con una explicación ingeniosa."),
    LOG_DEDUCTION(TrainingModule.LOGIC, "Deducciones lógicas", "Ordena a las personas a partir de las pistas."),

    OBS_SCENE(TrainingModule.OBSERVATION, "Recuerda la escena", "Observa una escena y responde preguntas sobre ella."),
    OBS_DIFFERENCES(TrainingModule.OBSERVATION, "Encuentra las diferencias", "Compara dos escenas y marca lo que ha cambiado."),
    OBS_MOVED(TrainingModule.OBSERVATION, "Objetos que se movieron", "Recuerda dónde estaba cada objeto."),
    OBS_MISSING(TrainingModule.OBSERVATION, "¿Qué falta?", "Descubre qué objeto ha desaparecido de la escena.");

    companion object {
        fun fromId(id: String): ExerciseType? = values().firstOrNull { it.name == id }
    }
}

/** Dificultad adaptativa y XP, comunes a todos los ejercicios. */
object Adaptive {
    fun startLevel(last: ExerciseResult?, type: ExerciseType, preference: Difficulty): Int {
        if (last == null) {
            val base = when (preference) {
                Difficulty.EASY -> 1
                Difficulty.NORMAL -> 2
                Difficulty.HARD -> 4
            }
            return base.coerceIn(1, type.maxLevel)
        }
        return next(last.difficulty, last.correct, type.maxLevel)
    }

    fun next(level: Int, correct: Boolean, maxLevel: Int): Int =
        if (correct) min(maxLevel, level + 1) else max(1, level - 1)

    fun xp(level: Int, score: Int): Int = max(1, ((8 + 4 * level) * score / 100f).roundToInt())
}
