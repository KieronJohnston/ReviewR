package com.example.reviewr.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reviewr.data.Entry
import com.example.reviewr.data.EntryDao
import com.example.reviewr.data.ReviewRDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Everything the Details page shows
data class DetailsUiState(
    val isLoading: Boolean = true,
    val entry: Entry? = null
)

// Details logic
class DetailsViewModel(
    private val dao: EntryDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val entryId: Int = savedStateHandle.get<Int>("id") ?: -1

    // UI state (updates live after editing or +1)
    val uiState: StateFlow<DetailsUiState> = dao.getEntry(entryId)
        .map { entry -> DetailsUiState(isLoading = false, entry = entry) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailsUiState())

    // Big 3
    fun toggleFavourite(entry: Entry) {
        viewModelScope.launch { dao.toggleFavourite(entry) }
    }

    // Quick +1
    fun addOne(entry: Entry) {
        viewModelScope.launch { dao.addOne(entry) }
    }

    // Deleting (also removes its cover picture)
    fun delete(entry: Entry, onDeleted: () -> Unit) {
        viewModelScope.launch {
            dao.delete(entry)
            entry.coverUri?.let { path ->
                withContext(Dispatchers.IO) { File(path).delete() }
            }
            onDeleted()
        }
    }

    // Creates this ViewModel with the database
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                DetailsViewModel(
                    dao = ReviewRDatabase.getDatabase(app).entryDao(),
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
