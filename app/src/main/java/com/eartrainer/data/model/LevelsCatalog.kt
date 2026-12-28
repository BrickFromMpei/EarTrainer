package com.eartrainer.data.model

/**
 * Каталог всех 18 уровней блока «Интервалы» согласно зафиксированным правилам.
 *
 * Наборы «всё накопленное» раскрываются явно:
 *  - уровни 5, 6  → ч4, ч5, окт, б3, м3 (5)
 *  - уровни 9, 10 → + б2, м2, б6, м6 (9)
 *  - уровни 13,14 → + б7, м7 (11)
 *  - уровни 17,18 → + тритон (12, все)
 */
object LevelsCatalog {

    private val SET_P4_P5_OCT = listOf(Interval.PERFECT_4, Interval.PERFECT_5, Interval.OCTAVE)
    private val SET_THIRDS = listOf(Interval.MAJOR_3, Interval.MINOR_3)
    private val SET_ACCUM_5 = SET_P4_P5_OCT + SET_THIRDS

    private val SET_SECOND_SIXTH =
        listOf(Interval.MAJOR_2, Interval.MINOR_2, Interval.MAJOR_6, Interval.MINOR_6)
    private val SET_ACCUM_9 = SET_ACCUM_5 + SET_SECOND_SIXTH

    private val SET_SEVENTHS = listOf(Interval.MAJOR_7, Interval.MINOR_7)
    private val SET_ACCUM_11 = SET_ACCUM_9 + SET_SEVENTHS

    private val SET_TRITONE = listOf(Interval.TRITONE)
    private val SET_ACCUM_12 = SET_ACCUM_11 + SET_TRITONE

    private fun intro(
        id: Int,
        intervals: List<Interval>,
        mode: PlayMode,
    ) = Level(id, intervals, mode, LevelType.Intro, questionCount = 20, threshold = 0.80f)

    private fun combined(
        id: Int,
        intervals: List<Interval>,
        mode: PlayMode,
    ) = Level(id, intervals, mode, LevelType.Combined, questionCount = 40, threshold = 0.85f)

    /** Все уровни по возрастанию id (1..18). */
    val all: List<Level> = listOf(
        intro(1, SET_P4_P5_OCT, PlayMode.Melodic),
        intro(2, SET_P4_P5_OCT, PlayMode.Harmonic),
        intro(3, SET_THIRDS, PlayMode.Melodic),
        intro(4, SET_THIRDS, PlayMode.Harmonic),
        combined(5, SET_ACCUM_5, PlayMode.Melodic),
        combined(6, SET_ACCUM_5, PlayMode.Harmonic),
        intro(7, SET_SECOND_SIXTH, PlayMode.Melodic),
        intro(8, SET_SECOND_SIXTH, PlayMode.Harmonic),
        combined(9, SET_ACCUM_9, PlayMode.Melodic),
        combined(10, SET_ACCUM_9, PlayMode.Harmonic),
        intro(11, SET_SEVENTHS, PlayMode.Melodic),
        intro(12, SET_SEVENTHS, PlayMode.Harmonic),
        combined(13, SET_ACCUM_11, PlayMode.Melodic),
        combined(14, SET_ACCUM_11, PlayMode.Harmonic),
        intro(15, SET_TRITONE, PlayMode.Melodic),
        intro(16, SET_TRITONE, PlayMode.Harmonic),
        combined(17, SET_ACCUM_12, PlayMode.Melodic),
        combined(18, SET_ACCUM_12, PlayMode.Harmonic),
    )

    val byId: Map<Int, Level> = all.associateBy { it.id }

    fun get(levelId: Int): Level? = byId[levelId]

    /** Максимальный id уровня. */
    val maxLevelId: Int = all.last().id

    /**
     * Ранее изученные интервалы — пул дистракторов для уровней с маленьким
     * набором (например, тритон). Берёт интервалы всех уровней с id меньше [levelId],
     * исключая уже присутствующие в целевом наборе.
     */
    fun distractorPool(levelId: Int): List<Interval> {
        val target = get(levelId)?.intervals?.toSet() ?: emptySet()
        val learned = all.filter { it.id < levelId }
            .flatMap { it.intervals }
            .distinct()
            .filterNot { it in target }
        return learned
    }
}
