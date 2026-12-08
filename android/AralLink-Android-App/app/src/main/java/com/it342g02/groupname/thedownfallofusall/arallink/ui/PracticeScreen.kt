package com.it342g02.groupname.thedownfallofusall.arallink.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.it342g02.groupname.thedownfallofusall.arallink.domain.nextUnlockedLesson
import com.it342g02.groupname.thedownfallofusall.arallink.domain.prettyExpression
import com.it342g02.groupname.thedownfallofusall.arallink.domain.topicLabel
import com.it342g02.groupname.thedownfallofusall.arallink.viewmodel.LearningViewModel

/** One lesson question: look at the picture, pick an answer, and get feedback straight from the website. */
@Composable
fun PracticeScreen(viewModel: LearningViewModel, onBack: () -> Unit) {
    val practice by viewModel.practice.collectAsState()
    val learning by viewModel.state.collectAsState()
    val lesson = practice.lesson
    if (lesson == null) {
        // Nothing is open (for example the app was restarted): go back to the lessons.
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val result = practice.result
    val next = nextUnlockedLesson(learning.lessons, lesson.id)
    val colors = MaterialTheme.colorScheme

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, Modifier.size(18.dp))
            Text("  Back to lessons")
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(topicLabel(lesson.topic).uppercase(), style = MaterialTheme.typography.labelMedium, color = colors.primary)
            Text(lesson.title, style = MaterialTheme.typography.headlineMedium)
        }
        Card(colors = CardDefaults.cardColors(containerColor = colors.primaryContainer), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("HOW TO THINK ABOUT IT", style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer)
                Text(lesson.guide, style = MaterialTheme.typography.bodyLarge, color = colors.onPrimaryContainer)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.outline),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                VisualPrompt(lesson.question)
                Text(
                    "${prettyExpression(lesson.question)} = ?",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 40.sp),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            lesson.choices.forEach { choice ->
                val selected = practice.selected == choice
                val isAnswer = result != null && choice == result.answer
                val isWrongPick = result != null && selected && !result.correct
                val fill = when {
                    isAnswer -> colors.secondaryContainer
                    isWrongPick -> colors.errorContainer
                    selected -> colors.primaryContainer
                    else -> colors.surface
                }
                val line = when {
                    isAnswer -> colors.secondary
                    isWrongPick -> colors.error
                    selected -> colors.primary
                    else -> colors.outline
                }
                Box(
                    Modifier
                        .weight(1f)
                        .height(76.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(fill)
                        .border(2.dp, line, RoundedCornerShape(18.dp))
                        .selectable(
                            selected = selected,
                            enabled = result == null && !practice.submitting,
                            role = Role.RadioButton,
                            onClick = { viewModel.select(choice) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$choice", style = MaterialTheme.typography.headlineSmall)
                }
            }
        }

        practice.error?.let { MessageCard(it) }

        if (result == null) {
            Button(
                onClick = { viewModel.submit() },
                enabled = practice.selected != null && !practice.submitting,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (practice.submitting) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = colors.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Check answer")
                }
            }
        } else {
            MessageCard(
                message = if (result.correct) {
                    "That\u2019s right! You\u2019re a number star. \u2728\n${result.explanation}"
                } else {
                    "Good try! ${prettyExpression(result.expression)} equals ${result.answer}.\n${result.explanation}"
                },
                isError = !result.correct,
            )
            if (!result.correct) {
                Button(onClick = { viewModel.tryAgain() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Try again")
                }
            } else if (next != null) {
                Button(
                    onClick = { viewModel.openLesson(next) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text("Next lesson: ${next.title}") }
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Back to lessons")
            }
        }
    }
}
