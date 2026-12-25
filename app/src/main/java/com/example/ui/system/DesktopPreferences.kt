package com.example.ui.system

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.model.IconSizePreset
import com.example.ui.model.OrientationMode
import com.example.ui.model.WallpaperPreset
import com.example.ui.theme.AccentPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.desktopDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "windows_phone_desktop_prefs"
)

data class StoredDesktopPrefs(
    val isPcMode: Boolean = true,
    val isDarkTheme: Boolean = false,
    val accentPreset: AccentPreset = AccentPreset.AZURE,
    val wallpaperId: String = WallpaperPreset.BLOOM_LIGHT.id,
    val customWallpaperUri: String? = null,
    val orientationMode: OrientationMode = OrientationMode.LANDSCAPE,
    val iconSizePreset: IconSizePreset = IconSizePreset.SMALL,
    val showPointerIndicator: Boolean = true,
    val savedNoteTitle: String = "Welcome.txt",
    val savedNoteContent: String = "Welcome to Windows Phone Desktop!\n\nTips:\n• Drag any window by its title bar.\n• Tap the Snap icon on any window to tile side-by-side.\n• Right-click or long-press the desktop for quick actions.\n• Open This PC to inspect live Android RAM, Storage & Multi-Window status."
)

class DesktopPreferences(private val context: Context) {

    private object Keys {
        val PC_MODE = booleanPreferencesKey("pc_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val ORIENTATION_MODE = stringPreferencesKey("orientation_mode")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val SHOW_POINTER = booleanPreferencesKey("show_pointer")
        val NOTE_TITLE = stringPreferencesKey("note_title")
        val NOTE_CONTENT = stringPreferencesKey("note_content")
    }

    val prefsFlow: Flow<StoredDesktopPrefs> = context.desktopDataStore.data.map { prefs ->
        StoredDesktopPrefs(
            isPcMode = prefs[Keys.PC_MODE] ?: true,
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            accentPreset = AccentPreset.fromId(prefs[Keys.ACCENT_PRESET]),
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: WallpaperPreset.BLOOM_LIGHT.id,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            orientationMode = runCatching {
                OrientationMode.valueOf(prefs[Keys.ORIENTATION_MODE] ?: OrientationMode.LANDSCAPE.name)
            }.getOrDefault(OrientationMode.LANDSCAPE),
            iconSizePreset = runCatching {
                IconSizePreset.valueOf(prefs[Keys.ICON_SIZE] ?: IconSizePreset.SMALL.name)
            }.getOrDefault(IconSizePreset.SMALL),
            showPointerIndicator = prefs[Keys.SHOW_POINTER] ?: true,
            savedNoteTitle = prefs[Keys.NOTE_TITLE] ?: "Welcome.txt",
            savedNoteContent = prefs[Keys.NOTE_CONTENT]
                ?: "Welcome to Windows Phone Desktop!\n\nTips:\n• Drag any window by its title bar.\n• Tap the Snap icon on any window to tile side-by-side.\n• Right-click or long-press the desktop for quick actions.\n• Open Start Menu to search and launch real installed Android apps."
        )
    }

    suspend fun setPcMode(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.PC_MODE] = enabled }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.desktopDataStore.edit { it[Keys.DARK_THEME] = isDark }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.desktopDataStore.edit { it[Keys.ACCENT_PRESET] = preset.id }
    }

    suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        context.desktopDataStore.edit {
            it[Keys.WALLPAPER_ID] = preset.id
            it.remove(Keys.CUSTOM_WALLPAPER_URI)
        }
    }

    suspend fun setCustomWallpaperUri(uri: String) {
        context.desktopDataStore.edit { it[Keys.CUSTOM_WALLPAPER_URI] = uri }
    }

    suspend fun setOrientationMode(mode: OrientationMode) {
        context.desktopDataStore.edit { it[Keys.ORIENTATION_MODE] = mode.name }
    }

    suspend fun setIconSizePreset(size: IconSizePreset) {
        context.desktopDataStore.edit { it[Keys.ICON_SIZE] = size.name }
    }

    suspend fun setShowPointer(show: Boolean) {
        context.desktopDataStore.edit { it[Keys.SHOW_POINTER] = show }
    }

    suspend fun saveNote(title: String, content: String) {
        context.desktopDataStore.edit {
            it[Keys.NOTE_TITLE] = title
            it[Keys.NOTE_CONTENT] = content
        }
    }
}
