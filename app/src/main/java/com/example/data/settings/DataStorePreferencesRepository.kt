package com.example.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.models.AnimationSpeed
import com.example.domain.models.LauncherPreferences
import com.example.domain.models.ThemeAccentPreset
import com.example.domain.models.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.erdLauncherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "erd_launcher_prefs"
)

class DataStorePreferencesRepository(
    private val context: Context,
) : PreferencesRepository {

    private object Keys {
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val ICON_SIZE_DP = intPreferencesKey("icon_size_dp")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val PANEL_TRANSPARENCY = floatPreferencesKey("panel_transparency")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val ANIMATION_SPEED = stringPreferencesKey("animation_speed")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val SHOW_DOCK = booleanPreferencesKey("show_dock")
        val DOCK_MAX_ITEMS = intPreferencesKey("dock_max_items")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")
    }

    override val preferencesFlow: Flow<LauncherPreferences> =
        context.erdLauncherDataStore.data.map { prefs ->
            LauncherPreferences(
                wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]
                    ?.let { name -> WallpaperPreset.entries.firstOrNull { it.name == name } }
                    ?: WallpaperPreset.FYDE_AURORA,
                customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH] ?: "",
                accentPreset = prefs[Keys.ACCENT_PRESET]
                    ?.let { name -> ThemeAccentPreset.entries.firstOrNull { it.name == name } }
                    ?: ThemeAccentPreset.NEON_PURPLE,
                iconSizeDp = (prefs[Keys.ICON_SIZE_DP] ?: 52).coerceIn(40, 72),
                gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 5).coerceIn(3, 7),
                panelTransparency = (prefs[Keys.PANEL_TRANSPARENCY] ?: 0.66f).coerceIn(0.25f, 0.95f),
                darkMode = prefs[Keys.DARK_MODE] ?: true,
                animationSpeed = prefs[Keys.ANIMATION_SPEED]
                    ?.let { name -> AnimationSpeed.entries.firstOrNull { it.name == name } }
                    ?: AnimationSpeed.BALANCED,
                fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.3f),
                showDock = prefs[Keys.SHOW_DOCK] ?: true,
                dockMaxItems = (prefs[Keys.DOCK_MAX_ITEMS] ?: 6).coerceIn(3, 8),
                weatherCity = prefs[Keys.WEATHER_CITY] ?: "İstanbul",
                weatherLat = prefs[Keys.WEATHER_LAT] ?: 41.0082,
                weatherLon = prefs[Keys.WEATHER_LON] ?: 28.9784,
            )
        }

    override suspend fun updatePreferences(
        transform: (LauncherPreferences) -> LauncherPreferences,
    ) {
        context.erdLauncherDataStore.edit { prefs ->
            val current = LauncherPreferences(
                wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]
                    ?.let { name -> WallpaperPreset.entries.firstOrNull { it.name == name } }
                    ?: WallpaperPreset.FYDE_AURORA,
                customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH] ?: "",
                accentPreset = prefs[Keys.ACCENT_PRESET]
                    ?.let { name -> ThemeAccentPreset.entries.firstOrNull { it.name == name } }
                    ?: ThemeAccentPreset.NEON_PURPLE,
                iconSizeDp = prefs[Keys.ICON_SIZE_DP] ?: 52,
                gridColumns = prefs[Keys.GRID_COLUMNS] ?: 5,
                panelTransparency = prefs[Keys.PANEL_TRANSPARENCY] ?: 0.66f,
                darkMode = prefs[Keys.DARK_MODE] ?: true,
                animationSpeed = prefs[Keys.ANIMATION_SPEED]
                    ?.let { name -> AnimationSpeed.entries.firstOrNull { it.name == name } }
                    ?: AnimationSpeed.BALANCED,
                fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
                showDock = prefs[Keys.SHOW_DOCK] ?: true,
                dockMaxItems = prefs[Keys.DOCK_MAX_ITEMS] ?: 6,
                weatherCity = prefs[Keys.WEATHER_CITY] ?: "İstanbul",
                weatherLat = prefs[Keys.WEATHER_LAT] ?: 41.0082,
                weatherLon = prefs[Keys.WEATHER_LON] ?: 28.9784,
            )
            val updated = transform(current)
            prefs[Keys.WALLPAPER_PRESET] = updated.wallpaperPreset.name
            prefs[Keys.CUSTOM_WALLPAPER_PATH] = updated.customWallpaperPath
            prefs[Keys.ACCENT_PRESET] = updated.accentPreset.name
            prefs[Keys.ICON_SIZE_DP] = updated.iconSizeDp
            prefs[Keys.GRID_COLUMNS] = updated.gridColumns
            prefs[Keys.PANEL_TRANSPARENCY] = updated.panelTransparency
            prefs[Keys.DARK_MODE] = updated.darkMode
            prefs[Keys.ANIMATION_SPEED] = updated.animationSpeed.name
            prefs[Keys.FONT_SCALE] = updated.fontScale
            prefs[Keys.SHOW_DOCK] = updated.showDock
            prefs[Keys.DOCK_MAX_ITEMS] = updated.dockMaxItems
            prefs[Keys.WEATHER_CITY] = updated.weatherCity
            prefs[Keys.WEATHER_LAT] = updated.weatherLat
            prefs[Keys.WEATHER_LON] = updated.weatherLon
        }
    }
}
