package com.mindlab.app.domain

import com.mindlab.app.content.CaseFile
import kotlin.math.max

/** Tipos de registro propios de los módulos que no usan sesiones de rondas. */
object CustomTypes {
    const val CASE = "DED_CASE"
    const val CONCEPT = "PSY_CONCEPT"
    /** Bonus de XP por retos diarios: suma experiencia pero no cuenta como ejercicio. */
    const val DAILY = "DAILY_BONUS"
}

class CaseOutcome(
    val correct: Boolean,
    val score: Int,
    val keyHit: Int,
    val keyTotal: Int,
    val extraMarked: Int
)

object CaseScoring {
    /**
     * Hipótesis correcta: 70 puntos. Pruebas esenciales marcadas: hasta 30 más.
     * Marcar demasiadas pruebas no esenciales (más de 3) resta puntos.
     */
    fun evaluate(case: CaseFile, chosen: Int, marked: Set<String>): CaseOutcome {
        val correct = case.hypotheses[chosen].correct
        val keyHit = case.keyEvidence.count { it in marked }
        val extra = max(0, marked.size - keyHit - 3)
        val evidencePart = max(0, keyHit * 30 / case.keyEvidence.size - extra * 3)
        val score = if (correct) 70 + evidencePart else evidencePart / 2
        return CaseOutcome(correct, score, keyHit, case.keyEvidence.size, extra)
    }

    fun difficultyLabel(difficulty: Int): String = when (difficulty) {
        1 -> "Fácil"
        2 -> "Media"
        else -> "Difícil"
    }
}
