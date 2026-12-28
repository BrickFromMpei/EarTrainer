package com.eartrainer.data.model

/** Способ звучания интервала. */
enum class PlayMode {
    Melodic,  // ноты последовательно
    Harmonic, // ноты одновременно
    ;

    val ru: String get() = if (this == Melodic) "мелодически" else "гармонически"
    val en: String get() = if (this == Melodic) "melodic" else "harmonic"
}

/** Тип уровня: ознакомительный (20 вопросов, порог 80%) или объединяющий (40, 85%). */
enum class LevelType {
    Intro,
    Combined,
    ;

    val ru: String get() = if (this == Intro) "ознакомительное" else "объединяющее"
    val en: String get() = if (this == Intro) "intro" else "combined"
}

/**
 * Уровень блока «Интервалы» — одна запись из таблицы зафиксированных правил.
 */
data class Level(
    val id: Int,
    val intervals: List<Interval>,
    val mode: PlayMode,
    val type: LevelType,
    val questionCount: Int,
    val threshold: Float,
) {
    /** Минимальное число правильных для порога уровня (с защитой от float-погрешности). */
    val requiredCorrect: Int
        get() = Math.ceil(questionCount * threshold.toDouble() - 1e-6).toInt()
}
