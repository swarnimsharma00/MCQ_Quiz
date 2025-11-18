package com.example.mcqquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mcqquiz.ui.QuizUiState
import com.example.mcqquiz.ui.QuizViewModel
import com.example.mcqquiz.ui.screens.QuizScreen
import com.example.mcqquiz.ui.screens.ResultScreen
import com.example.mcqquiz.ui.theme.MCQQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MCQQuizRoot() }
    }
}

@Composable
fun MCQQuizRoot(vm: QuizViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    MCQQuizTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val contentModifier = Modifier.padding(innerPadding).fillMaxSize()
            when (state) {
                is QuizUiState.Loading -> Box(contentModifier, contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is QuizUiState.Error -> Box(contentModifier, contentAlignment = Alignment.Center) {
                    val msg = (state as QuizUiState.Error).message
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(msg, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.size(12.dp))
                        Button(onClick = { vm.retry() }) { Text("Retry") }
                    }
                }
                is QuizUiState.Active -> {
                    val s = state as QuizUiState.Active
                    QuizScreen(
                        questions = s.questions,
                        index = s.currentIndex,
                        selectedIndex = s.selectedIndex,
                        reveal = s.revealAnswer,
                        correctCount = s.correctCount,
                        skippedCount = s.skippedCount,
                        currentStreak = s.currentStreak,
                        highestStreak = s.highestStreak,
                        onSelect = { vm.selectOption(it) },
                        onSkip = { vm.skip() }
                    )
                }
                is QuizUiState.Finished -> {
                    val f = state as QuizUiState.Finished
                    ResultScreen(
                        total = f.questions.size,
                        correct = f.correctCount,
                        skipped = f.skippedCount,
                        highestStreak = f.highestStreak,
                        onRestart = { vm.restart() },
                        onClose = { vm.restart() }
                    )
                }
            }
        }
    }
}