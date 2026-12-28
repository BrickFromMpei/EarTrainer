package com.eartrainer.ui.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.eartrainer.EarTrainerApp
import com.eartrainer.data.model.Level
import com.eartrainer.data.model.LevelsCatalog
import com.eartrainer.data.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LevelUiState(
    val level: Level,
    val stars: Int,
    val bestAccuracy: Float,
    val unlocked: Boolean,
)

class LevelsViewModel(progressRepository: ProgressRepository) : ViewModel() {

    val ui: StateFlow<List<LevelUiState>> =
        combine(
            progressRepository.observeProgress(),
            progressRepository.observeUnlockedIds(),
        ) { progress, unlocked ->
            val starsById = progress.associate { it.levelId to it.stars }
            val accById = progress.associate { it.levelId to it.bestAccuracy }
            LevelsCatalog.all.map { level ->
                LevelUiState(
                    level = level,
                    stars = starsById[level.id] ?: 0,
                    bestAccuracy = accById[level.id] ?: 0f,
                    unlocked = level.id in unlocked,
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        fun factory(app: EarTrainerApp): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    LevelsViewModel(app.container.progressRepository) as T
            }
    }
}
