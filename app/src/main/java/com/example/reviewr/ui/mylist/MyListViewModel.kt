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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Everything the My List page shows
data class MyListUiState(
    val selectedType: MediaType = MediaType.ANIME,
    val selectedStatus: EntryStatus? = null,
    val entries: List<Entry> = emptyList()
)

// My List logic
@OptIn(ExperimentalCoroutinesApi::class)
class MyListViewModel(private val dao: EntryDao) : ViewModel() {

    // Selected type and status
    private val selectedType = MutableStateFlow(MediaType.ANIME)
    private val selectedStatus = MutableStateFlow<EntryStatus?>(null)

    // Entries for the selected type (paired with the type so they always match)
    private val entriesForType = selectedType.flatMapLatest { type ->
        dao.getEntriesByType(type).map { list -> type to list }
    }

    // UI state
    val uiState: StateFlow<MyListUiState> = combine(entriesForType, selectedStatus) { (type, list), status ->
        MyListUiState(
            selectedType = type,
            selectedStatus = status,
            entries = if (status == null) list else list.filter { it.status == status }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyListUiState())

    // Changing type and status
    fun selectType(type: MediaType) {
        selectedStatus.value = null
        selectedType.value = type
    }

    fun selectStatus(status: EntryStatus?) {
        selectedStatus.value = status
    }

    // Quick +1 from a card
    fun addOne(entry: Entry) {
        viewModelScope.launch { dao.addOne(entry) }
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
