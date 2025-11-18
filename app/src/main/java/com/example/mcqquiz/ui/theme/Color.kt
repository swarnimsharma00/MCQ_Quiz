package com.example.mcqquiz.ui.theme

import androidx.compose.ui.graphics.Color

// Base palette
val QuizBackgroundDark = Color(0xFF000000) // Pure black screen background per spec
val QuizSurfaceDark = Color(0xFF1C1F22)
val QuizSurfaceVariantDark = Color(0xFF252A2E) // Option / Skip backgrounds
val QuizAccent = Color(0xFF9BB9FF) // Accent (unused in strict spec but retained)
val QuizCorrect = Color(0xFF35A853) // Selected Option Background (Correct)
val QuizWrong = Color(0xFFB8251A) // Wrong answer background (red)
val QuizDisabled = Color(0xFF3A3F44) // Progress track / inactive flames
val QuizTextLightGrey = Color(0xFFB0B5BA) // Unselected Option Text / inactive icon text
val QuizPureWhite = Color(0xFFFFFFFF) // White text / progress fill

// Light theme colors (unused for provided dark spec but kept for completeness)
val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)
