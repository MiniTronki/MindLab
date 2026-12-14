package com.mindlab.app.data

import com.mindlab.app.domain.CustomTypes
import com.mindlab.app.domain.LevelInfo
import com.mindlab.app.domain.Progression
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DayStat(val date: LocalDate, val count: Int, val xp: Int)

data class HomeStats(
    val level: LevelInfo,
    val streak: Int,
    val totalExercises: Int,
    val correctCount: Int,
    val accuracyPct: Int,
    val totalTimeMs: Long,
    val todayCount: Int,
    val todayXp: Int,
    val last7: List<DayStat>
)

class ProgressRepository(private val dao: ResultDao) {

    val homeStats: Flow<HomeStats> = dao.observeAll().map { compute(it) }

    val results: Flow<List<ExerciseResult>> = dao.observeAll()

    suspend fun record(result: ExerciseResult) = dao.insert(result)

    suspend fun lastFor(type: String): ExerciseResult? = dao.lastForType(type)

    suspend fun bestLevel(type: String): Int? = dao.bestLevel(type)

    suspend fun seenIds(type: String): List<String> = dao.exerciseIds(type)

    suspend fun resetAll() = dao.deleteAll()

    /** Los bonus de retos diarios suman XP pero no cuentan como ejercicios. */
    private fun compute(results: List<ExerciseResult>): HomeStats {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        fun dateOf(r: ExerciseResult): LocalDate =
            Instant.ofEpochMilli(r.timestamp).atZone(zone).toLocalDate()

        val real = results.filter { it.exerciseType != CustomTypes.DAILY }
        val byDay = real.groupBy { dateOf(it) }
        val xpByDay = results.groupBy { dateOf(it) }.mapValues { entry -> entry.value.sumOf { it.xpEarned } }

        var streak = 0
        var cursor = if (byDay.containsKey(today)) today else today.minusDays(1)
        while (byDay.containsKey(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }

        val last7 = (6 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            DayStat(day, byDay[day].orEmpty().size, xpByDay[day] ?: 0)
        }

        val total = real.size
        val correct = real.count { it.correct }
        val todayStat = last7.last()

        return HomeStats(
            level = Progression.info(results.sumOf { it.xpEarned }),
            streak = streak,
            totalExercises = total,
            correctCount = correct,
            accuracyPct = if (total == 0) 0 else Math.round(correct * 100f / total),
            totalTimeMs = real.sumOf { it.durationMs },
            todayCount = todayStat.count,
            todayXp = todayStat.xp,
            last7 = last7
        )
    }
}
