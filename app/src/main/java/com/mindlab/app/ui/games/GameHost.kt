package com.mindlab.app.ui.games

import androidx.compose.runtime.Composable
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.domain.ExerciseType

/** Une cada tipo de ejercicio con su pantalla jugable. */
@Composable
fun GameHost(type: ExerciseType, level: Int, fx: FeedbackManager, onFinished: (RoundResult) -> Unit) {
    when (type) {
        ExerciseType.MEM_VISUAL -> VisualMemoryGame(level, fx, onFinished)
        ExerciseType.MEM_NUMBERS -> NumberMemoryGame(level, fx, onFinished)
        ExerciseType.MEM_SEQUENCE -> SequenceMemoryGame(level, fx, onFinished)
        ExerciseType.MEM_SPATIAL -> SpatialMemoryGame(level, fx, onFinished)
        ExerciseType.MEM_PATTERNS -> PatternMemoryGame(level, fx, onFinished)
        ExerciseType.MEM_WORDS -> WordMemoryGame(level, fx, onFinished)
        ExerciseType.ATT_CONCENTRATION -> SchulteGame(level, fx, onFinished)
        ExerciseType.ATT_IDENTIFY -> CountGame(level, fx, onFinished)
        ExerciseType.ATT_CHANGE -> ChangeDetectionGame(level, fx, onFinished)
        ExerciseType.ATT_SELECTIVE -> StroopGame(level, fx, onFinished)
        ExerciseType.ATT_REACTION -> ReactionGame(level, fx, onFinished)
        ExerciseType.ATT_SEARCH -> VisualSearchGame(level, fx, onFinished)
    }
}
