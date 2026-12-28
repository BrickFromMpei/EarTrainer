package com.eartrainer.audio

import android.content.Context
import android.util.Log
import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.PlayMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Основной бэкенд звука на FluidSynth + SoundFont (Model A: FluidSynth владеет выводом).
 *
 * Инициализация ленивая: SF3 копируется из assets в filesDir и загружается один раз
 * (синглтон в AppContainer). Воспроизведение — событие noteOn/noteOff с таймингами;
 * хвост реверба/затухания даёт «живой» звук.
 */
class FluidSynthNotePlayer(
    private val context: Context,
    private val sfontAsset: String = DEFAULT_SFONT,
    private val channel: Int = 0,
    private val bank: Int = 0,
    private val program: Int = 0, // GM: Acoustic Grand Piano
    private val velocity: Int = 96,
    private val gain: Double = 0.7,
) : NotePlayer {

    private val sampleRate = SynthEngine.SAMPLE_RATE
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val initMutex = Mutex()
    @Volatile private var handle = 0L
    @Volatile private var loaded = false
    @Volatile private var failed = false
    @Volatile private var playJob: Job? = null

    @Volatile
    override var isReady: Boolean = false
        private set

    /** Прозрачный fallback, если FluidSynth не смог загрузиться во время игры. */
    @Volatile private var fb: NotePlayer? = null
    private fun fallback(): NotePlayer = fb ?: SynthNotePlayer().also { fb = it }

    private val noteMs = 850L
    private val melodicGapMs = 90L
    private val compareGapMs = 380L

    private suspend fun ensureLoaded(): Boolean {
        if (loaded) return true
        if (failed) return false
        if (!FluidNative.isSupported) { failed = true; return false }
        return initMutex.withLock {
            if (loaded) return@withLock true
            if (failed) return@withLock false
            try {
                val path = copyAssetIfNeeded()
                val h = FluidNative.nativeInit(sampleRate.toDouble(), null)
                if (h == 0L) { failed = true; return@withLock false }
                val id = FluidNative.nativeLoadSfont(h, path)
                if (id < 0) {
                    FluidNative.nativeRelease(h)
                    failed = true
                    return@withLock false
                }
                FluidNative.nativeSetProgram(h, channel, bank, program)
                FluidNative.nativeSetGain(h, gain)
                FluidNative.nativeSetReverb(h, true, 0.5, 0.4)
                FluidNative.nativeSetChorus(h, true)
                handle = h
                loaded = true
                isReady = true
                Log.i(TAG, "FluidSynth ready; drivers=${FluidNative.nativeAvailableDrivers()}")
                true
            } catch (e: Throwable) {
                Log.e(TAG, "FluidSynth init failed -> fallback", e)
                failed = true
                false
            }
        }
    }

    private fun copyAssetIfNeeded(): String {
        val name = sfontAsset.substringAfterLast('/')
        val out = File(context.filesDir, name)
        if (!out.exists() || out.length() == 0L) {
            context.assets.open(sfontAsset).use { input ->
                out.outputStream().use { input.copyTo(it) }
            }
        }
        return out.absolutePath
    }

    override fun playInterval(interval: Interval, baseMidi: Int, mode: PlayMode) {
        cancelCurrent()
        playJob = scope.launch {
            if (!ensureLoaded()) { fallback().playInterval(interval, baseMidi, mode); return@launch }
            renderInterval(interval, baseMidi, mode)
        }
    }

    override fun playNote(midi: Int) {
        cancelCurrent()
        playJob = scope.launch {
            if (!ensureLoaded()) { fallback().playNote(midi); return@launch }
            noteOn(midi)
            delay(noteMs)
            noteOff(midi)
        }
    }

    override fun playDifference(correct: Interval, chosen: Interval, baseMidi: Int, mode: PlayMode) {
        cancelCurrent()
        playJob = scope.launch {
            if (!ensureLoaded()) { fallback().playDifference(correct, chosen, baseMidi, mode); return@launch }
            renderInterval(correct, baseMidi, mode)
            delay(compareGapMs)
            renderInterval(chosen, baseMidi, mode)
        }
    }

    private suspend fun renderInterval(interval: Interval, baseMidi: Int, mode: PlayMode) {
        val top = baseMidi + interval.semitones
        when (mode) {
            PlayMode.Harmonic -> {
                noteOn(baseMidi); noteOn(top)
                delay(noteMs)
                noteOff(baseMidi); noteOff(top)
            }
            PlayMode.Melodic -> {
                noteOn(baseMidi)
                delay(noteMs)
                noteOff(baseMidi)
                delay(melodicGapMs)
                noteOn(top)
                delay(noteMs)
                noteOff(top)
            }
        }
    }

    private fun noteOn(midi: Int) {
        if (handle != 0L) FluidNative.nativeNoteOn(handle, channel, midi, velocity)
    }

    private fun noteOff(midi: Int) {
        if (handle != 0L) FluidNative.nativeNoteOff(handle, channel, midi)
    }

    private fun cancelCurrent() {
        playJob?.cancel()
        playJob = null
        if (handle != 0L) FluidNative.nativeAllNotesOff(handle, channel)
    }

    override fun stop() {
        cancelCurrent()
        fb?.stop()
    }

    override fun release() {
        cancelCurrent()
        fb?.release()
        fb = null
        scope.cancel()
        if (handle != 0L) {
            FluidNative.nativeRelease(handle)
            handle = 0L
            loaded = false
            isReady = false
        }
    }

    companion object {
        private const val TAG = "FluidSynthNotePlayer"
        const val DEFAULT_SFONT = "FluidR3Mono_GM.sf3"
    }
}
