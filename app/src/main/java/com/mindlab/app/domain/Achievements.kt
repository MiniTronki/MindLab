package com.mindlab.app.domain

/**
 * Un logro se desbloquea cuando value(snapshot) >= target. Se calculan siempre a partir del historial,
 * así que se conservan mientras se conserve el progreso. Para añadir uno nuevo basta una línea en la lista.
 */
class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val value: (Snapshot) -> Int
)

object AchievementBank {
    private fun module(s: Snapshot, m: TrainingModule): Int = s.moduleCounts[m.name] ?: 0

    val all: List<Achievement> = listOf(
        Achievement("first", "Primer paso", "Completa tu primer ejercicio.", 1) { it.total },
        Achievement("ex25", "Constante", "Completa 25 ejercicios.", 25) { it.total },
        Achievement("ex100", "Entrenamiento serio", "Completa 100 ejercicios.", 100) { it.total },
        Achievement("ex500", "Mente de acero", "Completa 500 ejercicios.", 500) { it.total },
        Achievement("hit50", "Buen ojo", "Consigue 50 aciertos.", 50) { it.correct },
        Achievement("hit300", "Puntería", "Consigue 300 aciertos.", 300) { it.correct },
        Achievement("streak3", "Tres días seguidos", "Entrena 3 días seguidos.", 3) { it.bestStreak },
        Achievement("streak7", "Una semana entera", "Entrena 7 días seguidos.", 7) { it.bestStreak },
        Achievement("streak30", "Hábito de hierro", "Entrena 30 días seguidos.", 30) { it.bestStreak },
        Achievement("lvl5", "Nivel 5", "Alcanza el nivel 5.", 5) { it.level },
        Achievement("lvl10", "Nivel 10", "Alcanza el nivel 10.", 10) { it.level },
        Achievement("lvl20", "Nivel 20", "Alcanza el nivel 20.", 20) { it.level },
        Achievement("xp1000", "Mil de experiencia", "Acumula 1.000 XP.", 1000) { it.totalXp },
        Achievement("memory", "Especialista en Memoria", "Completa 20 ejercicios de Memoria.", 20) { module(it, TrainingModule.MEMORY) },
        Achievement("attention", "Especialista en Atención", "Completa 20 ejercicios de Atención.", 20) { module(it, TrainingModule.ATTENTION) },
        Achievement("logic", "Especialista en Lógica", "Completa 20 ejercicios de Lógica.", 20) { module(it, TrainingModule.LOGIC) },
        Achievement("observation", "Especialista en Observación", "Completa 20 ejercicios de Observación.", 20) { module(it, TrainingModule.OBSERVATION) },
        Achievement("case1", "Primer caso", "Resuelve tu primer caso de Deducción.", 1) { it.casesSolved },
        Achievement("caseAll", "Detective legendario", "Resuelve todos los casos de Deducción.", Snapshot.caseCount) { it.casesSolved },
        Achievement("concept1", "Curiosidad", "Completa tu primer concepto de Psicología.", 1) { it.conceptsDone },
        Achievement("conceptAll", "Psicólogo aficionado", "Completa todos los conceptos de Psicología.", Snapshot.conceptCount) { it.conceptsDone },
        Achievement("allModules", "Todoterreno", "Entrena en los seis módulos.", 6) { it.modulesTried },
        Achievement("perfect", "Sesión perfecta", "Acierta todas las rondas de una sesión.", 1) { it.perfectSessions },
        Achievement("lvl8", "Nivel de ejercicio 8", "Supera un ejercicio de nivel 8 o más.", 8) { it.maxCorrectLevel },
        Achievement("reflex", "Reflejos felinos", "Reacciona en menos de 250 ms.", 1) { s ->
            val best = s.bestReactionMs
            if (best != null && best <= 250L) 1 else 0
        },
        Achievement("daily3", "Retos al día", "Completa 3 retos diarios.", 3) { it.dailyClaims },
        Achievement("daily20", "Rutina de campeón", "Completa 20 retos diarios.", 20) { it.dailyClaims }
    )

    fun unlockedIds(snapshot: Snapshot): Set<String> =
        all.filter { it.value(snapshot) >= it.target }.map { it.id }.toSet()
}
