package com.example.mcqquiz.ui.screens

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mcqquiz.data.Question
import com.example.mcqquiz.ui.components.FullWidthProgress
import com.example.mcqquiz.ui.components.OptionChip
import com.example.mcqquiz.ui.components.StreakIcons
import com.example.mcqquiz.ui.theme.QuizPureWhite
import com.example.mcqquiz.ui.theme.QuizSurfaceVariantDark

@Composable
fun QuizScreen(
    questions: List<Question>,
    index: Int,
    selectedIndex: Int?,
    reveal: Boolean,
    correctCount: Int,
    skippedCount: Int,
    currentStreak: Int,
    highestStreak: Int,
    onSelect: (Int) -> Unit,
    onSkip: () -> Unit
) {
    if (questions.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { androidx.compose.material3.CircularProgressIndicator() }
        return
    }
    val haptic = LocalHapticFeedback.current
    val q = questions[index]
    val previousStreak = remember { mutableStateOf(0) }
    LaunchedEffect(reveal) { if (reveal) previousStreak.value = currentStreak }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .pointerInput(index, reveal) { detectDragGestures { _, drag -> if (drag.x > 140f && !reveal) onSkip() } },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Extra space above title
        Spacer(Modifier.height(8.dp))
        // Centered Quiz title at very top
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Quiz", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = QuizPureWhite)
        }
        // Flame icon badge (lights up only at streak >=3)
        StreakIcons(current = currentStreak)
        // Streak message appears only when streak >=3 above question counter
        if (currentStreak >= 3) {
            Text("${currentStreak} questions streak achieved!!", style = MaterialTheme.typography.bodyMedium, color = QuizPureWhite, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
        // Added extra vertical space between icons (and optional message) and the question counter
        Spacer(Modifier.height(8.dp))
        // Question counter
        Text("Question ${index + 1} of ${questions.size}", style = MaterialTheme.typography.bodyMedium, color = QuizPureWhite)
        FullWidthProgress(current = index, total = questions.size, modifier = Modifier.fillMaxWidth())
        // Reduced spacing between progress bar and question text per user request (was 28.dp)
        Spacer(Modifier.height(12.dp))
        Text(q.text, style = MaterialTheme.typography.titleLarge, color = QuizPureWhite)
        // OPTIONS
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            q.options.forEachIndexed { i, opt ->
                OptionChip(
                    text = opt,
                    index = i,
                    correctIndex = q.answerIndex,
                    selectedIndex = selectedIndex,
                    reveal = reveal,
                    onSelect = { chosen ->
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                        onSelect(chosen)
                    }
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onSkip,
            enabled = !reveal,
            colors = ButtonDefaults.buttonColors(
                containerColor = QuizSurfaceVariantDark,
                contentColor = QuizPureWhite,
                disabledContainerColor = QuizSurfaceVariantDark.copy(alpha = 0.4f),
                disabledContentColor = QuizPureWhite.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Skip") }
        // Increased bottom space below skip button
        Spacer(Modifier.height(24.dp))
        Text("Correct: $correctCount | Skipped: $skippedCount", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
