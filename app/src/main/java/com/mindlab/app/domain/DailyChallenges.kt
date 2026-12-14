package com.mindlab.app.domain

import com.mindlab.app.data.ExerciseResult
import java.time.LocalDate
import kotlin.random.Random

class ChallengeStatus(
    val id: String,
    val title: String,
    val target: Int,
    val progress: Int,
    val reward: Int,
    val claimed: Boolean
) {
    val done: Boolean get() = progress >= target
}

/**
 * Tres retos al día, generados de forma determinista a partir de la fecha (sin conexión).
 * El progreso se calcula con los resultados de hoy; al completar un reto se registra su bonus de XP una sola vez.
 */
object DailyChallenges {
    const val REWARD_XP = 20

    private class Spec(val key: String, val title: String, val target: Int, val measure: (List<ExerciseResult>) -> Int)

    private val sessionModules = listOf(
        TrainingModule.MEMORY, TrainingModule.ATTENTION, TrainingModule.LOGIC, TrainingModule.OBSERVATION
    )

    private fun specs(date: LocalDate): List<Spec> {
        val rnd = Random(date.toEpochDay())
        val module = sessionModules[rnd.nextInt(sessionModules.size)]
        val moduleTarget = rnd.nextInt(3, 6)
        val hits = rnd.nextInt(6, 13)
        val xp = rnd.nextInt(6, 12) * 10
        val modules = rnd.nextInt(2, 4)
        val all = listOf(
            Spec("mod", "Completa $moduleTarget ejercicios de ${module.title}", moduleTarget) { rs ->
                rs.count { it.module == module.name }
            },
            Spec("case", "Resuelve correctamente un caso de Deducción", 1) { rs ->
                rs.count { it.exerciseType == CustomTypes.CASE && it.correct }
            },
            Spec("concept", "Completa un concepto de Psicología", 1) { rs ->
                rs.count { it.exerciseType == CustomTypes.CONCEPT && it.correct }
            },
            Spec("hits", "Consigue $hits aciertos", hits) { rs -> rs.count { it.correct } },
            Spec("xp", "Gana $xp XP con ejercicios", xp) { rs -> rs.sumOf { it.xpEarned } },
            Spec("mods", "Entrena en $modules módulos distintos", modules) { rs -> rs.map { it.module }.distinct().size }
        )
        return all.shuffled(rnd).take(3)
    }

    fun status(date: LocalDate, results: List<ExerciseResult>): List<ChallengeStatus> {
        val today = results.filter { it.exerciseType != CustomTypes.DAILY && Analytics.dateOf(it) == date }
        return specs(date).map { spec ->
            val id = "$date-${spec.key}"
            val claimed = results.any { it.exerciseType == CustomTypes.DAILY && it.exerciseId == id }
            ChallengeStatus(id, spec.title, spec.target, minOf(spec.measure(today), spec.target), REWARD_XP, claimed)
        }
    }

    fun bonusResult(challenge: ChallengeStatus): ExerciseResult = ExerciseResult(
        module = "DAILY",
        exerciseType = CustomTypes.DAILY,
        exerciseId = challenge.id,
        difficulty = 1,
        correct = true,
        score = 100,
        durationMs = 0L,
        xpEarned = challenge.reward,
        timestamp = System.currentTimeMillis()
    )
}
