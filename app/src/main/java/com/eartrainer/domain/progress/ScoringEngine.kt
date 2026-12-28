package com.eartrainer.domain.progress

import com.eartrainer.data.model.Level
import kotlin.math.ceil

/**
 * Чистая логика оценки: точность, порог, звёзды, серия.
 * Строго бинарная оценка — никаких частичных кредитов.
 */
object ScoringEngine {

    /** Точность в долях [0..1]. */
    fun accuracy(correct: Int, total: Int): Float =
        if (total <= 0) 0f else correct.toFloat() / total

    /** Пройден ли уровень (точность ≥ порога). */
    fun passed(level: Level, accuracy: Float): Boolean = accuracy >= level.threshold

    /**
     * Звёзды:
     *  0 — не пройдено;
     *  ⭐ — ≥ порога;
     *  ⭐⭐ — ≥ 90%;
     *  ⭐⭐⭐ — ≥ 95% и среднее время ответа < 3 сек.
     */
    fun stars(level: Level, accuracy: Float, avgTimeMs: Long): Int = when {
        accuracy < level.threshold -> 0
        accuracy >= 0.95f && avgTimeMs < FAST_TIME_MS -> 3
        accuracy >= 0.90f -> 2
        else -> 1
    }

    /** Минимальное число правильных для порога уровня (с защитой от float-погрешности). */
    fun requiredCorrect(level: Level): Int =
        ceil(level.questionCount * level.threshold.toDouble() - 1e-6).toInt()

    const val FAST_TIME_MS = 3000L

    /**
     * Максимальная серия подряд правильных ответов по булевой последовательности.
     */
    fun maxStreak(results: List<Boolean>): Int {
        var best = 0
        var cur = 0
        for (r in results) {
            if (r) {
                cur++
                if (cur > best) best = cur
            } else {
                cur = 0
            }
        }
        return best
    }
}
