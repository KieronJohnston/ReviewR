package com.example.reviewr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reviewr.data.Entry
import com.example.reviewr.data.MediaType

// Entry card (one row in My List)
@Composable
fun EntryCard(entry: Entry, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(120.dp)) {

            // Cover
            CoverTile(
                title = entry.title,
                modifier = Modifier.width(84.dp).fillMaxHeight()
            )

            // Details
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Title and status
                Column {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.status.label(entry.type),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Rating
                StarRating(rating = entry.rating)

                // Progress
                EntryProgress(entry = entry)
            }
        }
    }
}

// Progress (episodes for anime, hours for games)
@Composable
private fun EntryProgress(entry: Entry) {
    when (entry.type) {
        MediaType.ANIME -> {
            val total = entry.totalEpisodes
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = {
                        if (total != null && total > 0) entry.episodesWatched / total.toFloat() else 0f
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${entry.episodesWatched} / ${total ?: "?"} ep",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        MediaType.GAME -> Text(
            text = "${entry.hoursPlayed} hrs played",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MediaType.MOVIE -> Unit
    }
}

// Cover tile (first letter on a colour, until cover pictures come in Step 4)
private val tileColours = listOf(
    Color(0xFF5B3FA8),
    Color(0xFF7A3E9D),
    Color(0xFF3F51A8),
    Color(0xFF2E7D7A),
    Color(0xFFA8456B),
    Color(0xFF8A6D2E)
)

@Composable
private fun CoverTile(title: String, modifier: Modifier = Modifier) {
    val colour = tileColours[(title.hashCode() and Int.MAX_VALUE) % tileColours.size]
    Box(
        modifier = modifier.background(colour),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title.firstOrNull()?.uppercase() ?: "?",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
