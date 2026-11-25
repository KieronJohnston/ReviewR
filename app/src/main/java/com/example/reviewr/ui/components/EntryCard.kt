package com.example.reviewr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.reviewr.data.Entry
import com.example.reviewr.data.MediaType
import java.io.File

// Entry card (one row in My List)
@Composable
fun EntryCard(
    entry: Entry,
    onClick: () -> Unit,
    onAddOne: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(136.dp)) {

            // Cover
            CoverImage(
                coverPath = entry.coverUri,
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
                EntryProgress(entry = entry, onAddOne = onAddOne)
            }
        }
    }
}

// Progress (episodes for anime, hours for games)
@Composable
private fun EntryProgress(entry: Entry, onAddOne: () -> Unit) {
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
                Spacer(modifier = Modifier.width(8.dp))
                AddOneButton(
                    onClick = onAddOne,
                    enabled = total == null || entry.episodesWatched < total
                )
            }
        }
        MediaType.GAME -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${entry.hoursPlayed} hrs played",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                AddOneButton(onClick = onAddOne)
            }
        }
        MediaType.MOVIE -> Unit
    }
}

// Quick +1 button
@Composable
fun AddOneButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        modifier = modifier.height(30.dp)
    ) {
        Text(text = "+1", style = MaterialTheme.typography.labelLarge)
    }
}

// Cover image (the picked picture, or a letter tile if there isn't one)
@Composable
fun CoverImage(coverPath: String?, title: String, modifier: Modifier = Modifier) {
    if (coverPath != null) {
        AsyncImage(
            model = File(coverPath),
            contentDescription = "Cover for $title",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        CoverTile(title = title, modifier = modifier)
    }
}

// Letter tile (first letter of the title on a colour)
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
