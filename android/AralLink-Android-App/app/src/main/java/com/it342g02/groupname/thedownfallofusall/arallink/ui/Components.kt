package com.it342g02.groupname.thedownfallofusall.arallink.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.it342g02.groupname.thedownfallofusall.arallink.domain.Prompt
import com.it342g02.groupname.thedownfallofusall.arallink.domain.parsePrompt

@Composable
fun Brand(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Purple),
            contentAlignment = Alignment.Center,
        ) {
            Text("\u2211", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }
        Column {
            Text("arallink.", style = MaterialTheme.typography.titleLarge)
            Text("FOR NUMBERS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A message the screen reader announces as soon as it appears. */
@Composable
fun MessageCard(message: String, modifier: Modifier = Modifier, isError: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        colors = CardDefaults.cardColors(
            containerColor = if (isError) colors.errorContainer else colors.secondaryContainer,
        ),
    ) {
        Text(
            message,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isError) colors.onErrorContainer else colors.onSecondaryContainer,
        )
    }
}

@Composable
fun ErrorWithRetry(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MessageCard(message)
        Button(onClick = onRetry) { Text("Try again") }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

/** A picture of the sum, so a Grade 1 pupil can count instead of only reading numbers. */
@Composable
fun VisualPrompt(expression: String, modifier: Modifier = Modifier) {
    val prompt = parsePrompt(expression) ?: return
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (prompt) {
            is Prompt.Add -> {
                DotGroup(total = prompt.first, taken = 0, color = Purple)
                Text("+", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                DotGroup(total = prompt.second, taken = 0, color = Green)
            }
            is Prompt.Take -> DotGroup(total = prompt.first, taken = prompt.second, color = Purple)
        }
    }
}

/** Counters in rows of five. The last `taken` counters are faded and crossed out. */
@Composable
private fun DotGroup(total: Int, taken: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        (0 until total).chunked(5).forEach { rowIndexes ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                rowIndexes.forEach { index ->
                    val gone = index >= total - taken
                    val dotColor = if (gone) color.copy(alpha = 0.28f) else color
                    Box(
                        Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .drawBehind {
                                if (gone) {
                                    drawLine(
                                        color = color,
                                        start = Offset(0f, size.height),
                                        end = Offset(size.width, 0f),
                                        strokeWidth = 3f,
                                    )
                                }
                            },
                    )
                }
            }
        }
    }
}
