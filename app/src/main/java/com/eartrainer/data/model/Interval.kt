package com.eartrainer.data.model

import kotlin.math.abs

/**
 * Музыкальный интервал в пределах октавы (1..12 полутонов).
 *
 * Хранит компактные и полные названия на русском и английском — интерфейс
 * двуязычный (ru/en). Для тритона (6 полутонов) используется одно значение
 * с названием «ув4/ум5», т.к. в равной темперации они неразличимы на слух.
 */
enum class Interval(
    val semitones: Int,
    val shortRu: String,
    val shortEn: String,
    val fullRu: String,
    val fullEn: String,
) {
    MINOR_2(1, "м2", "m2", "малая секунда", "minor second"),
    MAJOR_2(2, "б2", "M2", "большая секунда", "major second"),
    MINOR_3(3, "м3", "m3", "малая терция", "minor third"),
    MAJOR_3(4, "б3", "M3", "большая терция", "major third"),
    PERFECT_4(5, "ч4", "P4", "чистая кварта", "perfect fourth"),
    TRITONE(6, "ув4/ум5", "A4/d5", "тритон", "tritone"),
    PERFECT_5(7, "ч5", "P5", "чистая квинта", "perfect fifth"),
    MINOR_6(8, "м6", "m6", "малая секста", "minor sixth"),
    MAJOR_6(9, "б6", "M6", "большая секста", "major sixth"),
    MINOR_7(10, "м7", "m7", "малая септима", "minor seventh"),
    MAJOR_7(11, "б7", "M7", "большая септима", "major seventh"),
    OCTAVE(12, "окт", "P8", "октава", "octave"),
    ;

    /** Соседние интервалы (разница в 1 полутон) — кандидаты на путаницу. */
    fun isNeighbour(other: Interval): Boolean = abs(semitones - other.semitones) == 1

    companion object {
        val bySemitones: Map<Int, Interval> = entries.associateBy { it.semitones }
        fun fromSemitones(semitones: Int): Interval? = bySemitones[semitones]
    }
}
