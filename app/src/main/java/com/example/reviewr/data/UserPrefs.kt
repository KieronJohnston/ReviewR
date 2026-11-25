package com.example.reviewr.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Theme options
enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("Follow phone")
}

// Small settings (profile name, photo, theme) saved on the phone
class UserPrefs private constructor(context: Context) {

    private val prefs = context.getSharedPreferences("reviewr_prefs", Context.MODE_PRIVATE)

    // Profile name
    private val _name = MutableStateFlow(prefs.getString(KEY_NAME, "") ?: "")
    val name: StateFlow<String> = _name

    fun setName(name: String) {
        prefs.edit().putString(KEY_NAME, name).apply()
        _name.value = name
    }

    // Profile photo
    private val _photoPath = MutableStateFlow(prefs.getString(KEY_PHOTO, null))
    val photoPath: StateFlow<String?> = _photoPath

    fun setPhotoPath(path: String?) {
        prefs.edit().putString(KEY_PHOTO, path).apply()
        _photoPath.value = path
    }

    // Theme (dark by default)
    private val _themeMode = MutableStateFlow(
        ThemeMode.entries.firstOrNull { it.name == prefs.getString(KEY_THEME, null) } ?: ThemeMode.DARK
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _themeMode.value = mode
    }

    // One shared copy for the whole app
    companion object {
        private const val KEY_NAME = "name"
        private const val KEY_PHOTO = "photo"
        private const val KEY_THEME = "theme"

        @Volatile
        private var instance: UserPrefs? = null

        fun getInstance(context: Context): UserPrefs {
            return instance ?: synchronized(this) {
                instance ?: UserPrefs(context.applicationContext).also { instance = it }
            }
        }
    }
}
