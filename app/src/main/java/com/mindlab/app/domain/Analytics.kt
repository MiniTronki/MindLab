package com.mindlab.app.domain

import com.mindlab.app.content.CaseBank
import com.mindlab.app.content.ConceptBank
import com.mindlab.app.data.ExerciseResult
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Cálculos comunes sobre el historial. Todo se deriva de los resultados guardados. */
object Analytics {
    fun dateOf(r: ExerciseResult): LocalDate =
        Instant.ofEpochMilli(r.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()

    /** Resultados reales de ejercicios (sin los bonus de retos). */
    fun real(results: List<ExerciseResult>): List<ExerciseResult> =
        results.filter { it.exerciseType != CustomTypes.DAILY }

    fun currentStreak(real: List<ExerciseResult>, today: LocalDate = LocalDate.now()): Int {
        val days = real.map { dateOf(it) }.toSet()
        var cursor = if (days.contains(today)) today else today.minusDays(1)
        var streak = 0
        while (days.contains(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun bestStreak(real: List<ExerciseResult>): Int {
        val days = real.map { dateOf(it) }.toSortedSet().toList()
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (day in days) {
            run = if (previous != null && previous.plusDays(1) == day) run + 1 else 1
            if (run > best) best = run
            previous = day
        }
        return best
    }

    class Session(val type: String, val module: String, val items: List<ExerciseResult>) {
        val total: Int get() = items.size
        val correct: Int get() = items.count { it.correct }
        val accuracy: Int get() = if (total == 0) 0 else correct * 100 / total
        val start: Long get() = items.first().timestamp
    }

    /** Agrupa rondas consecutivas del mismo ejercicio (hueco máximo de 20 minutos) en sesiones. */
    fun sessions(real: List<ExerciseResult>): List<Session> {
        val sorted = real.sortedBy { it.timestamp }
        val groups = mutableListOf<MutableList<ExerciseResult>>()
        for (r in sorted) {
            val current = groups.lastOrNull()
            val standalone = r.exerciseType == CustomTypes.CASE || r.exerciseType == CustomTypes.CONCEPT
            val joins = current != null && !standalone &&
                current.last().exerciseType == r.exerciseType &&
                r.timestamp - current.last().timestamp <= 20 * 60 * 1000L
            if (joins) current!!.add(r) else groups.add(mutableListOf(r))
        }
        return groups.map { Session(it.first().exerciseType, it.first().module, it) }
    }

    class WeekStats(val count: Int, val correct: Int, val timeMs: Long) {
        val accuracy: Int get() = if (count == 0) 0 else correct * 100 / count
    }

    /** Estadísticas de una semana móvil: weeksAgo = 0 son los últimos 7 días (incluido hoy). */
    fun week(real: List<ExerciseResult>, today: LocalDate, weeksAgo: Int): WeekStats {
        val end = today.minusDays(7L * weeksAgo)
        val start = end.minusDays(6)
        val items = real.filter {
            val d = dateOf(it)
            !d.isBefore(start) && !d.isAfter(end)
        }
        return WeekStats(items.size, items.count { it.correct }, items.sumOf { it.durationMs })
    }

    fun formatDuration(ms: Long): String {
        val totalSeconds = ms / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        return when {
            hours > 0 -> "$hours h $minutes min"
            minutes > 0 -> "$minutes min"
            else -> "$totalSeconds s"
        }
    }
}

/** Resumen de todo el historial, usado por logros, estadísticas y el Coach. */
class Snapshot(results: List<ExerciseResult>) {
    val real: List<ExerciseResult> = Analytics.real(results)
    val dailyClaims: Int = results.count { it.exerciseType == CustomTypes.DAILY }
    val totalXp: Int = results.sumOf { it.xpEarned }
    val level: Int = Progression.levelForXp(totalXp)
    val total: Int = real.size
    val correct: Int = real.count { it.correct }
    val currentStreak: Int = Analytics.currentStreak(real)
    val bestStreak: Int = Analytics.bestStreak(real)
    val moduleCounts: Map<String, Int> = real.groupingBy { it.module }.eachCount()
    val casesSolved: Int = real.filter { it.exerciseType == CustomTypes.CASE && it.correct }.map { it.exerciseId }.distinct().size
    val conceptsDone: Int = real.filter { it.exerciseType == CustomTypes.CONCEPT && it.correct }.map { it.exerciseId }.distinct().size
    val modulesTried: Int = moduleCounts.size
    val maxCorrectLevel: Int = real
        .filter { it.correct && ExerciseType.fromId(it.exerciseType) != null }
        .maxOfOrNull { it.difficulty } ?: 0
    val bestReactionMs: Long? = real
        .filter { it.exerciseType == ExerciseType.ATT_REACTION.name && it.correct && it.durationMs > 0 }
        .minOfOrNull { it.durationMs }
    val perfectSessions: Int = Analytics.sessions(real).count { s ->
        val type = ExerciseType.fromId(s.type)
        type != null && s.total >= type.rounds && s.correct == s.total
    }

    companion object {
        val caseCount: Int get() = CaseBank.cases.size
        val conceptCount: Int get() = ConceptBank.concepts.size
    }
}
