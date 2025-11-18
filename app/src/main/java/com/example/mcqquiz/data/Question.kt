package com.example.mcqquiz.data

data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val answerIndex: Int
) {
    val correctAnswer: String get() = options[answerIndex]
}
