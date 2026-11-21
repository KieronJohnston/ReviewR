package com.example.reviewr.ui.mylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reviewr.data.Entry
import com.example.reviewr.data.EntryDao
import com.example.reviewr.data.EntryStatus
import com.example.reviewr.data.MediaType
import com.example.reviewr.data.ReviewRDatabase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// My List logic
@OptIn(ExperimentalCoroutinesApi::class)
class MyListViewModel(private val dao: EntryDao) : ViewModel() {

    // Selected type and status
    private val _selectedType = MutableStateFlow(MediaType.ANIME)
    val selectedType: StateFlow<MediaType> = _selectedType

    private val _selectedStatus = MutableStateFlow<EntryStatus?>(null)
    val selectedStatus: StateFlow<EntryStatus?> = _selectedStatus

    // Entries shown in the list
    val entries: StateFlow<List<Entry>> = combine(
        _selectedType.flatMapLatest { type -> dao.getEntriesByType(type) },
        _selectedStatus
    ) { list, status ->
        if (status == null) list else list.filter { it.status == status }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Changing type and status
    fun selectType(type: MediaType) {
        _selectedType.value = type
        _selectedStatus.value = null
    }

    fun selectStatus(status: EntryStatus?) {
        _selectedStatus.value = status
    }

    // Test entry (replaced by the Add page in Step 4)
    fun addTestEntry() {
        val type = _selectedType.value
        val status = EntryStatus.optionsFor(type).random()
        val totalEpisodes = if (type == MediaType.ANIME) listOf(12, 24, 26).random() else null
        val watched = when {
            totalEpisodes == null -> 0
            status == EntryStatus.COMPLETED -> totalEpisodes
            else -> (0..totalEpisodes).random()
        }

        viewModelScope.launch {
            dao.save(
                Entry(
                    title = "Test ${type.label.removeSuffix("s")} ${(1..999).random()}",
                    type = type,
                    status = status,
                    rating = (0..10).random() / 2f,
                    dateFinished = if (status == EntryStatus.COMPLETED) System.currentTimeMillis() else null,
                    episodesWatched = watched,
                    totalEpisodes = totalEpisodes,
                    hoursPlayed = if (type == MediaType.GAME) (1..120).random() else 0
                )
            )
        }
    }

    // Creates this ViewModel with the database
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                MyListViewModel(ReviewRDatabase.getDatabase(app).entryDao())
            }
        }
    }
}
