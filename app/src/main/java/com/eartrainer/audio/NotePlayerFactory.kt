package com.eartrainer.audio

import android.content.Context

/**
 * Выбор аудио-бэкенда:
 *  - FluidSynth + SF3, если native-библиотека загрузилась и саундшрифт есть в assets;
 *  - иначе — резервный Kotlin-синтез.
 *
 * Возвращаемый экземпляр должен быть синглтоном уровня приложения
 * (SF грузится один раз и переиспользуется между экранами).
 */
object NotePlayerFactory {

    fun create(context: Context): NotePlayer {
        val app = context.applicationContext
        return if (FluidNative.isSupported && hasSfont(app)) {
            FluidSynthNotePlayer(app)
        } else {
            SynthNotePlayer()
        }
    }

    private fun hasSfont(context: Context): Boolean =
        runCatching {
            context.assets.list("")?.contains(FluidSynthNotePlayer.DEFAULT_SFONT) == true
        }.getOrDefault(false)
}
