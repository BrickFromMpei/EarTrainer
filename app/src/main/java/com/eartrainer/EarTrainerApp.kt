package com.eartrainer

import android.app.Application
import android.content.Context
import com.eartrainer.audio.NotePlayer
import com.eartrainer.audio.NotePlayerFactory
import com.eartrainer.data.db.EarTrainerDatabase
import com.eartrainer.data.repository.ProgressRepository
import com.eartrainer.data.repository.SessionRepository

/**
 * Ручной DI-контейнер (один модуль, один пользователь — Hilt не нужен).
 */
class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext
    private val db: EarTrainerDatabase = EarTrainerDatabase.get(appContext)
    val progressRepository: ProgressRepository = ProgressRepository(db)
    val sessionRepository: SessionRepository = SessionRepository(db)

    /** Общий плеер: FluidSynth грузит SF3 один раз и переиспользуется между экранами. */
    val notePlayer: NotePlayer by lazy { NotePlayerFactory.create(appContext) }
}

class EarTrainerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
