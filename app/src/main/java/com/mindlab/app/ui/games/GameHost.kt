package com.mindlab.app.ui.games

import com.mindlab.app.content.LateralBank
import com.mindlab.app.content.ReasoningBank
import com.mindlab.app.content.RiddleBank

import androidx.compose.runtime.Composable
import com.mindlab.app.data.FeedbackManager
import com.mindlab.app.domain.ExerciseType

/** Une cada tipo de ejercicio con su pantalla jugable. [seen] son los contenidos ya jugados. */
@Composable
fun GameHost(
    type: ExerciseType,
    level: Int,
    seen: Set<String>,
    fx: FeedbackManager,
    onFinished: (RoundResult) -> Unit
) {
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
        ExerciseType.LOG_SERIES -> SeriesGame(level, fx, onFinished)
        ExerciseType.LOG_PATTERNS -> PatternSequenceGame(level, fx, onFinished)
        ExerciseType.LOG_MATH -> MathGame(level, fx, onFinished)
        ExerciseType.LOG_RIDDLES -> PuzzleGame(RiddleBank.puzzles, level, seen, fx, onFinished)
        ExerciseType.LOG_REASONING -> PuzzleGame(ReasoningBank.puzzles, level, seen, fx, onFinished)
        ExerciseType.LOG_LATERAL -> PuzzleGame(LateralBank.puzzles, level, seen, fx, onFinished)
        ExerciseType.LOG_DEDUCTION -> DeductionGame(level, fx, onFinished)
        ExerciseType.OBS_SCENE -> SceneRecallGame(level, fx, onFinished)
        ExerciseType.OBS_DIFFERENCES -> DifferencesGame(level, fx, onFinished)
        ExerciseType.OBS_MOVED -> MovedObjectsGame(level, fx, onFinished)
        ExerciseType.OBS_MISSING -> MissingObjectGame(level, fx, onFinished)
    }
}
