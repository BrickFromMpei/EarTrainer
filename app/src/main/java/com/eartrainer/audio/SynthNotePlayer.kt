package com.eartrainer.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.PlayMode
import java.util.concurrent.Executors

/**
 * Резервный бэкенд: чистый Kotlin-синтез ([SynthEngine]) + блокирующий float-[AudioTrack].
 * Используется, если FluidSynth недоступен (native не загрузился / нет саундшрифта).
 */
class SynthNotePlayer : NotePlayer {

    private val sampleRate = SynthEngine.SAMPLE_RATE
    private val executor = Executors.newSingleThreadExecutor()
    private val lock = Any()
    private var track: AudioTrack? = null

    private val noteDuration = 0.85 // слышимая длина ноты, сек
    private val melodicGap = 0.10   // пауза между нотами мелодического интервала
    private val compareGap = 0.40   // пауза между сравнениями

    override val isReady: Boolean = true

    private fun buildTrack(): AudioTrack {
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT,
        ).coerceAtLeast(1)
        val bufBytes = maxOf(minBytes, sampleRate * 4)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val fmt = AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        return AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(fmt)
            .setBufferSizeInBytes(bufBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build()
    }

    private fun submit(samples: FloatArray) {
        if (samples.isEmpty()) return
        executor.execute {
            try {
                val t = synchronized(lock) { track ?: buildTrack().also { track = it } }
                synchronized(lock) {
                    if (t.playState != AudioTrack.PLAYSTATE_PLAYING) t.play()
                    t.pause()
                    t.flush()
                    t.play()
                }
                t.write(samples, 0, samples.size, AudioTrack.WRITE_BLOCKING)
            } catch (_: Exception) {
                // тихо игнорируем ошибки прерывания/устройства
            }
        }
    }

    /** PCM для одного интервала в выбранном режиме. */
    private fun intervalSamples(interval: Interval, baseMidi: Int, mode: PlayMode): FloatArray {
        val f1 = SynthEngine.midiToFreq(baseMidi)
        val f2 = SynthEngine.midiToFreq(baseMidi + interval.semitones)
        return when (mode) {
            PlayMode.Harmonic -> SynthEngine.render(listOf(f1, f2), noteDuration)
            PlayMode.Melodic -> SynthEngine.concat(
                SynthEngine.render(listOf(f1), noteDuration),
                SynthEngine.silence(melodicGap),
                SynthEngine.render(listOf(f2), noteDuration),
            )
        }
    }

    override fun playInterval(interval: Interval, baseMidi: Int, mode: PlayMode) {
        submit(intervalSamples(interval, baseMidi, mode))
    }

    override fun playNote(midi: Int) {
        submit(SynthEngine.render(listOf(SynthEngine.midiToFreq(midi)), noteDuration))
    }

    override fun playDifference(correct: Interval, chosen: Interval, baseMidi: Int, mode: PlayMode) {
        submit(
            SynthEngine.concat(
                intervalSamples(correct, baseMidi, mode),
                SynthEngine.silence(compareGap),
                intervalSamples(chosen, baseMidi, mode),
            )
        )
    }

    override fun stop() {
        synchronized(lock) {
            track?.let { runCatching { it.pause(); it.flush() } }
        }
    }

    override fun release() {
        stop()
        executor.shutdownNow()
        synchronized(lock) {
            track?.let { runCatching { it.stop(); it.release() } }
            track = null
        }
    }
}
