package com.eartrainer.domain.progress

import com.eartrainer.data.model.LevelsCatalog

/**
 * Разблокировка уровней: уровень N доступен, если N-1 пройден (≥ 1 звезда).
 * Первый уровень всегда открыт.
 */
object UnlockLogic {

    /**
     * @param starsByLevel карта levelId -> звёзды (0..3)
     */
    fun isUnlocked(levelId: Int, starsByLevel: Map<Int, Int>): Boolean {
        if (levelId <= LevelsCatalog.all.first().id) return true
        val prevStars = starsByLevel[levelId - 1] ?: 0
        return prevStars >= PASSED_STARS
    }

    /** Набор id разблокированных уровней для всего каталога. */
    fun unlockedIds(starsByLevel: Map<Int, Int>): Set<Int> =
        LevelsCatalog.all.filter { isUnlocked(it.id, starsByLevel) }.map { it.id }.toSet()

    private const val PASSED_STARS = 1
}
