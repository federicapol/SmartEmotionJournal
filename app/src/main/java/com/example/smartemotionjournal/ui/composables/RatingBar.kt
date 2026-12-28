package com.example.smartemotionjournal.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private const val MAX_RATING = 10

@Composable
fun RatingBar(rating: Int?, onRatingChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth()) {
        for (value in 1..MAX_RATING) {
            val isFilled = rating != null && value <= rating
            Icon(
                if (isFilled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                "$value su $MAX_RATING",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { onRatingChange(value) }
            )
        }
    }
}
