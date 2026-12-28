package com.eartrainer.ui.exercise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.eartrainer.EarTrainerApp
import com.eartrainer.R
import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.SessionSummary
import com.eartrainer.domain.exercise.QuestionGenerator
import com.eartrainer.audio.NotePlayer
import com.eartrainer.ui.fullLabel
import com.eartrainer.ui.label
import com.eartrainer.ui.rememberEnglish
import androidx.compose.ui.res.stringResource
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseScreen(
    app: EarTrainerApp,
    levelId: Int,
    onBack: () -> Unit,
    onFinish: (SessionSummary) -> Unit,
) {
    val vm: ExerciseViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ExerciseViewModel(
                    levelId = levelId,
                    generator = QuestionGenerator(),
                    notePlayer = app.container.notePlayer,
                    progressRepository = app.container.progressRepository,
                    sessionRepository = app.container.sessionRepository,
                    onFinish = onFinish,
                ) as T
        }
    )
    val state by vm.ui.collectAsStateWithLifecycle()
    val question = state.question

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.level_number, state.level.id)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (state.phase != ExercisePhase.Preview) {
                        Text(
                            text = "${state.answeredIndex}/${state.level.questionCount}",
                            modifier = Modifier.padding(end = 16.dp),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (state.phase == ExercisePhase.Preview) {
            PreviewContent(vm = vm, state = state, contentPadding = padding)
            return@Scaffold
        }
        if (question == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.preparing))
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))
            FilledIconButton(
                onClick = { vm.playCurrent() },
                modifier = Modifier.size(96.dp),
                shape = CircleShape,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.play),
                    modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.tap_to_replay), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.which_interval), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            OptionsGrid(
                options = question.options,
                correctAnswer = question.correctAnswer,
                chosen = state.chosen,
                revealed = state.showFeedback,
                enabled = !state.showFeedback,
                onPick = { vm.onAnswer(it) },
            )
            Spacer(Modifier.height(24.dp))
            if (state.showFeedback) {
                FeedbackCard(
                    correct = state.isCorrect,
                    correctInterval = question.correctAnswer,
                    chosenInterval = state.chosen,
                    onPlayDifference = { vm.playDifference() },
                    onNext = { vm.onNext() },
                    isLast = state.answeredIndex >= state.level.questionCount,
                )
            }
        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreviewContent(
    vm: ExerciseViewModel,
    state: ExerciseUiState,
    contentPadding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.preview_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                R.string.preview_subtitle,
                state.level.mode.label(),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        // Кнопки-интервалы: по тапу проигрывается каждый.
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 3,
        ) {
            state.level.intervals.forEach { interval ->
                OutlinedButton(
                    onClick = { vm.playPreviewInterval(interval) },
                    modifier = Modifier.fillMaxWidth(0.31f),
                    contentPadding = PaddingValues(vertical = 14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null,
                            modifier = Modifier.size(16.dp))
                        Spacer(Modifier.height(0.dp))
                        Text(interval.label(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.playPreviewBaseNote() }) {
                Text(stringResource(R.string.preview_base_note))
            }
            OutlinedButton(onClick = { vm.shufflePreviewBaseNote() }) {
                Text(stringResource(R.string.preview_change_note))
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = { vm.start() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.start_exercise))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionsGrid(
    options: List<Interval>,
    correctAnswer: Interval,
    chosen: Interval?,
    revealed: Boolean,
    enabled: Boolean,
    onPick: (Interval) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 2,
    ) {
        options.forEach { interval ->
            val isThisCorrect = interval == correctAnswer
            val isThisChosen = interval == chosen
            val container = when {
                !revealed -> MaterialTheme.colorScheme.surfaceVariant
                isThisCorrect -> Color(0xFF2E7D32)
                isThisChosen -> Color(0xFFC62828)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val onContainer =
                if (revealed && (isThisCorrect || isThisChosen)) Color.White
                else MaterialTheme.colorScheme.onSurface
            OutlinedButton(
                onClick = { onPick(interval) },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(0.48f),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = container),
                contentPadding = PaddingValues(vertical = 16.dp),
            ) {
                Text(
                    text = interval.label(),
                    color = onContainer,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun FeedbackCard(
    correct: Boolean,
    correctInterval: Interval,
    chosenInterval: Interval?,
    onPlayDifference: () -> Unit,
    onNext: () -> Unit,
    isLast: Boolean,
) {
    val title = stringResource(if (correct) R.string.answer_correct else R.string.answer_incorrect)
    val accent = if (correct) Color(0xFF2E7D32) else Color(0xFFC62828)
    val neighbour = !correct && chosenInterval != null && correctInterval.isNeighbour(chosenInterval)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (correct) Icons.Filled.Check else Icons.Filled.Close,
                    contentDescription = null,
                    tint = accent,
                )
                Text(
                    text = "  $title",
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (!correct) {
                Spacer(Modifier.height(8.dp))
                val answerText = stringResource(R.string.correct_answer, correctInterval.label())
                Text(
                    text = if (neighbour) "$answerText — ${correctInterval.fullLabel()}" else answerText,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (neighbour) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onPlayDifference) {
                    Text(stringResource(R.string.play_difference))
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (isLast) R.string.title_results else R.string.next))
            }
        }
    }
}


