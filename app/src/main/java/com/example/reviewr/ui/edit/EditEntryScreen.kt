package com.example.reviewr.ui.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.reviewr.data.EntryStatus
import com.example.reviewr.data.MediaType
import com.example.reviewr.data.network.JikanAnime
import com.example.reviewr.ui.components.CoverImage
import com.example.reviewr.ui.components.StarRatingInput
import com.example.reviewr.ui.components.formatDate

// Add / Edit page
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEntryScreen(
    onBack: () -> Unit,
    viewModel: EditEntryViewModel = viewModel(factory = EditEntryViewModel.Factory)
) {
    val state = viewModel.uiState
    val typeName = state.type.label.removeSuffix("s").lowercase()

    Scaffold(
        // Heading
        topBar = {
            TopAppBar(
                title = { Text(if (state.isNew) "Add $typeName" else "Edit $typeName") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.save(onSaved = onBack) },
                        enabled = state.canSave
                    ) {
                        Text("Save")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Search MyAnimeList (only when adding an anime)
            if (state.isNew && state.type == MediaType.ANIME) {
                AnimeSearchSection(
                    query = viewModel.searchQuery,
                    searchState = viewModel.searchState,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSearch = viewModel::search,
                    onResultClick = viewModel::chooseSearchResult
                )
            }

            // Cover picture
            CoverPicker(
                coverPath = state.coverPath,
                title = state.title,
                onPicked = viewModel::setCover,
                onRemove = viewModel::removeCover
            )

            // Title
            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::setTitle,
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Type
            SectionLabel("Type")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                MediaType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = state.type == type,
                        onClick = { viewModel.setType(type) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = MediaType.entries.size)
                    ) {
                        Text(type.label)
                    }
                }
            }

            // Status
            SectionLabel("Status")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EntryStatus.optionsFor(state.type).forEach { status ->
                    FilterChip(
                        selected = state.status == status,
                        onClick = { viewModel.setStatus(status) },
                        label = { Text(status.label(state.type)) }
                    )
                }
            }

            // Date finished (only when Completed)
            if (state.status == EntryStatus.COMPLETED) {
                DateFinishedField(
                    dateFinished = state.dateFinished,
                    onDatePicked = viewModel::setDateFinished
                )
            }

            // Rating
            SectionLabel("Rating")
            StarRatingInput(
                rating = state.rating,
                onRatingChange = viewModel::setRating,
                modifier = Modifier.fillMaxWidth()
            )

            // Progress
            when (state.type) {
                MediaType.ANIME -> {
                    SectionLabel("Episodes")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberField(
                            label = "Watched",
                            value = state.episodesWatched,
                            onValueChange = viewModel::setEpisodesWatched,
                            modifier = Modifier.weight(1f)
                        )
                        NumberField(
                            label = "Total",
                            value = state.totalEpisodes,
                            onValueChange = viewModel::setTotalEpisodes,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                MediaType.GAME -> {
                    SectionLabel("Progress")
                    NumberField(
                        label = "Hours played",
                        value = state.hoursPlayed,
                        onValueChange = viewModel::setHoursPlayed,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                MediaType.MOVIE -> Unit
            }

            // Comment
            OutlinedTextField(
                value = state.comment,
                onValueChange = viewModel::setComment,
                label = { Text("Comment") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// Cover picker (opens the phone's photo picker)
@Composable
private fun CoverPicker(
    coverPath: String?,
    title: String,
    onPicked: (android.net.Uri) -> Unit,
    onRemove: () -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPicked(uri)
    }

    fun openPicker() {
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        CoverImage(
            coverPath = coverPath,
            title = title.ifBlank { "+" },
            modifier = Modifier
                .size(width = 100.dp, height = 140.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { openPicker() }
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            OutlinedButton(onClick = { openPicker() }) {
                Text(if (coverPath == null) "Add cover" else "Change cover")
            }
            if (coverPath != null) {
                TextButton(onClick = onRemove) { Text("Remove cover") }
            }
        }
    }
}

// Date finished (tap to open a calendar)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateFinishedField(dateFinished: Long?, onDatePicked: (Long) -> Unit) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    SectionLabel("Date finished")
    OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
        Text(dateFinished?.let { formatDate(it) } ?: "Pick a date")
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateFinished)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let(onDatePicked)
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// Number box (digits only)
@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

// Search area (box, then a spinner, results or a message)
@Composable
private fun AnimeSearchSection(
    query: String,
    searchState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onResultClick: (JikanAnime) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Search MyAnimeList")

        // Search box (search with the button or the keyboard's search key)
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Anime name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            trailingIcon = {
                IconButton(onClick = onSearch) {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = "Search")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // What's shown under the box
        when (searchState) {
            SearchUiState.Idle -> Unit

            SearchUiState.Loading -> Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is SearchUiState.NoResults -> Text(
                text = "No anime found for \"${searchState.query}\"",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            is SearchUiState.Error -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = searchState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onSearch) { Text("Retry") }
            }

            is SearchUiState.Results -> Column {
                searchState.anime.forEach { anime ->
                    SearchResultRow(anime = anime, onClick = { onResultClick(anime) })
                }
            }
        }

        // Credit for where the data comes from
        Text(
            text = "Search data from MyAnimeList via Tenrai (tenrai.org)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// One search result
@Composable
private fun SearchResultRow(anime: JikanAnime, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = anime.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 44.dp, height = 62.dp)
                .clip(RoundedCornerShape(6.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = anime.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                text = listOfNotNull(
                    anime.titleEnglish?.takeIf { it != anime.title },
                    "${anime.episodes ?: "?"} eps",
                    anime.year?.toString()
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
