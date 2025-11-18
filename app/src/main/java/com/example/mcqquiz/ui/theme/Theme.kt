package com.example.mcqquiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = QuizAccent,
    secondary = QuizCorrect,
    tertiary = QuizWrong,
    background = QuizBackgroundDark,
    surface = QuizSurfaceDark,
    surfaceVariant = QuizSurfaceVariantDark,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFE6E8EA),
    onSurface = Color(0xFFE6E8EA)
)

@Composable
fun MCQQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}