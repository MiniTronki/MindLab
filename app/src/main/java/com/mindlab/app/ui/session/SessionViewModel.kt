package com.mindlab.app.ui.session

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindlab.app.MindLabApp
import com.mindlab.app.data.ExerciseResult
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.domain.Adaptive
import com.mindlab.app.domain.ExerciseType
import com.mindlab.app.ui.games.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.max

data class SessionState(
    val loading: Boolean = true,
    val type: ExerciseType? = null,
    val round: Int = 0,
    val level: Int = 1,
    val correctCount: Int = 0,
    val scoreSum: Int = 0,
    val xpEarned: Int = 0,
    val maxCorrectLevel: Int = 0,
    val bestBefore: Int = 0,
    val seenIds: Set<String> = emptySet(),
    val finished: Boolean = false
)

class SessionViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as MindLabApp).container
    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()
    val feedback: FeedbackManager get() = container.feedback
    private var started: ExerciseType? = null

    fun start(type: ExerciseType) {
        if (started == type) return
        started = type
        viewModelScope.launch {
            val last = container.repository.lastFor(type.name)
            val best = container.repository.bestLevel(type.name) ?: 0
            val seen = container.repository.seenIds(type.name).toSet()
            val preference = container.settings.settings.first().difficulty
            _state.value = SessionState(
                loading = false,
                type = type,
                level = Adaptive.startLevel(last, type, preference),
                bestBefore = best,
                seenIds = seen
            )
        }
    }

    fun finishRound(round: Int, result: RoundResult) {
        val s = _state.value
        val type = s.type ?: return
        if (s.loading || s.finished || round != s.round) return

        val xp = Adaptive.xp(s.level, result.score)
        val record = ExerciseResult(
            module = type.module.name,
            exerciseType = type.name,
            exerciseId = result.contentId.ifEmpty { "${type.name}-L${s.level}" },
            difficulty = s.level,
            correct = result.correct,
            score = result.score,
            durationMs = result.durationMs,
            xpEarned = xp,
            timestamp = System.currentTimeMillis()
        )
        // Se guarda en el ámbito de la aplicación para que no se pierda si el usuario sale justo después.
        container.appScope.launch { container.repository.record(record) }

        val nextRound = s.round + 1
        _state.value = s.copy(
            round = nextRound,
            level = Adaptive.next(s.level, result.correct, type.maxLevel),
            correctCount = s.correctCount + if (result.correct) 1 else 0,
            scoreSum = s.scoreSum + result.score,
            xpEarned = s.xpEarned + xp,
            seenIds = if (result.contentId.isEmpty()) s.seenIds else s.seenIds + result.contentId,
            maxCorrectLevel = if (result.correct) max(s.maxCorrectLevel, s.level) else s.maxCorrectLevel,
            finished = nextRound >= type.rounds
        )
    }

    fun playAgain() {
        val s = _state.value
        val type = s.type ?: return
        _state.value = SessionState(
            loading = false,
            type = type,
            level = s.level,
            bestBefore = max(s.bestBefore, s.maxCorrectLevel),
            seenIds = s.seenIds
        )
    }
}
