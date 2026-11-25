package com.example.reviewr.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.reviewr.data.Entry
import com.example.reviewr.data.MediaType
import com.example.reviewr.data.TypeStats
import com.example.reviewr.ui.components.CoverImage
import com.example.reviewr.ui.components.StarRating
import java.io.File
import java.util.Locale

// Profile page
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onOpenSettings: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val name = uiState.name
    val photoPath = uiState.photoPath
    val favourites = uiState.favourites

    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        // Heading
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(imageVector = Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Photo and name
            Avatar(photo = photoPath?.let { File(it) }, name = name, size = 110.dp)
            Text(
                text = name.ifBlank { "Your name" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Edit profile button
            OutlinedButton(onClick = { showEditDialog = true }) {
                Text("Edit profile")
            }

            // Stats
            StatsSection(stats = uiState.stats)

            // The Big 3
            Big3Section(
                favourites = favourites,
                onSlotClick = viewModel::openPicker
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // Edit profile pop-up
    if (showEditDialog) {
        EditProfileDialog(
            currentName = name,
            currentPhotoPath = photoPath,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newPhoto, removePhoto ->
                viewModel.saveProfile(newName, newPhoto, removePhoto)
                showEditDialog = false
            }
        )
    }

    // Big 3 picker pop-up
    uiState.picker.type?.let { type ->
        Big3PickerDialog(
            type = type,
            entries = uiState.picker.entries,
            current = favourites.firstOrNull { it.type == type },
            onChoose = viewModel::chooseFavourite,
            onRemove = viewModel::removeFavourite,
            onDismiss = viewModel::closePicker
        )
    }
}

// Round profile photo (shows initials if there's no photo)
@Composable
private fun Avatar(photo: Any?, name: String, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (photo != null) {
            AsyncImage(
                model = photo,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials(name),
                fontSize = (size.value / 2.6f).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

// First letters of the first two words, e.g. "Kieron Johnston" -> "KJ"
private fun initials(name: String): String =
    name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

// Stats
@Composable
private fun StatsSection(stats: List<TypeStats>) {
    fun statsFor(type: MediaType) = stats.firstOrNull { it.type == type }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        // Count per type
        Row(modifier = Modifier.fillMaxWidth()) {
            MediaType.entries.forEach { type ->
                StatBlock(
                    value = (statsFor(type)?.entryCount ?: 0).toString(),
                    label = type.label,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Average rating per type
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionLabel("Average rating")
                MediaType.entries.forEach { type ->
                    val average = statsFor(type)?.avgRating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = type.label, modifier = Modifier.weight(1f))
                        StarRating(rating = average ?: 0f, starSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = average?.let { String.format(Locale.UK, "%.1f", it) } ?: "-",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.width(28.dp)
                        )
                    }
                }
            }
        }

        // Totals watched and played
        Row(modifier = Modifier.fillMaxWidth()) {
            StatBlock(
                value = (statsFor(MediaType.ANIME)?.episodesWatched ?: 0).toString(),
                label = "Episodes watched",
                modifier = Modifier.weight(1f)
            )
            StatBlock(
                value = (statsFor(MediaType.GAME)?.hoursPlayed ?: 0).toString(),
                label = "Hours played",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// One number with a label under it
@Composable
private fun StatBlock(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// The Big 3 (one anime, one game, one movie)
@Composable
private fun Big3Section(favourites: List<Entry>, onSlotClick: (MediaType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "The Big 3",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MediaType.entries.forEach { type ->
                Big3Slot(
                    type = type,
                    entry = favourites.firstOrNull { it.type == type },
                    onClick = { onSlotClick(type) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// One Big 3 slot (cover if chosen, dashed box with + if empty)
@Composable
private fun Big3Slot(type: MediaType, entry: Entry?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    val dashColour = MaterialTheme.colorScheme.primary

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .then(if (entry == null) Modifier.dashedBorder(dashColour) else Modifier)
                .clip(shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (entry != null) {
                CoverImage(coverPath = entry.coverUri, title = entry.title, modifier = Modifier.fillMaxSize())
            } else {
                Text(text = "+", fontSize = 36.sp, color = dashColour)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry?.title ?: type.label.removeSuffix("s"),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Dashed outline for empty slots
private fun Modifier.dashedBorder(colour: Color): Modifier = drawBehind {
    drawRoundRect(
        color = colour,
        style = Stroke(
            width = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
        ),
        cornerRadius = CornerRadius(12.dp.toPx())
    )
}

// Big 3 picker (choose from your list)
@Composable
private fun Big3PickerDialog(
    type: MediaType,
    entries: List<Entry>,
    current: Entry?,
    onChoose: (Entry) -> Unit,
    onRemove: (Entry) -> Unit,
    onDismiss: () -> Unit
) {
    val typeName = type.label.removeSuffix("s").lowercase()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose your Big 3 $typeName") },
        text = {
            if (entries.isEmpty()) {
                Text("No ${type.label.lowercase()} in your list yet. Add some from My List first.")
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(entries, key = { it.id }) { entry ->
                        PickerRow(entry = entry, onClick = { onChoose(entry) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = {
            if (current != null) {
                TextButton(onClick = { onRemove(current) }) { Text("Remove") }
            }
        }
    )
}

// One row in the picker
@Composable
private fun PickerRow(entry: Entry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverImage(
            coverPath = entry.coverUri,
            title = entry.title,
            modifier = Modifier
                .size(width = 40.dp, height = 56.dp)
                .clip(RoundedCornerShape(6.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = entry.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            StarRating(rating = entry.rating, starSize = 14.sp)
        }
        if (entry.isFavourite) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = "Current favourite",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// Edit profile pop-up
@Composable
private fun EditProfileDialog(
    currentName: String,
    currentPhotoPath: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, newPhoto: Uri?, removePhoto: Boolean) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(currentName) }
    var newPhoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    var removePhoto by rememberSaveable { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            newPhoto = uri
            removePhoto = false
        }
    }

    // What the circle shows right now (new pick, saved photo, or nothing)
    val shownPhoto: Any? = newPhoto ?: if (removePhoto) null else currentPhotoPath?.let { File(it) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit profile") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Photo
                Avatar(
                    photo = shownPhoto,
                    name = name,
                    size = 96.dp,
                    modifier = Modifier.clickable {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                Row {
                    TextButton(onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text("Change photo") }
                    if (shownPhoto != null) {
                        TextButton(onClick = {
                            newPhoto = null
                            removePhoto = true
                        }) { Text("Remove") }
                    }
                }

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, newPhoto, removePhoto) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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
