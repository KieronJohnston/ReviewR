package com.example.reviewr.ui.profile

import android.app.Application
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reviewr.data.Entry
import com.example.reviewr.data.EntryDao
import com.example.reviewr.data.ImageStorage
import com.example.reviewr.data.MediaType
import com.example.reviewr.data.ReviewRDatabase
import com.example.reviewr.data.TypeStats
import com.example.reviewr.data.UserPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Big 3 picker (type = null means the picker is closed)
data class PickerState(
    val type: MediaType? = null,
    val entries: List<Entry> = emptyList()
)

// Everything the Profile page shows
data class ProfileUiState(
    val name: String = "",
    val photoPath: String? = null,
    val stats: List<TypeStats> = emptyList(),
    val favourites: List<Entry> = emptyList(),
    val picker: PickerState = PickerState()
)

// Profile logic
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val app: Application,
    private val dao: EntryDao,
    private val prefs: UserPrefs
) : ViewModel() {

    // Big 3 picker (which type is being picked)
    private val pickerType = MutableStateFlow<MediaType?>(null)

    // Picker state (the type, and the entries to choose from)
    private val pickerState = pickerType.flatMapLatest { type ->
        if (type == null) {
            flowOf(PickerState())
        } else {
            dao.getEntriesByType(type).map { entries -> PickerState(type = type, entries = entries) }
        }
    }

    // UI state
    val uiState: StateFlow<ProfileUiState> = combine(
        prefs.name,
        prefs.photoPath,
        dao.getStats(),
        dao.getFavourites(),
        pickerState
    ) { name, photoPath, stats, favourites, picker ->
        ProfileUiState(
            name = name,
            photoPath = photoPath,
            stats = stats,
            favourites = favourites,
            picker = picker
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    // Big 3 picker
    fun openPicker(type: MediaType) {
        pickerType.value = type
    }

    fun closePicker() {
        pickerType.value = null
    }

    fun chooseFavourite(entry: Entry) {
        viewModelScope.launch {
            dao.setFavourite(entry)
            closePicker()
        }
    }

    fun removeFavourite(entry: Entry) {
        viewModelScope.launch {
            if (entry.isFavourite) dao.toggleFavourite(entry)
            closePicker()
        }
    }

    // Editing the profile
    fun saveProfile(newName: String, newPhoto: Uri?, removePhoto: Boolean) {
        viewModelScope.launch {
            prefs.setName(newName.trim())

            val oldPhoto = prefs.photoPath.value
            when {
                newPhoto != null -> {
                    val path = withContext(Dispatchers.IO) { ImageStorage.copyIntoApp(app, newPhoto, "profile") }
                    if (path != null) {
                        prefs.setPhotoPath(path)
                        withContext(Dispatchers.IO) { ImageStorage.delete(oldPhoto) }
                    }
                }
                removePhoto -> {
                    prefs.setPhotoPath(null)
                    withContext(Dispatchers.IO) { ImageStorage.delete(oldPhoto) }
                }
            }
        }
    }

    // Creates this ViewModel with the database and settings
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                ProfileViewModel(
                    app = app,
                    dao = ReviewRDatabase.getDatabase(app).entryDao(),
                    prefs = UserPrefs.getInstance(app)
                )
            }
        }
    }
}
