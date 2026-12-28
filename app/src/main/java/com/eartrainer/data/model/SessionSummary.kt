package com.eartrainer.data.model

/** Одна путаница «играл → выбрал» для топ-N после упражнения. */
data class Confusion(
    val played: Interval,
    val chosen: Interval,
    val count: Int,
)

/** Итог сессии (одного прохождения уровня). */
data class SessionSummary(
    val levelId: Int,
    val correct: Int,
    val total: Int,
    val accuracy: Float,
    val maxStreak: Int,
    val avgTimeMs: Long,
    val stars: Int,
    val passed: Boolean,
    val topConfusions: List<Confusion>,
)
