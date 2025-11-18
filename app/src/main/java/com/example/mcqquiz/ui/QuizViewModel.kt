package com.example.mcqquiz.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcqquiz.data.Question
import com.example.mcqquiz.data.QuizRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface QuizUiState {
    object Loading: QuizUiState
    data class Active(
        val questions: List<Question>,
        val currentIndex: Int,
        val selectedIndex: Int? = null,
        val revealAnswer: Boolean = false,
        val correctCount: Int = 0,
        val skippedCount: Int = 0,
        val currentStreak: Int = 0,
        val highestStreak: Int = 0
    ): QuizUiState
    data class Finished(
        val questions: List<Question>,
        val correctCount: Int,
        val skippedCount: Int,
        val highestStreak: Int
    ): QuizUiState
    data class Error(val message: String): QuizUiState
}

class QuizViewModel(app: Application): AndroidViewModel(app) {
    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState

    init { load() }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = QuizUiState.Loading
            val list = QuizRepository.fetchQuestions()
            if (list.isEmpty()) {
                _uiState.value = QuizUiState.Error("Failed to load remote questions. Check network and Retry.")
            } else {
                _uiState.value = QuizUiState.Active(questions = list, currentIndex = 0)
            }
        }
    }

    fun retry() = load()

    fun selectOption(index: Int) {
        val s = _uiState.value as? QuizUiState.Active ?: return
        if (s.revealAnswer) return
        val correct = index == s.questions[s.currentIndex].answerIndex
        val newCorrect = s.correctCount + if (correct) 1 else 0
        val newStreak = if (correct) s.currentStreak + 1 else 0
        val newHighest = maxOf(s.highestStreak, newStreak)
        _uiState.value = s.copy(selectedIndex = index, revealAnswer = true, correctCount = newCorrect, currentStreak = newStreak, highestStreak = newHighest)
        viewModelScope.launch {
            delay(2000)
            advance()
        }
    }

    fun skip() {
        val s = _uiState.value as? QuizUiState.Active ?: return
        _uiState.value = s.copy(skippedCount = s.skippedCount + 1)
        advance()
    }

    private fun advance() {
        val s = _uiState.value as? QuizUiState.Active ?: return
        val next = s.currentIndex + 1
        if (next >= s.questions.size) {
            _uiState.value = QuizUiState.Finished(s.questions, s.correctCount, s.skippedCount, s.highestStreak)
        } else {
            _uiState.value = s.copy(currentIndex = next, selectedIndex = null, revealAnswer = false)
        }
    }

    fun restart() {
        load() // always re-fetch remote to avoid stale data
    }
}
