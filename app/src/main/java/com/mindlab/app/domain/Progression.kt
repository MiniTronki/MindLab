package com.mindlab.app.domain

data class Rank(val name: String, val minLevel: Int, val tagline: String)

data class LevelInfo(
    val level: Int,
    val totalXp: Int,
    val xpIntoLevel: Int,
    val xpSpan: Int,
    val progress: Float,
    val rank: Rank
)

object Progression {
    val ranks = listOf(
        Rank("Mente Curiosa", 1, "Todo gran detective empieza haciéndose preguntas."),
        Rank("Aprendiz de Observación", 3, "Empiezas a ver lo que otros pasan por alto."),
        Rank("Analista Junior", 6, "Conectas datos sueltos en patrones."),
        Rank("Detective Cognitivo", 10, "Tu atención y tu memoria ya trabajan en equipo."),
        Rank("Inspector Mental", 15, "Descartas hipótesis con método."),
        Rank("Estratega Forense", 20, "Reconstruyes los hechos desde los detalles."),
        Rank("Maestro Deductor", 30, "Pocas pistas bastan para llegar a la conclusión."),
        Rank("Arquitecto de la Mente", 45, "Dominas el entrenamiento mental completo.")
    )

    /** XP total necesaria para alcanzar un nivel. Nivel 1 = 0, nivel 2 = 100, nivel 3 = 300... */
    fun xpForLevel(level: Int): Int = 50 * level * (level - 1)

    fun levelForXp(xp: Int): Int {
        var level = 1
        while (xp >= xpForLevel(level + 1)) level++
        return level
    }

    fun rankForLevel(level: Int): Rank = ranks.last { level >= it.minLevel }

    fun info(totalXp: Int): LevelInfo {
        val xp = totalXp.coerceAtLeast(0)
        val level = levelForXp(xp)
        val start = xpForLevel(level)
        val span = xpForLevel(level + 1) - start
        val into = xp - start
        return LevelInfo(
            level = level,
            totalXp = xp,
            xpIntoLevel = into,
            xpSpan = span,
            progress = into.toFloat() / span.toFloat(),
            rank = rankForLevel(level)
        )
    }
}
