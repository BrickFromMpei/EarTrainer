package com.eartrainer.audio

import kotlin.math.PI
import kotlin.math.sin

/**
 * Упрощённый синтезатор «электронного пианино» (идея — аддитивный синтез + ADSR,
 * как в Sun Piano Duo, но без прямого копирования GPL-кода).
 *
 * Чистая математика: генерирует PCM-float буферы, которые [NotePlayer] отдаёт в
 * AudioTrack. Сам класс не знает про Android, что упрощает тестирование.
 */
object SynthEngine {

    const val SAMPLE_RATE = 44100

    private const val TWO_PI = (2.0 * PI)

    // Параметры ADSR (в секундах).
    private const val ATTACK = 0.006
    private const val DECAY = 0.14
    private const val SUSTAIN_LEVEL = 0.70
    private const val RELEASE = 0.28

    // Относительные амплитуды гармоник для тёплого тембра.
    private val HARMONICS = floatArrayOf(1.0f, 0.42f, 0.22f, 0.11f, 0.06f)

    fun midiToFreq(midi: Int): Double = 440.0 * Math.pow(2.0, (midi - 69) / 12.0)

    /** Огибающая ADSR для момента [t] при длительности ноты [duration]. */
    private fun envelope(t: Double, duration: Double): Double = when {
        t < ATTACK -> if (ATTACK <= 0) 1.0 else t / ATTACK
        t < ATTACK + DECAY -> {
            val p = (t - ATTACK) / DECAY
            1.0 - (1.0 - SUSTAIN_LEVEL) * p
        }
        t < duration -> SUSTAIN_LEVEL
        t < duration + RELEASE -> {
            val p = (t - duration) / RELEASE
            SUSTAIN_LEVEL * (1.0 - p)
        }
        else -> 0.0
    }

    /** Один голос: сумма гармоник с огибающей и лёгким тремоло. */
    private fun voice(freq: Double, t: Double, duration: Double): Double {
        if (t < 0 || t > duration + RELEASE) return 0.0
        var s = 0.0
        for (h in HARMONICS.indices) {
            val k = (h + 1).toDouble()
            // небольшая негармоничность верхних частичек — «рояльность»
            val f = freq * k * (1.0 + 0.001 * h)
            s += HARMONICS[h] * sin(TWO_PI * f * t)
        }
        val tremolo = 1.0 + 0.05 * sin(TWO_PI * 5.5 * t)
        return s * envelope(t, duration) * tremolo
    }

    /**
     * Симультированный звук нескольких частот (для гармонического интервала).
     * [noteDuration] — слышимая длина ноты без хвоста release.
     */
    fun render(freqs: List<Double>, noteDuration: Double): FloatArray {
        val total = noteDuration + RELEASE
        val n = (SAMPLE_RATE * total).toInt().coerceAtLeast(1)
        val out = FloatArray(n)
        val scale = if (freqs.isEmpty()) 1.0 else 1.0 / freqs.size
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            for (f in freqs) acc += voice(f, t, noteDuration)
            acc *= scale
            // мягкий лимитер, чтобы избежать клиппинга
            out[i] = (acc * 0.5).coerceIn(-1.0, 1.0).toFloat()
        }
        return out
    }

    /** Тихий фрагмент (пауза) на [seconds]. */
    fun silence(seconds: Double): FloatArray =
        FloatArray((SAMPLE_RATE * seconds).toInt().coerceAtLeast(0))

    /** Склейка буферов в один. */
    fun concat(vararg parts: FloatArray): FloatArray {
        val total = parts.sumOf { it.size }
        val out = FloatArray(total)
        var pos = 0
        for (p in parts) {
            System.arraycopy(p, 0, out, pos, p.size)
            pos += p.size
        }
        return out
    }
}
