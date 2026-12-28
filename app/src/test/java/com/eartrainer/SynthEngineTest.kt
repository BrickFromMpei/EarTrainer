package com.eartrainer

import com.eartrainer.audio.SynthEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SynthEngineTest {

    @Test
    fun midi_to_a4_is_440() {
        assertEquals(440.0, SynthEngine.midiToFreq(69), 0.001)
    }

    @Test
    fun render_length_and_bounds() {
        val dur = 0.5
        val samples = SynthEngine.render(listOf(440.0, 659.25), dur)
        val expected = (SynthEngine.SAMPLE_RATE * (dur + 0.28)).toInt() // + RELEASE
        assertEquals(expected, samples.size)
        for (s in samples) {
            assertTrue("sample in [-1,1]", s >= -1f && s <= 1f)
            assertTrue("no NaN", !s.isNaN())
        }
        // звук не тишина: есть ненулевые сэмплы
        assertTrue(samples.any { kotlin.math.abs(it) > 0.01f })
    }

    @Test
    fun concat_joins_buffers() {
        val a = SynthEngine.render(listOf(440.0), 0.1)
        val b = SynthEngine.silence(0.1)
        val c = SynthEngine.concat(a, b)
        assertEquals(a.size + b.size, c.size)
    }
}
