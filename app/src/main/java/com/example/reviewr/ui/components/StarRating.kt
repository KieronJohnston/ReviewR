package com.example.reviewr.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Star rating (shows the stars, can't be changed)
@Composable
fun StarRating(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: TextUnit = 18.sp
) {
    Row(modifier = modifier) {
        for (star in 1..5) {
            Star(fill = starFill(rating, star), starSize = starSize)
        }
    }
}

// Star rating input (tap the stars or drag the slider)
@Composable
fun StarRatingInput(
    rating: Float,
    onRatingChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnRatingChange by rememberUpdatedState(onRatingChange)

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {

        // Tappable stars
        Row(verticalAlignment = Alignment.CenterVertically) {
            for (star in 1..5) {
                Star(
                    fill = starFill(rating, star),
                    starSize = 40.sp,
                    modifier = Modifier.pointerInput(star) {
                        detectTapGestures { tap ->
                            // Left half of a star = half star, right half = full star
                            val tappedLeftHalf = tap.x < size.width / 2
                            currentOnRatingChange(if (tappedLeftHalf) star - 0.5f else star.toFloat())
                        }
                    }
                )
            }
        }

        // Rating as text
        Text(
            text = if (rating == 0f) "Not rated" else "$rating / 5",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Slider (0 to 5 in half steps)
        Slider(
            value = rating,
            onValueChange = { currentOnRatingChange((it * 2).roundToInt() / 2f) },
            valueRange = 0f..5f,
            steps = 9
        )
    }
}

// How full one star is: 0 = empty, 0.5 = half, 1 = full
private fun starFill(rating: Float, star: Int): Float =
    (rating - (star - 1)).coerceIn(0f, 1f)

// Single star
@Composable
private fun Star(fill: Float, starSize: TextUnit, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        // Empty star
        Text(
            text = "★",
            fontSize = starSize,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        )

        // Filled part
        if (fill > 0f) {
            Text(
                text = "★",
                fontSize = starSize,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.drawWithContent {
                    clipRect(right = size.width * fill) {
                        this@drawWithContent.drawContent()
                    }
                }
            )
        }
    }
}
