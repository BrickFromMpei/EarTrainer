package com.eartrainer.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LevelProgressEntity::class,
        AnswerHistoryEntity::class,
        ErrorMatrixEntity::class,
        SessionResultEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class EarTrainerDatabase : RoomDatabase() {
    abstract fun levelProgressDao(): LevelProgressDao
    abstract fun answerHistoryDao(): AnswerHistoryDao
    abstract fun errorMatrixDao(): ErrorMatrixDao
    abstract fun sessionResultDao(): SessionResultDao

    companion object {
        private const val NAME = "eartrainer.db"

        @Volatile
        private var instance: EarTrainerDatabase? = null

        fun get(context: Context): EarTrainerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EarTrainerDatabase::class.java,
                    NAME,
                ).build().also { instance = it }
            }
    }
}
