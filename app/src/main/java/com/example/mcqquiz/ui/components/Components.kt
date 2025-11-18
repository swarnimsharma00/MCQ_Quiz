package com.example.mcqquiz.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mcqquiz.R
import com.example.mcqquiz.ui.theme.*

@Composable
fun OptionChip(
    text: String,
    index: Int,
    correctIndex: Int,
    selectedIndex: Int?,
    reveal: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Background per spec
    val bgTarget = when {
        !reveal -> QuizSurfaceVariantDark
        index == correctIndex -> QuizCorrect
        selectedIndex == index && index != correctIndex -> QuizWrong
        else -> QuizSurfaceVariantDark
    }
    val animatedColor by animateColorAsState(bgTarget, label = "chipColor")

    // Text color per spec
    val textColor = when {
        !reveal -> QuizTextLightGrey
        index == correctIndex -> QuizPureWhite
        selectedIndex == index && index != correctIndex -> QuizPureWhite
        else -> QuizTextLightGrey
    }

    val cd = buildString {
        append("Option $text, ")
        if (!reveal) append("tap to select") else if (index == correctIndex) append("correct answer") else if (selectedIndex == index) append("your selection, incorrect") else append("unselected")
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(animatedColor)
            .clickable(enabled = !reveal) { onSelect(index) }
            .semantics { contentDescription = cd }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = textColor)
    }
}

@Composable
private fun FlameIcon(active: Boolean, modifier: Modifier = Modifier.size(32.dp)) {
    val painter = painterResource(id = if (active) R.drawable.flame_active else R.drawable.flame_inactive)
    Image(painter = painter, contentDescription = if (active) "Active streak" else "Inactive streak", modifier = modifier)
}

@Composable
fun StreakIcons(current: Int, modifier: Modifier = Modifier) {
    // Show 4 flames. Activate progressively starting at streak >=3.
    val activeCount = if (current >= 3) (current - 2).coerceAtMost(4) else 0
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween, // first & last at ends, equal space between
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { idx -> FlameIcon(active = idx < activeCount) }
    }
}

@Composable
fun FullWidthProgress(current: Int, total: Int, modifier: Modifier = Modifier) {
    val progressTarget = (current + 1f) / total.toFloat()
    val animatedProgress by animateFloatAsState(progressTarget, label = "progress")
    Box(
        modifier = modifier
            .height(10.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(QuizDisabled)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .background(QuizPureWhite)
        )
    }
}
