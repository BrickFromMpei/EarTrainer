package com.eartrainer.data.repository

import com.eartrainer.data.db.EarTrainerDatabase
import com.eartrainer.data.db.LevelProgressEntity
import com.eartrainer.data.model.SessionSummary
import com.eartrainer.domain.progress.UnlockLogic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Прогресс по уровням (звёзды, лучшие результаты, разблокировки).
 * UI не обращается к DAO напрямую — только через репозиторий.
 */
class ProgressRepository(db: EarTrainerDatabase) {
    private val dao = db.levelProgressDao()

    fun observeProgress(): Flow<List<LevelProgressEntity>> = dao.observeAll()

    /** levelId -> звёзды (для списка уровней и логики разблокировки). */
    fun observeStarsByLevel(): Flow<Map<Int, Int>> =
        dao.observeAll().map { list -> list.associate { it.levelId to it.stars } }

    /** levelId -> доступна ли (учитывает цепочку разблокировки). */
    fun observeUnlockedIds(): Flow<Set<Int>> =
        observeStarsByLevel().map { UnlockLogic.unlockedIds(it) }

    /** Записать результат сессии, сохранив лучшие значения. */
    suspend fun applyResult(summary: SessionSummary) {
        val existing = dao.get(summary.levelId)
        val bestStars = maxOf(existing?.stars ?: 0, summary.stars)
        val bestAccuracy = maxOf(existing?.bestAccuracy ?: 0f, summary.accuracy)
        val bestTime = bestTime(existing?.bestTimeMs ?: 0L, summary)
        val completedAt = if (summary.stars > 0) System.currentTimeMillis() else existing?.completedAt
        dao.upsert(
            LevelProgressEntity(
                levelId = summary.levelId,
                stars = bestStars,
                bestAccuracy = bestAccuracy,
                bestTimeMs = bestTime,
                completedAt = completedAt,
            )
        )
    }

    private fun bestTime(prevBest: Long, summary: SessionSummary): Long {
        if (!summary.passed) return prevBest
        val candidate = summary.avgTimeMs
        return when {
            prevBest <= 0L -> candidate
            candidate <= 0L -> prevBest
            else -> minOf(prevBest, candidate)
        }
    }
}
