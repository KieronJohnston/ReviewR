package com.example.reviewr.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// Star rating (out of 5, with half stars)
@Composable
fun StarRating(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: TextUnit = 18.sp
) {
    Row(modifier = modifier) {
        for (star in 1..5) {
            // How full this star is: 0 = empty, 0.5 = half, 1 = full
            val fill = (rating - (star - 1)).coerceIn(0f, 1f)

            Box {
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
    }
}
