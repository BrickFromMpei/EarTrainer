package com.eartrainer

import com.eartrainer.data.model.AnswerResult
import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.LevelType
import com.eartrainer.data.model.LevelsCatalog
import com.eartrainer.data.model.PlayMode
import com.eartrainer.domain.exercise.QuestionGenerator
import com.eartrainer.domain.exercise.SessionAggregator
import com.eartrainer.domain.progress.ScoringEngine
import com.eartrainer.domain.progress.UnlockLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DomainTest {

    @Test
    fun catalog_has_18_levels_and_cumulative_sets() {
        assertEquals(18, LevelsCatalog.all.size)
        assertEquals(5, LevelsCatalog.get(5)!!.intervals.size)
        assertEquals(9, LevelsCatalog.get(9)!!.intervals.size)
        assertEquals(11, LevelsCatalog.get(13)!!.intervals.size)
        assertEquals(12, LevelsCatalog.get(17)!!.intervals.size)
        // тритон появляется только начиная с уровня 15
        assertEquals(listOf(Interval.TRITONE), LevelsCatalog.get(15)!!.intervals)
    }

    @Test
    fun thresholds_and_counts() {
        for (l in LevelsCatalog.all) {
            if (l.type == LevelType.Intro) {
                assertEquals(20, l.questionCount)
                assertEquals(0.80f, l.threshold, 0.0001f)
            } else {
                assertEquals(40, l.questionCount)
                assertEquals(0.85f, l.threshold, 0.0001f)
            }
        }
        assertEquals(16, ScoringEngine.requiredCorrect(LevelsCatalog.get(1)!!))
        assertEquals(34, ScoringEngine.requiredCorrect(LevelsCatalog.get(5)!!))
    }

    @Test
    fun stars_rule() {
        val intro = LevelsCatalog.get(1)!! // порог 0.80
        assertEquals(0, ScoringEngine.stars(intro, 0.75f, 1000))
        assertEquals(1, ScoringEngine.stars(intro, 0.80f, 5000))
        assertEquals(2, ScoringEngine.stars(intro, 0.90f, 5000))
        assertEquals(2, ScoringEngine.stars(intro, 0.95f, 4000)) // медленно -> без 3-й звезды
        assertEquals(3, ScoringEngine.stars(intro, 0.95f, 2000)) // быстро + >=95%
    }

    @Test
    fun unlock_chain() {
        assertTrue(UnlockLogic.isUnlocked(1, emptyMap()))
        assertFalse(UnlockLogic.isUnlocked(2, mapOf(1 to 0)))
        assertTrue(UnlockLogic.isUnlocked(2, mapOf(1 to 1)))
        assertFalse(UnlockLogic.isUnlocked(3, mapOf(1 to 3, 2 to 0)))
    }

    @Test
    fun tritone_level_gets_distractor_options() {
        val level = LevelsCatalog.get(15)!!
        val gen = QuestionGenerator(Random(42))
        val q = gen.next(level)
        assertTrue("правильный ответ в опциях", Interval.TRITONE in q.options)
        assertTrue("минимум вариантов", q.options.size >= QuestionGenerator.MIN_OPTIONS)
        assertTrue("все варианты уникальны", q.options.distinct().size == q.options.size)
        assertTrue("базовая нота в диапазоне", q.baseNoteMidi in 36..83)
    }

    @Test
    fun session_summary_correctness_and_confusions() {
        val level = LevelsCatalog.get(1)!! // ч4, ч5, окт
        val answers = listOf(
            AnswerResult(1, Interval.PERFECT_4, Interval.PERFECT_4, true, 1000),
            AnswerResult(1, Interval.PERFECT_5, Interval.PERFECT_4, false, 2000),
            AnswerResult(1, Interval.PERFECT_5, Interval.PERFECT_4, false, 3000),
            AnswerResult(1, Interval.OCTAVE, Interval.OCTAVE, true, 1000),
        )
        val s = SessionAggregator.summarize(level, answers)
        assertEquals(2, s.correct)
        assertEquals(4, s.total)
        assertEquals(0.5f, s.accuracy, 0.0001f)
        assertEquals(1, s.maxStreak)
        assertFalse(s.passed)
        // топ-путаница: ч5 -> ч4 (2 раза)
        assertEquals(Interval.PERFECT_5, s.topConfusions.first().played)
        assertEquals(Interval.PERFECT_4, s.topConfusions.first().chosen)
        assertEquals(2, s.topConfusions.first().count)
    }

    @Test
    fun generator_picks_only_level_intervals() {
        val level = LevelsCatalog.get(3)!! // б3, м3, мелодически
        val gen = QuestionGenerator(Random(1))
        repeat(50) {
            val q = gen.next(level)
            assertTrue(q.interval in level.intervals)
            assertEquals(PlayMode.Melodic, q.mode)
        }
    }
}
