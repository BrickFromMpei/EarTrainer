package com.eartrainer.audio

import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.PlayMode

/**
 * Фасад воспроизведения (единственная точка доступа к звуку из UI/ViewModel).
 *
 * Реализации: [FluidSynthNotePlayer] (SoundFont, «живой» звук) и
 * [SynthNotePlayer] (чистый Kotlin-синтез, fallback). Выбор — в [NotePlayerFactory].
 */
interface NotePlayer {
    /** Сыграть интервал упражнения. */
    fun playInterval(interval: Interval, baseMidi: Int, mode: PlayMode)

    /** Одиночная нота (опорная/предпрослушивание). */
    fun playNote(midi: Int)

    /** Прослушать разницу: правильный интервал, пауза, выбранный. */
    fun playDifference(correct: Interval, chosen: Interval, baseMidi: Int, mode: PlayMode)

    /** Остановить текущее звучание. */
    fun stop()

    /** Освободить ресурсы. */
    fun release()

    /** Успешно ли инициализирован бэкенд (для диагностики/индикатора). */
    val isReady: Boolean
}

