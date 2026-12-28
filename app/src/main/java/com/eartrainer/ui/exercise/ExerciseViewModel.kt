package com.eartrainer.ui.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.eartrainer.EarTrainerApp
import com.eartrainer.data.model.AnswerResult
import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.Level
import com.eartrainer.data.model.LevelsCatalog
import com.eartrainer.data.model.Question
import com.eartrainer.data.model.SessionSummary
import com.eartrainer.data.repository.ProgressRepository
import com.eartrainer.data.repository.SessionRepository
import com.eartrainer.audio.NotePlayer
import com.eartrainer.domain.exercise.QuestionGenerator
import com.eartrainer.domain.exercise.SessionAggregator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ExercisePhase { Preview, Playing, Finished }

data class ExerciseUiState(
    val level: Level,
    val phase: ExercisePhase = ExercisePhase.Preview,
    val previewBaseMidi: Int = 0, // опорная нота для разминки
    val question: Question? = null,
    val answeredIndex: Int = 0, // сколько уже отвечено
    val chosen: Interval? = null,
    val showFeedback: Boolean = false,
    val isCorrect: Boolean = false,
    val currentStreak: Int = 0,
    val finished: Boolean = false,
    val summary: SessionSummary? = null,
    val error: String? = null,
)

class ExerciseViewModel(
    private val levelId: Int,
    private val generator: QuestionGenerator,
    private val notePlayer: NotePlayer,
    private val progressRepository: ProgressRepository,
    private val sessionRepository: SessionRepository,
    private val onFinish: (SessionSummary) -> Unit,
) : ViewModel() {

    private val level: Level = requireNotNull(LevelsCatalog.get(levelId)) { "Нет уровня $levelId" }
    private val _ui = MutableStateFlow(ExerciseUiState(level))
    val ui: StateFlow<ExerciseUiState> = _ui.asStateFlow()

    private val answers = mutableListOf<AnswerResult>()
    private var questionStartMs = 0L

    init {
        // Разминка: пользователь прослушивает каждый интервал уровня от общей опорной ноты.
        _ui.value = _ui.value.copy(
            phase = ExercisePhase.Preview,
            previewBaseMidi = generator.randomBaseMidi(),
        )
    }

    /** Прослушать один интервал на этапе разминки. */
    fun playPreviewInterval(interval: Interval) {
        notePlayer.playInterval(interval, _ui.value.previewBaseMidi, level.mode)
    }

    /** Прослушать только опорную ноту (для сравнения). */
    fun playPreviewBaseNote() {
        notePlayer.playNote(_ui.value.previewBaseMidi)
    }

    /** Сменить опорную ноту разминки. */
    fun shufflePreviewBaseNote() {
        _ui.value = _ui.value.copy(previewBaseMidi = generator.randomBaseMidi())
    }

    /** Начать само упражнение. */
    fun start() {
        if (_ui.value.phase != ExercisePhase.Preview) return
        _ui.value = _ui.value.copy(phase = ExercisePhase.Playing, answeredIndex = 0)
        startNextQuestion()
    }

    private fun startNextQuestion() {
        if (answers.size >= level.questionCount) {
            finish()
            return
        }
        val q = generator.next(level)
        questionStartMs = System.currentTimeMillis()
        _ui.value = _ui.value.copy(
            question = q,
            chosen = null,
            showFeedback = false,
            isCorrect = false,
        )
        playCurrent()
    }

    /** Сыграть (или повторить) текущий интервал. */
    fun playCurrent() {
        val q = _ui.value.question ?: return
        notePlayer.playInterval(q.interval, q.baseNoteMidi, q.mode)
    }

    fun repeat() = playCurrent()

    /** Ответ пользователя. */
    fun onAnswer(choice: Interval) {
        val state = _ui.value
        if (state.showFeedback) return // один ответ на вопрос
        val q = state.question ?: return

        val timeMs = System.currentTimeMillis() - questionStartMs
        val correct = choice == q.correctAnswer
        answers.add(AnswerResult(q.levelId, q.interval, choice, correct, timeMs))

        val newStreak = if (correct) state.currentStreak + 1 else 0
        _ui.value = state.copy(
            chosen = choice,
            showFeedback = true,
            isCorrect = correct,
            currentStreak = newStreak,
            answeredIndex = answers.size,
        )

        // Обратная связь при ошибке: проигрываем правильный интервал.
        if (!correct) {
            viewModelScope.launch {
                delay(250)
                notePlayer.playInterval(q.interval, q.baseNoteMidi, q.mode)
            }
        }
    }

    /** Прослушать разницу между правильным и выбранным (для соседних интервалов). */
    fun playDifference() {
        val state = _ui.value
        val q = state.question ?: return
        val chosen = state.chosen ?: return
        notePlayer.playDifference(q.interval, chosen, q.baseNoteMidi, q.mode)
    }

    /** Перейти к следующему вопросу (или завершить). */
    fun onNext() {
        if (!_ui.value.showFeedback) return
        startNextQuestion()
    }

    private fun finish() {
        val summary = SessionAggregator.summarize(level, answers)
        _ui.value = _ui.value.copy(
            phase = ExercisePhase.Finished,
            finished = true,
            summary = summary,
            question = null,
        )
        viewModelScope.launch {
            runCatching {
                sessionRepository.recordAnswers(levelId, answers)
                sessionRepository.saveSession(summary)
                progressRepository.applyResult(summary)
            }
            onFinish(summary)
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Плеер общий (уровень приложения) — глушим текущее звучание, но не выгружаем SF.
        notePlayer.stop()
    }
}

