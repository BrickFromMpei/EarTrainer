package com.eartrainer.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Прогресс по уровню: звёзды и лучшие результаты. */
@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int,
    val stars: Int = 0,
    val bestAccuracy: Float = 0f,
    val bestTimeMs: Long = 0L,
    val completedAt: Long? = null,
)

/** История отдельных ответов (для аналитики и адаптивности в будущем). */
@Entity(tableName = "answer_history")
data class AnswerHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val levelId: Int,
    val intervalPlayed: Int, // кол-во полутонов
    val answerChosen: Int,   // кол-во полутонов
    val isCorrect: Boolean,
    val timeMs: Long,
    val timestamp: Long,
)

/** Матрица ошибок: пара «играл → выбрал» и счётчик путаниц. */
@Entity(
    tableName = "error_matrix",
    primaryKeys = ["playedInterval", "chosenInterval"],
)
data class ErrorMatrixEntity(
    @ColumnInfo(name = "playedInterval") val playedInterval: Int,
    @ColumnInfo(name = "chosenInterval") val chosenInterval: Int,
    val count: Int,
)

/** Итоги каждой сессии прохождения уровня. */
@Entity(tableName = "session_results")
data class SessionResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val levelId: Int,
    val correct: Int,
    val total: Int,
    val accuracy: Float,
    val maxStreak: Int,
    val avgTimeMs: Long,
    val stars: Int,
    val timestamp: Long,
)
