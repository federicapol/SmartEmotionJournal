package com.example.smartemotionjournal.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// From the best mood (5) to the worst (1)
val moodEmojis = mapOf(5 to "😄", 4 to "😊", 3 to "😐", 2 to "😔", 1 to "😡")

@Composable
fun MoodPicker(mood: Int?, onMoodChange: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        moodEmojis.forEach { (value, emoji) ->
            val color =
                if (value == mood) MaterialTheme.colorScheme.primaryContainer
                else Color.Transparent
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(color)
                    .clickable { onMoodChange(value) }
            ) {
                Text(emoji, fontSize = 32.sp)
            }
        }
    }
}
