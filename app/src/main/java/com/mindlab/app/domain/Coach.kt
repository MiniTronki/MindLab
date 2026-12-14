package com.mindlab.app.domain

import com.mindlab.app.content.CaseBank
import com.mindlab.app.content.ConceptBank
import com.mindlab.app.data.ExerciseResult
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class Recommendation(val title: String, val reason: String, val route: String)

class CoachReport(
    val hasData: Boolean,
    val summary: List<String>,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val recommendations: List<Recommendation>,
    val errorInsights: List<String>
)

/**
 * Entrenador local basado en reglas y estadísticas. No es una IA generativa: aplica criterios fijos
 * (precisión, tiempos, niveles, días sin practicar) sobre tu historial, que no sale de tu teléfono.
 */
object Coach {
    private class TypeStats(val type: ExerciseType, val items: List<ExerciseResult>) {
        val attempts: Int get() = items.size
        val accuracy: Int get() = if (items.isEmpty()) 0 else items.count { it.correct } * 100 / items.size
        val bestLevel: Int get() = items.filter { it.correct }.maxOfOrNull { it.difficulty } ?: 0
    }

    private val thinkingTypes = setOf(
        ExerciseType.LOG_SERIES, ExerciseType.LOG_MATH, ExerciseType.LOG_RIDDLES, ExerciseType.LOG_REASONING,
        ExerciseType.LOG_LATERAL, ExerciseType.LOG_DEDUCTION, ExerciseType.LOG_PATTERNS, ExerciseType.ATT_SEARCH
    )

    private fun seconds(ms: Double): String =
        (Math.round(ms / 100.0) / 10.0).toString().replace('.', ',')

