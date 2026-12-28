package com.eartrainer.domain.exercise

import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.Level
import com.eartrainer.data.model.LevelsCatalog
import com.eartrainer.data.model.Question
import kotlin.random.Random

/**
 * Генерация вопросов (только здесь, не в UI).
 *
 * - интервал выбирается равномерно из набора уровня;
 * - базовая нота — случайно из 4 октав;
 * - варианты ответа — набор уровня, дополненный изученными дистракторами
 *   до [MIN_OPTIONS] (важно для тритона и двухинтервальных уровней), перемешанные.
 */
class QuestionGenerator(private val rng: Random = Random.Default) {

    fun next(level: Level): Question {
        val interval = level.intervals[rng.nextInt(level.intervals.size)]
        val baseMidi = randomBaseMidi()
        val options = buildOptions(level, baseMidi)
        return Question(
            levelId = level.id,
            interval = interval,
            baseNoteMidi = baseMidi,
            mode = level.mode,
            options = options,
        )
    }

    /** MIDI базовой ноты: случайная из 4 октав (C2, C3, C4, C5 + полутон). */
    fun randomBaseMidi(): Int {
        val octaveBase = OCTAVE_BASES[rng.nextInt(OCTAVE_BASES.size)]
        return octaveBase + rng.nextInt(12)
    }

    private fun buildOptions(level: Level, @Suppress("UNUSED_PARAMETER") baseMidi: Int): List<Interval> {
        val options = level.intervals.toMutableList()
        if (options.size < MIN_OPTIONS) {
            val extras = LevelsCatalog.distractorPool(level.id).shuffled(rng)
            for (d in extras) {
                if (options.size >= MIN_OPTIONS) break
                if (d !in options) options.add(d)
            }
        }
        return options.shuffled(rng)
    }

    companion object {
        const val MIN_OPTIONS = 4
        private val OCTAVE_BASES = intArrayOf(36, 48, 60, 72) // C2, C3, C4, C5
    }
}
