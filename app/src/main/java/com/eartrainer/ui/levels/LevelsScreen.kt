package com.eartrainer.ui.levels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eartrainer.EarTrainerApp
import com.eartrainer.R
import com.eartrainer.data.model.Level
import com.eartrainer.ui.label
import com.eartrainer.ui.rememberEnglish

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelsScreen(
    app: EarTrainerApp,
    onLevelClick: (Int) -> Unit,
) {
    val vm: LevelsViewModel = viewModel(factory = LevelsViewModel.factory(app))
    val states by vm.ui.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.title_intervals)) }) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        ) {
            items(states, key = { it.level.id }) { state ->
                LevelCard(state = state, onClick = { onLevelClick(state.level.id) })
            }
        }
    }
}

@Composable
private fun LevelCard(state: LevelUiState, onClick: () -> Unit) {
    val enabled = state.unlocked
    val eng = rememberEnglish()
    val intervalsText = state.level.intervals.joinToString(", ") {
        if (eng) it.shortEn else it.shortRu
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.level_number, state.level.id),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else Color.Gray,
                )
                StarsRow(state.stars)
            }
            Spacer(Modifier.height(8.dp))
            Text(text = intervalsText, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.level_meta,
                    state.level.mode.label(),
                    state.level.type.label(),
                    state.level.questionCount,
                    (state.level.threshold * 100).toInt(),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.bestAccuracy > 0f) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.best_accuracy, (state.bestAccuracy * 100).toInt()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (!enabled) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.Gray)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.locked_hint),
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun StarsRow(stars: Int) {
    Row {
        for (i in 1..3) {
            if (i <= stars) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC107))
            } else {
                Icon(Icons.Outlined.StarBorder, contentDescription = null, tint = Color.LightGray)
            }
        }
    }
}

