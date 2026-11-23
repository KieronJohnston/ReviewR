package com.example.reviewr.ui.edit

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reviewr.data.Entry
import com.example.reviewr.data.EntryDao
import com.example.reviewr.data.EntryStatus
import com.example.reviewr.data.MediaType
import com.example.reviewr.data.ReviewRDatabase
import com.example.reviewr.ui.components.todayMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

// Everything typed into the Add / Edit page
data class EditUiState(
    val id: Int = 0,
    val title: String = "",
    val type: MediaType = MediaType.ANIME,
    val status: EntryStatus = EntryStatus.PLANNED,
    val coverPath: String? = null,
    val rating: Float = 0f,
    val comment: String = "",
    val dateFinished: Long? = null,
    val episodesWatched: String = "",
    val totalEpisodes: String = "",
    val hoursPlayed: String = "",
    val isFavourite: Boolean = false
) {
    val isNew: Boolean get() = id == 0
    val canSave: Boolean get() = title.isNotBlank()
}

// Add / Edit logic
class EditEntryViewModel(
    private val app: Application,
    private val dao: EntryDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState by mutableStateOf(EditUiState())
        private set

    private val entryId: Int = savedStateHandle.get<Int>("id") ?: -1
    private var originalCoverPath: String? = null
    private var isSaving = false

    // Loading
    init {
        if (entryId != -1) {
            // Editing: fill the form with the saved entry
            viewModelScope.launch {
                dao.getEntry(entryId).first()?.let { entry ->
                    originalCoverPath = entry.coverUri
                    uiState = EditUiState(
                        id = entry.id,
                        title = entry.title,
                        type = entry.type,
                        status = entry.status,
                        coverPath = entry.coverUri,
                        rating = entry.rating,
                        comment = entry.comment,
                        dateFinished = entry.dateFinished,
                        episodesWatched = if (entry.type == MediaType.ANIME) entry.episodesWatched.toString() else "",
                        totalEpisodes = entry.totalEpisodes?.toString() ?: "",
                        hoursPlayed = if (entry.type == MediaType.GAME) entry.hoursPlayed.toString() else "",
                        isFavourite = entry.isFavourite
                    )
                }
            }
        } else {
            // Adding: start on the type that was open in My List
            val typeName = savedStateHandle.get<String>("type")
            val type = MediaType.entries.firstOrNull { it.name == typeName } ?: MediaType.ANIME
            uiState = EditUiState(type = type)
        }
    }

    // Basic info
    fun setTitle(title: String) {
        uiState = uiState.copy(title = title)
    }

    fun setType(type: MediaType) {
        uiState = uiState.copy(type = type)
        // Movies don't have every status, so fall back to "Plan to..." if needed
        if (uiState.status !in EntryStatus.optionsFor(type)) setStatus(EntryStatus.PLANNED)
    }

    fun setStatus(status: EntryStatus) {
        val current = uiState
        val completed = status == EntryStatus.COMPLETED
        uiState = current.copy(
            status = status,
            // Date finished only exists when Completed, and starts as today
            dateFinished = when {
                !completed -> null
                current.dateFinished != null -> current.dateFinished
                else -> todayMillis()
            },
            // Completing an anime fills in all the episodes
            episodesWatched = if (completed && current.totalEpisodes.isNotBlank()) {
                current.totalEpisodes
            } else {
                current.episodesWatched
            }
        )
    }

    // Review
    fun setRating(rating: Float) {
        uiState = uiState.copy(rating = rating)
    }

    fun setComment(comment: String) {
        uiState = uiState.copy(comment = comment)
    }

    fun setDateFinished(millis: Long) {
        uiState = uiState.copy(dateFinished = millis)
    }

    // Progress
    fun setEpisodesWatched(value: String) {
        uiState = uiState.copy(episodesWatched = value.onlyDigits())
    }

    fun setTotalEpisodes(value: String) {
        uiState = uiState.copy(totalEpisodes = value.onlyDigits())
    }

    fun setHoursPlayed(value: String) {
        uiState = uiState.copy(hoursPlayed = value.onlyDigits())
    }

    private fun String.onlyDigits(): String = filter { it.isDigit() }.take(5)

    // Cover picture
    fun setCover(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) { copyCoverIntoApp(uri) }
            if (path != null) uiState = uiState.copy(coverPath = path)
        }
    }

    fun removeCover() {
        uiState = uiState.copy(coverPath = null)
    }

    // Copies the picked picture into the app's own storage,
    // so it still works if the original is deleted from the gallery
    private fun copyCoverIntoApp(uri: Uri): String? {
        return try {
            val folder = File(app.filesDir, "covers").apply { mkdirs() }
            val file = File(folder, "${UUID.randomUUID()}.jpg")
            app.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    // Saving
    fun save(onSaved: () -> Unit) {
        val state = uiState
        // Stops a double tap on Save from saving twice
        if (!state.canSave || isSaving) return
        isSaving = true

        val total = state.totalEpisodes.toIntOrNull()
        val watched = state.episodesWatched.toIntOrNull() ?: 0

        val entry = Entry(
            id = state.id,
            title = state.title.trim(),
            type = state.type,
            status = state.status,
            coverUri = state.coverPath,
            rating = state.rating,
            comment = state.comment.trim(),
            dateFinished = if (state.status == EntryStatus.COMPLETED) state.dateFinished else null,
            episodesWatched = if (state.type == MediaType.ANIME) {
                if (total != null) watched.coerceAtMost(total) else watched
            } else 0,
            totalEpisodes = if (state.type == MediaType.ANIME) total else null,
            hoursPlayed = if (state.type == MediaType.GAME) state.hoursPlayed.toIntOrNull() ?: 0 else 0,
            isFavourite = state.isFavourite
        )

        viewModelScope.launch {
            dao.save(entry)
            // Tidy up the old picture if it was replaced or removed
            val oldCover = originalCoverPath
            if (oldCover != null && oldCover != state.coverPath) {
                withContext(Dispatchers.IO) { File(oldCover).delete() }
            }
            onSaved()
        }
    }

    // Creates this ViewModel with the database
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                EditEntryViewModel(
                    app = app,
                    dao = ReviewRDatabase.getDatabase(app).entryDao(),
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
