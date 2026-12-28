package com.eartrainer.data.repository

import com.eartrainer.data.db.AnswerHistoryEntity
import com.eartrainer.data.db.EarTrainerDatabase
import com.eartrainer.data.db.SessionResultEntity
import com.eartrainer.data.model.AnswerResult
import com.eartrainer.data.model.Confusion
import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.SessionSummary

/**
 * История ответов, сессий и глобальная матрица ошибок.
 */
class SessionRepository(db: EarTrainerDatabase) {
    private val answersDao = db.answerHistoryDao()
    private val sessionsDao = db.sessionResultDao()
    private val errorDao = db.errorMatrixDao()

    /** Сохраняет ответы; инкрементирует матрицу ошибок для неверных. */
    suspend fun recordAnswers(levelId: Int, answers: List<AnswerResult>) {
        val now = System.currentTimeMillis()
        for (a in answers) {
            answersDao.insert(
                AnswerHistoryEntity(
                    levelId = levelId,
                    intervalPlayed = a.played.semitones,
                    answerChosen = a.chosen.semitones,
                    isCorrect = a.isCorrect,
                    timeMs = a.timeMs,
                    timestamp = now,
                )
            )
            if (!a.isCorrect) {
                errorDao.increment(a.played.semitones, a.chosen.semitones)
            }
        }
    }

    suspend fun saveSession(summary: SessionSummary): Long =
        sessionsDao.insert(
            SessionResultEntity(
                levelId = summary.levelId,
                correct = summary.correct,
                total = summary.total,
                accuracy = summary.accuracy,
                maxStreak = summary.maxStreak,
                avgTimeMs = summary.avgTimeMs,
                stars = summary.stars,
                timestamp = System.currentTimeMillis(),
            )
        )

    /** Глобальные топ-путаницы (для аналитики). */
    suspend fun globalTopErrors(limit: Int = 3): List<Confusion> =
        errorDao.topErrors(limit).mapNotNull { e ->
            val played = Interval.fromSemitones(e.playedInterval) ?: return@mapNotNull null
            val chosen = Interval.fromSemitones(e.chosenInterval) ?: return@mapNotNull null
            Confusion(played, chosen, e.count)
        }
}
