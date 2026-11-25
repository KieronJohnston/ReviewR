package com.example.reviewr.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reviewr.data.Entry
import com.example.reviewr.data.MediaType
import com.example.reviewr.ui.components.AddOneButton
import com.example.reviewr.ui.components.CoverImage
import com.example.reviewr.ui.components.StarRating
import com.example.reviewr.ui.components.formatDate

// Details page
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    viewModel: DetailsViewModel = viewModel(factory = DetailsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val entry = uiState.entry
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        // Heading
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    entry?.let { current ->
                        IconButton(onClick = { onEdit(current.id) }) {
                            Icon(imageVector = Icons.Filled.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        // Entry not found (for example it was deleted)
        if (!uiState.isLoading && entry == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "This entry couldn't be found. It may have been deleted.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Entry details (nothing is shown while it loads)
        entry?.let { current ->
            EntryDetails(
                entry = current,
                onToggleFavourite = { viewModel.toggleFavourite(current) },
                onAddOne = { viewModel.addOne(current) },
                modifier = Modifier.padding(innerPadding)
            )

            // Delete confirmation
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete ${current.title}?") },
                    text = { Text("This can't be undone.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                viewModel.delete(current, onDeleted = onBack)
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) { Text("Delete") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}

// Everything about the entry
@Composable
private fun EntryDetails(
    entry: Entry,
    onToggleFavourite: () -> Unit,
    onAddOne: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typeName = entry.type.label.removeSuffix("s")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        // Cover banner
        CoverImage(
            coverPath = entry.coverUri,
            title = entry.title,
            modifier = Modifier.fillMaxWidth().height(280.dp)
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Title
            Column {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$typeName • ${entry.status.label(entry.type)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Rating
            Row(verticalAlignment = Alignment.CenterVertically) {
                StarRating(rating = entry.rating, starSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (entry.rating == 0f) "Not rated" else "${entry.rating} / 5",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Favourite (The Big 3)
            FavouriteButton(
                isFavourite = entry.isFavourite,
                typeName = typeName.lowercase(),
                onClick = onToggleFavourite
            )

            // Progress
            ProgressSection(entry = entry, onAddOne = onAddOne)

            // Date finished
            entry.dateFinished?.let { date ->
                InfoRow(label = "Finished", value = formatDate(date))
            }

            // Comment
            if (entry.comment.isNotBlank()) {
                SectionLabel("Comment")
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.comment,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

// Favourite button
@Composable
private fun FavouriteButton(isFavourite: Boolean, typeName: String, onClick: () -> Unit) {
    if (isFavourite) {
        FilledTonalButton(onClick = onClick) {
            Icon(imageVector = Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Your Big 3 $typeName")
        }
    } else {
        OutlinedButton(onClick = onClick) {
            Icon(imageVector = Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add to Big 3")
        }
    }
}

// Progress (episodes for anime, hours for games)
@Composable
private fun ProgressSection(entry: Entry, onAddOne: () -> Unit) {
    when (entry.type) {
        MediaType.ANIME -> {
            val total = entry.totalEpisodes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Episodes")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = {
                            if (total != null && total > 0) entry.episodesWatched / total.toFloat() else 0f
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${entry.episodesWatched} / ${total ?: "?"} ep",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    AddOneButton(
                        onClick = onAddOne,
                        enabled = total == null || entry.episodesWatched < total
                    )
                }
            }
        }
        MediaType.GAME -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Progress")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${entry.hoursPlayed} hrs played",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    AddOneButton(onClick = onAddOne)
                }
            }
        }
        MediaType.MOVIE -> Unit
    }
}

// Label and value on one line
@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

// Small heading above each section
@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
    )
}
