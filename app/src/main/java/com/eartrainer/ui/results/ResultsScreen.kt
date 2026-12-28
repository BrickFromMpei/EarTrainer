package com.eartrainer.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.eartrainer.R
import com.eartrainer.data.model.LevelsCatalog
import com.eartrainer.data.model.SessionSummary
import com.eartrainer.ui.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    onRetry: (Int) -> Unit,
    onDone: () -> Unit,
) {
    val summary: SessionSummary? = ResultsHolder.last
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.title_results)) }) }) { padding ->
        if (summary == null) {
            Column(Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text(stringResource(R.string.no_data))
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = onDone) { Text(stringResource(R.string.to_levels)) }
            }
            return@Scaffold
        }

        val level = LevelsCatalog.get(summary.levelId)
        val passText = stringResource(if (summary.passed) R.string.passed else R.string.not_passed)
        val passColor = if (summary.passed) Color(0xFF2E7D32) else Color(0xFFC62828)

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(passText, color = passColor, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            // Звёзды
            Row {
                for (i in 1..3) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (i <= summary.stars) Color(0xFFFFC107) else Color.LightGray,
                        modifier = Modifier.height(40.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(16.dp)) {
                    StatLine(
                        stringResource(R.string.stat_accuracy),
                        stringResource(
                            R.string.stat_accuracy_value,
                            (summary.accuracy * 100).toInt(),
                            if (level != null) (level.threshold * 100).toInt() else 0,
                        ),
                    )
                    StatLine(
                        stringResource(R.string.stat_correct),
                        stringResource(R.string.stat_correct_value, summary.correct, summary.total),
                    )
                    StatLine(stringResource(R.string.stat_streak), summary.maxStreak.toString())
                    StatLine(
                        stringResource(R.string.stat_avg_time),
                        stringResource(R.string.stat_avg_time_value, summary.avgTimeMs),
                    )
                }
            }

            if (summary.topConfusions.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.common_confusions), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                summary.topConfusions.forEach { c ->
                    Text(
                        text = stringResource(
                            R.string.confusion_line,
                            c.played.label(),
                            c.chosen.label(),
                            c.count,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(onClick = { onRetry(summary.levelId) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.retry))
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.to_levels))
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold)
    }
}
