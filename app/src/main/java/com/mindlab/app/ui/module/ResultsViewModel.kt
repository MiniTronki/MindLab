package com.mindlab.app.ui.module

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindlab.app.MindLabApp
import com.mindlab.app.content.CaseFile
import com.mindlab.app.content.Concept
import com.mindlab.app.data.ExerciseResult
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.domain.CaseOutcome
import com.mindlab.app.domain.CustomTypes
import com.mindlab.app.domain.TrainingModule
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResultsViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as MindLabApp).container

    val results: StateFlow<List<ExerciseResult>> = container.repository.results
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedback: FeedbackManager get() = container.feedback

    private fun save(result: ExerciseResult) {
        container.appScope.launch { container.repository.record(result) }
    }

    /** Guarda el resultado de un caso. La XP completa solo se da la primera vez que se resuelve bien. */
    fun recordCase(case: CaseFile, outcome: CaseOutcome, durationMs: Long): Int {
        val alreadySolved = results.value.any {
            it.exerciseType == CustomTypes.CASE && it.exerciseId == case.id && it.correct
        }
        val xp = when {
            outcome.correct && !alreadySolved -> 15 + 10 * case.difficulty + outcome.score / 10
            outcome.correct -> 1
            else -> 3
        }
        save(
            ExerciseResult(
                module = TrainingModule.DEDUCTION.name,
                exerciseType = CustomTypes.CASE,
                exerciseId = case.id,
                difficulty = case.difficulty,
                correct = outcome.correct,
                score = outcome.score,
                durationMs = durationMs,
                xpEarned = xp,
                timestamp = System.currentTimeMillis()
            )
        )
        return xp
    }

    /** Guarda la actividad de un concepto. XP completa solo la primera vez que se supera. */
    fun recordConcept(concept: Concept, score: Int, durationMs: Long): Int {
        val correct = score >= 60
        val alreadyDone = results.value.any {
            it.exerciseType == CustomTypes.CONCEPT && it.exerciseId == concept.id && it.correct
        }
        val xp = when {
            correct && !alreadyDone -> 15 + score / 10
            correct -> 1
            else -> 3
        }
        save(
            ExerciseResult(
                module = TrainingModule.PSYCHOLOGY.name,
                exerciseType = CustomTypes.CONCEPT,
                exerciseId = concept.id,
                difficulty = 1,
                correct = correct,
                score = score,
                durationMs = durationMs,
                xpEarned = xp,
                timestamp = System.currentTimeMillis()
            )
        )
        return xp
    }
}
