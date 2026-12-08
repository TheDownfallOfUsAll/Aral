package com.it342g02.groupname.thedownfallofusall.arallink.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.it342g02.groupname.thedownfallofusall.arallink.data.LessonDto
import com.it342g02.groupname.thedownfallofusall.arallink.domain.firstName
import com.it342g02.groupname.thedownfallofusall.arallink.domain.isLocked
import com.it342g02.groupname.thedownfallofusall.arallink.domain.topicLabel
import com.it342g02.groupname.thedownfallofusall.arallink.viewmodel.LearningState

/** The student's lessons, loaded from the website. A lesson unlocks when the one before it is finished. */
@Composable
fun LessonsScreen(
    studentName: String,
    classroomName: String,
    state: LearningState,
    onOpenLesson: (LessonDto) -> Unit,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Hi, ${firstName(studentName)}!", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        classroomName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onSignOut) { Text("Sign out") }
            }
        }
        val error = state.error
        when {
            state.loading -> item {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            error != null && state.lessons.isEmpty() -> item { ErrorWithRetry(error, onRefresh) }
            else -> {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("STARS", "\u2726 ${state.progress?.stars ?: 0}", Modifier.weight(1f))
                        StatCard(
                            "LESSONS DONE",
                            "${state.progress?.lessonsCompleted ?: 0} of ${state.lessons.size}",
                            Modifier.weight(1f),
                        )
                    }
                }
                if (error != null) item { MessageCard(error) }
                itemsIndexed(state.lessons, key = { _, lesson -> lesson.id }) { index, lesson ->
                    LessonCard(lesson, locked = isLocked(state.lessons, index), onClick = { onOpenLesson(lesson) })
                }
            }
        }
    }
}

@Composable
private fun LessonCard(lesson: LessonDto, locked: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = !locked,
        modifier = Modifier.fillMaxWidth().alpha(if (locked) 0.6f else 1f),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    topicLabel(lesson.topic),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (locked) Icon(Icons.Filled.Lock, contentDescription = "Locked", Modifier.size(18.dp))
            }
            Text(lesson.title, style = MaterialTheme.typography.titleLarge)
            Text(lesson.guide, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LinearProgressIndicator(
                    progress = { lesson.progress.coerceIn(0, 100) / 100f },
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Text("${lesson.progress}%", style = MaterialTheme.typography.labelMedium)
            }
            Text(
                when {
                    locked -> "Finish the lesson before this one to unlock it."
                    lesson.progress >= 100 -> "Practise again"
                    else -> "Start"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
            )
        }
    }
}
