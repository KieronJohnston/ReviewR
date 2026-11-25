package com.example.reviewr.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reviewr.data.ThemeMode
import com.example.reviewr.data.UserPrefs
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Everything the Settings page shows
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.DARK
)

// Settings logic
class SettingsViewModel(private val prefs: UserPrefs) : ViewModel() {

    // UI state
    val uiState: StateFlow<SettingsUiState> = prefs.themeMode
        .map { mode -> SettingsUiState(themeMode = mode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState(prefs.themeMode.value))

    // Changing the theme
    fun setThemeMode(mode: ThemeMode) {
        prefs.setThemeMode(mode)
    }

    // Creates this ViewModel with the settings
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                SettingsViewModel(UserPrefs.getInstance(app))
            }
        }
    }
}
