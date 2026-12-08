package com.it342g02.groupname.thedownfallofusall.arallink.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.it342g02.groupname.thedownfallofusall.arallink.domain.badgeDescription
import com.it342g02.groupname.thedownfallofusall.arallink.domain.badgeTitle
import com.it342g02.groupname.thedownfallofusall.arallink.viewmodel.LearningState

/** Stars, accuracy and badges, read from the same database the teacher sees on the website. */
@Composable
fun ProgressScreen(state: LearningState, onRefresh: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("Your progress", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Every practice is saved for your teacher.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            TextButton(onClick = onRefresh) { Text("Refresh") }
        }

        val progress = state.progress
        val error = state.error
        when {
            progress == null && state.loading -> Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            progress == null -> ErrorWithRetry(error ?: "Your progress could not be loaded.", onRefresh)
            else -> {
                if (error != null) MessageCard(error)
                Card(colors = CardDefaults.cardColors(containerColor = colors.primary), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TOTAL STARS", style = MaterialTheme.typography.labelMedium, color = colors.onPrimary)
                        Text("\u2726 ${progress.stars}", style = MaterialTheme.typography.headlineMedium, color = colors.onPrimary)
                        Text("Each star is a question you got right.", style = MaterialTheme.typography.bodyMedium, color = colors.onPrimary)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("ACCURACY", "${progress.accuracy}%", Modifier.weight(1f))
                    StatCard("PRACTICES", "${progress.sessions}", Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("LESSONS DONE", "${progress.lessonsCompleted} of ${state.lessons.size}", Modifier.weight(1f))
                    StatCard("CORRECT", "${progress.correct} of ${progress.questions}", Modifier.weight(1f))
                }

                Text("Badges", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
                if (progress.badges.isEmpty()) {
                    Text(
                        "Finish 5 practices to earn your first badge.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                } else {
                    progress.badges.forEach { badge ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer),
                            border = BorderStroke(1.dp, colors.outline),
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("\u2726 ${badgeTitle(badge.id)}", style = MaterialTheme.typography.titleMedium, color = colors.onTertiaryContainer)
                                Text(badgeDescription(badge.id), style = MaterialTheme.typography.bodyMedium, color = colors.onTertiaryContainer)
                            }
                        }
                    }
                }
            }
        }
    }
}