    fun build(results: List<ExerciseResult>, today: LocalDate = LocalDate.now()): CoachReport {
        val real = Analytics.real(results)
        if (real.isEmpty()) return starterReport()

        // ---------------- Resumen semanal
        val summary = mutableListOf<String>()
        val thisWeek = Analytics.week(real, today, 0)
        val prevWeek = Analytics.week(real, today, 1)
        if (thisWeek.count == 0) {
            summary.add("Esta semana todavía no has entrenado.")
        } else {
            summary.add(
                "Esta semana: ${thisWeek.count} ejercicios, ${thisWeek.accuracy} % de aciertos y " +
                    "${Analytics.formatDuration(thisWeek.timeMs)} de entrenamiento."
            )
            if (prevWeek.count > 0) {
                val dCount = thisWeek.count - prevWeek.count
                val dAcc = thisWeek.accuracy - prevWeek.accuracy
                val countText = if (dCount >= 0) "+$dCount ejercicios" else "$dCount ejercicios"
                val accText = if (dAcc >= 0) "+$dAcc puntos" else "$dAcc puntos"
                summary.add("Frente a la semana anterior: $countText y $accText de precisión.")
            }
        }
        val streak = Analytics.currentStreak(real, today)
        summary.add(if (streak > 0) "Racha actual: $streak día(s) seguidos." else "Hoy puedes empezar una nueva racha.")

        // ---------------- Fortalezas y debilidades por ejercicio
        val stats = ExerciseType.values().map { t -> TypeStats(t, real.filter { it.exerciseType == t.name }) }
        val played = stats.filter { it.attempts >= 5 }
        val strong = played.filter { it.accuracy >= 70 }.sortedByDescending { it.accuracy }.take(2)
        val weak = played.filter { it.accuracy < 60 }.sortedBy { it.accuracy }.take(3)
        val strengths = strong.map { "${it.type.title}: ${it.accuracy} % de aciertos y mejor nivel ${it.bestLevel}." }
        val weaknesses = weak.map { "${it.type.title}: ${it.accuracy} % de aciertos en ${it.attempts} intentos." }

        // ---------------- Recomendaciones
        val recs = mutableListOf<Recommendation>()
        fun add(r: Recommendation) {
            if (recs.none { it.route == r.route }) recs.add(r)
        }
        weak.take(2).forEach {
            add(
                Recommendation(
                    "Refuerza: ${it.type.title}",
                    "Tu precisión es del ${it.accuracy} % en ${it.attempts} intentos. Repítelo y fíjate en las explicaciones.",
                    "play/${it.type.name}"
                )
            )
        }
        TrainingModule.values().forEach { module ->
            val last = real.filter { it.module == module.name }.maxOfOrNull { it.timestamp }
            if (last == null) {
                add(Recommendation("Prueba ${module.title}", "Aún no has entrenado este módulo.", "module/${module.name}"))
            } else {
                val days = ChronoUnit.DAYS.between(Analytics.dateOf(real.first { it.timestamp == last && it.module == module.name }), today)
                if (days >= 5) {
                    add(Recommendation("Retoma ${module.title}", "No lo entrenas desde hace $days días.", "module/${module.name}"))
                }
            }
        }
        val solvedCases = real.filter { it.exerciseType == CustomTypes.CASE && it.correct }.map { it.exerciseId }.toSet()
        val nextCase = CaseBank.cases.withIndex().firstOrNull { (i, c) ->
            c.id !in solvedCases && solvedCases.size >= CaseBank.requiredSolved(i)
        }
        if (nextCase != null) {
            add(
                Recommendation(
                    "Caso ${nextCase.index + 1}: ${nextCase.value.title}",
                    "Es el siguiente caso de Deducción disponible.",
                    "case/${nextCase.value.id}"
                )
            )
        }
        val doneConcepts = real.filter { it.exerciseType == CustomTypes.CONCEPT && it.correct }.map { it.exerciseId }.toSet()
        ConceptBank.concepts.firstOrNull { it.id !in doneConcepts }?.let {
            add(Recommendation("Concepto: ${it.title}", "Te falta completar este concepto de Psicología.", "concept/${it.id}"))
        }
        played.filter { it.accuracy >= 85 && it.attempts >= 8 && it.bestLevel < it.type.maxLevel }
            .sortedByDescending { it.accuracy }.take(1).forEach {
                add(
                    Recommendation(
                        "Sube de reto en ${it.type.title}",
                        "Aciertas el ${it.accuracy} %: estás dominando este ejercicio.",
                        "play/${it.type.name}"
                    )
                )
            }

        // ---------------- Análisis de errores
        val insights = mutableListOf<String>()
        val early = real.count { it.exerciseType == ExerciseType.ATT_REACTION.name && !it.correct && it.durationMs == 0L }
        if (early >= 2) {
            insights.add("Te has anticipado $early veces en Tiempo de reacción. Espera a ver el verde antes de tocar: un fallo por anticipación vale 0.")
        }
        stats.filter { it.type in thinkingTypes && it.attempts >= 6 }.forEach { ts ->
            val wrong = ts.items.filter { !it.correct }
            val right = ts.items.filter { it.correct }
            if (wrong.size >= 3 && right.size >= 3) {
                val avgWrong = wrong.map { it.durationMs }.average()
                val avgRight = right.map { it.durationMs }.average()
                if (avgWrong < avgRight * 0.7) {
                    insights.add(
                        "En ${ts.type.title} fallas más cuando respondes muy rápido (${seconds(avgWrong)} s frente a ${seconds(avgRight)} s cuando aciertas). Léelo con calma antes de decidir."
                    )
                }
            }
        }
        stats.filter { it.attempts >= 6 }.forEach { ts ->
            val ceiling = ts.items.groupBy { it.difficulty }
                .filter { entry -> entry.value.size >= 3 && entry.value.count { it.correct } * 100 / entry.value.size < 50 }
                .keys.minOrNull()
            if (ceiling != null) {
                insights.add("En ${ts.type.title} empiezas a fallar a partir del nivel $ceiling: ese es tu techo actual. Consolida los niveles anteriores.")
            }
        }
        val wrongCases = real.filter { it.exerciseType == CustomTypes.CASE && !it.correct }
        if (wrongCases.size >= 2 && wrongCases.map { it.score }.average() <= 15) {
            insights.add("En los casos que fallas marcas pocas pruebas clave. Antes de concluir, revisa testimonios, cronología y pruebas, y busca contradicciones.")
        }
        val weakConcepts = real.filter { it.exerciseType == CustomTypes.CONCEPT && !it.correct }
            .map { it.exerciseId }.distinct().mapNotNull { ConceptBank.byId(it)?.title }
        if (weakConcepts.isNotEmpty()) {
            insights.add("Repasa estos conceptos de Psicología: ${weakConcepts.joinToString(", ")}.")
        }
        if (insights.isEmpty()) {
            insights.add("Aún no hay suficientes datos para detectar patrones de error. Sigue entrenando y vuelve en unos días.")
        }

        return CoachReport(true, summary, strengths, weaknesses, recs.take(4), insights)
    }

    private fun starterReport(): CoachReport = CoachReport(
        hasData = false,
        summary = listOf("Todavía no hay datos: completa unos cuantos ejercicios y el Coach analizará tu rendimiento."),
        strengths = emptyList(),
        weaknesses = emptyList(),
        recommendations = listOf(
            Recommendation("Memoria visual", "Un buen primer ejercicio para calentar.", "play/${ExerciseType.MEM_VISUAL.name}"),
            Recommendation("Series numéricas", "Empieza con lógica sencilla y con explicaciones.", "play/${ExerciseType.LOG_SERIES.name}"),
            Recommendation("Recuerda la escena", "Entrena la observación con escenas dibujadas.", "play/${ExerciseType.OBS_SCENE.name}"),
            Recommendation("Caso 1: ${CaseBank.cases.first().title}", "Tu primera investigación.", "case/${CaseBank.cases.first().id}")
        ),
        errorInsights = emptyList()
    )
}
