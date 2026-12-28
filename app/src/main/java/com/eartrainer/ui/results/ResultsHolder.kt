package com.eartrainer.ui.results

import com.eartrainer.data.model.SessionSummary

/**
 * Временный передатчик итога сессии между ExerciseScreen и ResultsScreen.
 *
 * Приемлемо для MVP (один процесс, офлайн). SessionSummary содержит
 * сессионно-локальные топ-путаницы, которые не хранятся в БД, поэтому
 * передаём объект напрямую вместо пере-вычислений после навигации.
 */
object ResultsHolder {
    var last: SessionSummary? = null
}
