package com.eartrainer.audio

/**
 * Тонкая JNI-обёртка над FluidSynth (см. app/src/main/cpp/fluid_wrapper.cpp).
 *
 * Загрузка native-библиотек защищена: при её неудаче [isSupported] = false,
 * и приложение деградирует к [SynthNotePlayer].
 */
object FluidNative {

    /** Пытаемся загрузить libfluidwrapper.so (подтянет libfluidsynth.so и зависимости). */
    val isSupported: Boolean by lazy {
        try {
            System.loadLibrary("fluidwrapper")
            true
        } catch (e: Throwable) {
            android.util.Log.e("FluidNative", "loadLibrary failed", e)
            false
        }
    }

    external fun nativeInit(sampleRate: Double, driverHint: String?): Long
    external fun nativeLoadSfont(handle: Long, path: String): Int
    external fun nativeNoteOn(handle: Long, ch: Int, key: Int, vel: Int)
    external fun nativeNoteOff(handle: Long, ch: Int, key: Int)
    external fun nativeAllNotesOff(handle: Long, ch: Int)
    external fun nativeSetProgram(handle: Long, ch: Int, bank: Int, prog: Int)
    external fun nativeSetGain(handle: Long, gain: Double)
    external fun nativeSetReverb(handle: Long, on: Boolean, room: Double, damping: Double)
    external fun nativeSetChorus(handle: Long, on: Boolean)
    external fun nativeAvailableDrivers(): String
    external fun nativeRelease(handle: Long)
}
