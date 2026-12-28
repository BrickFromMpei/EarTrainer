package com.eartrainer.domain.exercise

import com.eartrainer.data.model.AnswerResult
import com.eartrainer.data.model.Confusion
import com.eartrainer.data.model.Level
import com.eartrainer.data.model.SessionSummary
import com.eartrainer.domain.progress.ScoringEngine

/** Сборка итога сессии из ответов пользователя (чистая логика). */
object SessionAggregator {

    fun summarize(
        level: Level,
        answers: List<AnswerResult>,
        topConfusions: List<Confusion>? = null,
    ): SessionSummary {
        val total = answers.size
        val correct = answers.count { it.isCorrect }
        val accuracy = ScoringEngine.accuracy(correct, total)
        val maxStreak = ScoringEngine.maxStreak(answers.map { it.isCorrect })
        val avgTimeMs = if (total == 0) 0L else answers.sumOf { it.timeMs } / total
        val stars = ScoringEngine.stars(level, accuracy, avgTimeMs)

        val confusions = (topConfusions ?: confusionsFromAnswers(answers))
            .sortedByDescending { it.count }
            .take(3)

        return SessionSummary(
            levelId = level.id,
            correct = correct,
            total = total,
            accuracy = accuracy,
            maxStreak = maxStreak,
            avgTimeMs = avgTimeMs,
            stars = stars,
            passed = ScoringEngine.passed(level, accuracy),
            topConfusions = confusions,
        )
    }

    /** Топ путаниц из ошибок текущей сессии (играл → выбрал). */
    fun confusionsFromAnswers(answers: List<AnswerResult>): List<Confusion> =
        answers.filter { !it.isCorrect }
            .groupBy { it.played to it.chosen }
            .map { (pair, list) -> Confusion(pair.first, pair.second, list.size) }

}
