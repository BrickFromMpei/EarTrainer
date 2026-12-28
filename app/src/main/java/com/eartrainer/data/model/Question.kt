package com.eartrainer.data.model

/**
 * Готовый вопрос упражнения. Генерируется в domain/exercise, UI получает целиком.
 *
 * @property interval играемый (правильный) интервал
 * @property baseNoteMidi базовая нота (MIDI), выбранная случайно из 4 октав
 * @property mode режим звучания уровня
 * @property options перемешанные варианты ответа (всегда содержат [interval])
 */
data class Question(
    val levelId: Int,
    val interval: Interval,
    val baseNoteMidi: Int,
    val mode: PlayMode,
    val options: List<Interval>,
) {
    val correctAnswer: Interval get() = interval
}

/** Результат одного ответа пользователя (для истории и матрицы ошибок). */
data class AnswerResult(
    val levelId: Int,
    val played: Interval,
    val chosen: Interval,
    val isCorrect: Boolean,
    val timeMs: Long,
)
