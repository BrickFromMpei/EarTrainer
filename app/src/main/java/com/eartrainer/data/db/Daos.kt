package com.eartrainer.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelProgressDao {
    @Query("SELECT * FROM level_progress")
    fun observeAll(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelId = :id")
    suspend fun get(id: Int): LevelProgressEntity?

    @Upsert
    suspend fun upsert(entity: LevelProgressEntity)
}

@Dao
interface AnswerHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AnswerHistoryEntity)
}

@Dao
interface ErrorMatrixDao {
    @Query(
        """
        INSERT INTO error_matrix (playedInterval, chosenInterval, count)
        VALUES (:played, :chosen, 1)
        ON CONFLICT(playedInterval, chosenInterval)
        DO UPDATE SET count = count + 1
        """
    )
    suspend fun increment(played: Int, chosen: Int)

    @Query("SELECT * FROM error_matrix ORDER BY count DESC LIMIT :limit")
    suspend fun topErrors(limit: Int): List<ErrorMatrixEntity>
}

@Dao
interface SessionResultDao {
    @Insert
    suspend fun insert(entity: SessionResultEntity): Long

    @Query("SELECT * FROM session_results WHERE levelId = :id ORDER BY timestamp DESC LIMIT 1")
    suspend fun latestForLevel(id: Int): SessionResultEntity?
}
