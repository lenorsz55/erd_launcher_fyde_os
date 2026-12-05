package com.example.presentation.home

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.common.ErdLauncherContainer
import com.example.core.common.SystemIntentHelper
import com.example.core.permissions.PermissionManager
import com.example.data.local.LauncherNoteEntity
import com.example.data.local.SavedFileBookmarkEntity
import com.example.data.system.AndroidSystemMonitor
import com.example.data.weather.CityResultDto
import com.example.data.weather.WeatherState
import com.example.domain.models.AnimationSpeed
import com.example.domain.models.AppCategory
import com.example.domain.models.AppFolder
import com.example.domain.models.AppInfo
import com.example.domain.models.LauncherPreferences
import com.example.domain.models.LauncherWidgetPlacement
import com.example.domain.models.LauncherWidgetType
import com.example.domain.models.SystemStatus
import com.example.domain.models.ThemeAccentPreset
import com.example.domain.models.WallpaperPreset
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class NavSection(val label: String) {
    HOME("Ana Ekran"),
    APPS("Uygulamalar"),
    FAVORITES("Favoriler"),
    RECENT("Son Kullanılanlar"),
    FILES("Dosyalar"),
    SETTINGS("Ayarlar"),
}

data class LauncherSettingSearchEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val onTrigger: () -> Unit,
)

data class SearchResultsBundle(
    val apps: List<AppInfo> = emptyList(),
    val categories: List<AppCategory> = emptyList(),
    val settingsEntries: List<LauncherSettingSearchEntry> = emptyList(),
) {
    val isEmpty: Boolean
        get() = apps.isEmpty() && categories.isEmpty() && settingsEntries.isEmpty()
}

data class ErdLauncherUiState(
    val activeSection: NavSection = NavSection.HOME,
    val selectedCategory: AppCategory = AppCategory.ALL,
    val searchQuery: String = "",
    val isSearchFocused: Boolean = false,
    val showHiddenAppsInDrawer: Boolean = false,
    val isDefaultLauncher: Boolean = false,
    val isNavExpanded: Boolean = true,
    val isRightPanelSheetOpen: Boolean = false,
    val isStandbyModeActive: Boolean = false,
    val currentTime: String = "--:--",
    val currentDate: String = "",
    val systemStatus: SystemStatus = SystemStatus(
        deviceModel = "",
        androidVersion = "",
        batteryLevel = 100,
        isCharging = false,
        wifiConnected = false,
        bluetoothEnabled = false,
        ramUsedMb = 0L,
        ramTotalMb = 1L,
        storageUsedGb = 0f,
        storageTotalGb = 1f,
    ),
    val weatherState: WeatherState = WeatherState(cityName = "İstanbul"),
    val citySearchResults: List<CityResultDto> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val installedApps: List<AppInfo> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val widgets: List<LauncherWidgetPlacement> = emptyList(),
    val notes: List<LauncherNoteEntity> = emptyList(),
    val fileBookmarks: List<SavedFileBookmarkEntity> = emptyList(),
    val contextMenuApp: AppInfo? = null,
    val activeFolder: AppFolder? = null,
    val showAddWidgetDialog: Boolean = false,
    val showWeatherCityDialog: Boolean = false,
    val showNotificationCenter: Boolean = false,
    val statusBannerMessage: String? = null,
) {
    val visibleApps: List<AppInfo>
        get() = installedApps.filter { !it.isHidden }

    val favoriteApps: List<AppInfo>
        get() = visibleApps.filter { it.isFavorite }.sortedBy { it.sortOrder }

    val pinnedHomeApps: List<AppInfo>
        get() = visibleApps.filter { it.isPinnedToHome && it.folderId == null }.sortedBy { it.sortOrder }

    val recentApps: List<AppInfo>
        get() = visibleApps.filter { it.lastLaunchedEpochMs > 0L }
            .sortedByDescending { it.lastLaunchedEpochMs }

    val hiddenApps: List<AppInfo>
        get() = installedApps.filter { it.isHidden }
}

class ErdLauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val container = ErdLauncherContainer.getInstance(application)
    val appRepository = container.appRepository
    val widgetHostManager = container.widgetHostManager
    private val preferencesRepository = container.preferencesRepository
    private val weatherRepository = container.weatherRepository
    private val contentDao = container.database.launcherContentDao()

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM EEEE", Locale("tr", "TR"))

    private val internalState = MutableStateFlow(ErdLauncherUiState())

    val uiState: StateFlow<ErdLauncherUiState> = combine(
        internalState,
        preferencesRepository.preferencesFlow,
        appRepository.observeInstalledApps(),
        appRepository.observeFolders(),
        widgetHostManager.placedWidgets,
        widgetHostManager.notesFlow,
        contentDao.observeFileBookmarks(),
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val base = values[0] as ErdLauncherUiState
        val prefs = values[1] as LauncherPreferences
        val apps = values[2] as List<AppInfo>
        val folders = values[3] as List<AppFolder>
        val widgets = values[4] as List<LauncherWidgetPlacement>
        val notes = values[5] as List<LauncherNoteEntity>
        val files = values[6] as List<SavedFileBookmarkEntity>

        val refreshedFolder = base.activeFolder?.let { active ->
            folders.firstOrNull { it.id == active.id }
        }
        val refreshedContextApp = base.contextMenuApp?.let { ctxApp ->
            apps.firstOrNull { it.packageName == ctxApp.packageName }
        }

        base.copy(
            preferences = prefs,
            installedApps = apps,
            folders = folders,
            widgets = widgets,
            notes = notes,
            fileBookmarks = files,
            activeFolder = refreshedFolder,
            contextMenuApp = refreshedContextApp,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ErdLauncherUiState(),
    )

    init {
        startClockAndTelemetryLoop()
        observePackageBroadcasts()
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                if (!internalState.value.weatherState.isLive ||
                    internalState.value.weatherState.cityName != prefs.weatherCity
                ) {
                    refreshWeather(prefs.weatherCity, prefs.weatherLat, prefs.weatherLon)
                }
            }
        }
    }

    private fun startClockAndTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                val ctx = getApplication<Application>()
                val now = LocalDateTime.now()
                val telemetry = withContext(Dispatchers.IO) {
                    AndroidSystemMonitor.captureSystemStatus(ctx)
                }
                val isHome = PermissionManager.isDefaultLauncher(ctx)
                internalState.update {
                    it.copy(
                        currentTime = now.format(timeFormatter),
                        currentDate = now.format(dateFormatter),
                        systemStatus = telemetry,
                        isDefaultLauncher = isHome,
                    )
                }
                delay(5_000L)
            }
        }
    }

    private fun observePackageBroadcasts() {
        viewModelScope.launch {
            appRepository.observePackageChanges().collect {
                appRepository.refreshInstalledApps()
            }
        }
    }

    fun refreshTelemetryNow() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val telemetry = AndroidSystemMonitor.captureSystemStatus(ctx)
            val isHome = PermissionManager.isDefaultLauncher(ctx)
            internalState.update {
                it.copy(systemStatus = telemetry, isDefaultLauncher = isHome)
            }
        }
    }

    fun refreshWeather(
        city: String = uiState.value.preferences.weatherCity,
        lat: Double = uiState.value.preferences.weatherLat,
        lon: Double = uiState.value.preferences.weatherLon,
    ) {
        viewModelScope.launch {
            internalState.update {
                it.copy(weatherState = it.weatherState.copy(isLoading = true))
            }
            val result = weatherRepository.fetchWeather(city, lat, lon)
            internalState.update { it.copy(weatherState = result) }
        }
    }

    fun updateWeatherFromDeviceLocation() {
        val ctx = getApplication<Application>()
        val loc = AndroidSystemMonitor.getBestLastKnownLocation(ctx)
        if (loc != null) {
            viewModelScope.launch {
                preferencesRepository.updatePreferences {
                    it.copy(
                        weatherCity = "Konumum",
                        weatherLat = loc.latitude,
                        weatherLon = loc.longitude,
                    )
                }
                refreshWeather("Konumum", loc.latitude, loc.longitude)
            }
        } else {
            showBanner("Konum bilgisi alınamadı, şehir aramayı kullanabilirsiniz.")
        }
    }

    fun searchWeatherCities(query: String) {
        viewModelScope.launch {
            val results = weatherRepository.searchCities(query)
            internalState.update { it.copy(citySearchResults = results) }
        }
    }

    fun selectWeatherCity(city: CityResultDto) {
        viewModelScope.launch {
            val displayName = if (city.country.isNullOrBlank()) city.name else "${city.name}, ${city.country}"
            preferencesRepository.updatePreferences {
                it.copy(
                    weatherCity = displayName,
                    weatherLat = city.latitude,
                    weatherLon = city.longitude,
                )
            }
            internalState.update {
                it.copy(showWeatherCityDialog = false, citySearchResults = emptyList())
            }
            refreshWeather(displayName, city.latitude, city.longitude)
        }
    }

    fun selectSection(section: NavSection) {
        internalState.update {
            it.copy(
                activeSection = section,
                isSearchFocused = false,
            )
        }
    }

    fun selectCategory(category: AppCategory) {
        internalState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        internalState.update { it.copy(searchQuery = query) }
    }

    fun setSearchFocused(focused: Boolean) {
        internalState.update { it.copy(isSearchFocused = focused) }
    }

    fun toggleNavExpanded() {
        internalState.update { it.copy(isNavExpanded = !it.isNavExpanded) }
    }

    fun setRightPanelSheetOpen(open: Boolean) {
        internalState.update { it.copy(isRightPanelSheetOpen = open) }
    }

    fun setStandbyMode(active: Boolean) {
        internalState.update { it.copy(isStandbyModeActive = active) }
    }

    fun setShowHiddenAppsInDrawer(show: Boolean) {
        internalState.update { it.copy(showHiddenAppsInDrawer = show) }
    }

    fun openApp(app: AppInfo) {
        viewModelScope.launch {
            val ok = appRepository.launchApp(app.packageName, app.activityName)
            if (!ok) {
                showBanner("${app.label} başlatılamadı.")
            } else {
                internalState.update { it.copy(searchQuery = "", isSearchFocused = false) }
            }
        }
    }

    fun openContextMenu(app: AppInfo?) {
        internalState.update { it.copy(contextMenuApp = app) }
    }

    fun openFolder(folder: AppFolder?) {
        internalState.update { it.copy(activeFolder = folder) }
    }

    fun setShowAddWidgetDialog(show: Boolean) {
        internalState.update { it.copy(showAddWidgetDialog = show) }
    }

    fun setShowWeatherCityDialog(show: Boolean) {
        internalState.update { it.copy(showWeatherCityDialog = show) }
    }

    fun setShowNotificationCenter(show: Boolean) {
        internalState.update { it.copy(showNotificationCenter = show) }
    }

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch { appRepository.toggleFavorite(packageName) }
    }

    fun togglePinnedToHome(packageName: String) {
        viewModelScope.launch { appRepository.togglePinnedToHome(packageName) }
    }

    fun toggleHidden(packageName: String) {
        viewModelScope.launch { appRepository.toggleHidden(packageName) }
    }

    fun createFolder(name: String, initialPackageName: String? = null) {
        viewModelScope.launch { appRepository.createFolder(name, initialPackageName) }
    }

    fun moveAppToFolder(packageName: String, folderId: String?) {
        viewModelScope.launch { appRepository.moveAppToFolder(packageName, folderId) }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            appRepository.deleteFolder(folderId)
            internalState.update { it.copy(activeFolder = null) }
        }
    }

    fun swapPinnedApps(pkgA: String, pkgB: String) {
        val ordered = uiState.value.pinnedHomeApps.map { it.packageName }
        viewModelScope.launch {
            appRepository.swapPinnedOrder(pkgA, pkgB, ordered)
        }
    }

    fun addBuiltInWidget(type: LauncherWidgetType, pageIndex: Int = 0) {
        viewModelScope.launch {
            widgetHostManager.addWidget(
                LauncherWidgetPlacement(
                    id = UUID.randomUUID().toString(),
                    type = type,
                    columnSpan = if (type == LauncherWidgetType.SYSTEM_INFO || type == LauncherWidgetType.NOTES) 2 else 1,
                    rowSpan = 1,
                    pageIndex = pageIndex,
                )
            )
            internalState.update { it.copy(showAddWidgetDialog = false) }
        }
    }

    fun addAndroidAppWidget(appWidgetId: Int, pageIndex: Int = 1) {
        viewModelScope.launch {
            widgetHostManager.addWidget(
                LauncherWidgetPlacement(
                    id = UUID.randomUUID().toString(),
                    type = LauncherWidgetType.APP_WIDGET_HOST,
                    appWidgetId = appWidgetId,
                    columnSpan = 2,
                    rowSpan = 2,
                    pageIndex = pageIndex,
                )
            )
            internalState.update { it.copy(showAddWidgetDialog = false) }
        }
    }

    fun resizeWidget(widgetId: String, colSpan: Int, rowSpan: Int) {
        viewModelScope.launch {
            widgetHostManager.resizeWidget(widgetId, colSpan, rowSpan)
        }
    }

    fun swapWidgets(idA: String, idB: String) {
        viewModelScope.launch {
            widgetHostManager.swapWidgetOrder(idA, idB)
        }
    }

    fun removeWidget(widgetId: String) {
        viewModelScope.launch {
            widgetHostManager.removeWidget(widgetId)
        }
    }

    fun saveNote(title: String, content: String, existingId: Int = 0) {
        viewModelScope.launch {
            widgetHostManager.saveNote(title, content, existingId)
        }
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch {
            widgetHostManager.deleteNote(noteId)
        }
    }

    fun addFileBookmark(uri: Uri) {
        val ctx = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ctx.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: Exception) {
            }
            var name = uri.lastPathSegment ?: "Dosya"
            ctx.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    name = cursor.getString(nameIndex) ?: name
                }
            }
            val mime = ctx.contentResolver.getType(uri) ?: "*/*"
            contentDao.upsertFileBookmark(
                SavedFileBookmarkEntity(
                    uriString = uri.toString(),
                    displayName = name,
                    mimeType = mime,
                )
            )
        }
    }

    fun removeFileBookmark(uriString: String) {
        viewModelScope.launch(Dispatchers.IO) {
            contentDao.deleteFileBookmark(uriString)
        }
    }

    fun saveCustomWallpaperFromUri(uri: Uri) {
        val ctx = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val outFile = File(ctx.filesDir, "erd_custom_wallpaper.jpg")
                ctx.contentResolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                preferencesRepository.updatePreferences {
                    it.copy(
                        wallpaperPreset = WallpaperPreset.CUSTOM_PHOTO,
                        customWallpaperPath = outFile.absolutePath,
                    )
                }
            } catch (_: Exception) {
                showBanner("Özel duvar kâğıdı kaydedilemedi.")
            }
        }
    }

    fun updatePreferences(transform: (LauncherPreferences) -> LauncherPreferences) {
        viewModelScope.launch {
            preferencesRepository.updatePreferences(transform)
        }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) = updatePreferences {
        it.copy(wallpaperPreset = preset)
    }

    fun setAccentPreset(preset: ThemeAccentPreset) = updatePreferences {
        it.copy(accentPreset = preset)
    }

    fun setDarkMode(darkMode: Boolean) = updatePreferences {
        it.copy(darkMode = darkMode)
    }

    fun setIconSize(sizeDp: Int) = updatePreferences {
        it.copy(iconSizeDp = sizeDp.coerceIn(40, 72))
    }

    fun setGridColumns(cols: Int) = updatePreferences {
        it.copy(gridColumns = cols.coerceIn(3, 7))
    }

    fun setPanelTransparency(alpha: Float) = updatePreferences {
        it.copy(panelTransparency = alpha.coerceIn(0.25f, 0.95f))
    }

    fun setAnimationSpeed(speed: AnimationSpeed) = updatePreferences {
        it.copy(animationSpeed = speed)
    }

    fun setFontScale(scale: Float) = updatePreferences {
        it.copy(fontScale = scale.coerceIn(0.85f, 1.3f))
    }

    fun setShowDock(show: Boolean) = updatePreferences {
        it.copy(showDock = show)
    }

    fun setDockMaxItems(count: Int) = updatePreferences {
        it.copy(dockMaxItems = count.coerceIn(3, 8))
    }

    fun computeSearchResults(query: String): SearchResultsBundle {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return SearchResultsBundle()

        val state = uiState.value
        val matchedApps = state.visibleApps.filter {
            it.label.lowercase().contains(trimmed) || it.packageName.lowercase().contains(trimmed)
        }.take(16)

        val matchedCategories = AppCategory.entries.filter {
            it.labelTr.lowercase().contains(trimmed)
        }

        val ctx = getApplication<Application>()
        val allSettings = listOf(
            LauncherSettingSearchEntry(
                id = "wallpaper",
                title = "Duvar Kâğıdı & Tema Ayarları",
                subtitle = "ERD Launcher Kişiselleştirme",
                onTrigger = { selectSection(NavSection.SETTINGS) },
            ),
            LauncherSettingSearchEntry(
                id = "grid_icons",
                title = "İkon Boyutu & Uygulama Izgarası",
                subtitle = "Görünüm Ayarları",
                onTrigger = { selectSection(NavSection.SETTINGS) },
            ),
            LauncherSettingSearchEntry(
                id = "widgets",
                title = "Widget Ekle / Düzenle",
                subtitle = "AppWidgetHost & Dahili Widget'lar",
                onTrigger = { setShowAddWidgetDialog(true) },
            ),
            LauncherSettingSearchEntry(
                id = "default_home",
                title = "Varsayılan HOME Launcher Ayarı",
                subtitle = "Android Sistem Ayarları",
                onTrigger = { SystemIntentHelper.openHomeSettings(ctx) },
            ),
            LauncherSettingSearchEntry(
                id = "wifi",
                title = "Wi-Fi Ayarları",
                subtitle = "Android Ağ Ayarları",
                onTrigger = { SystemIntentHelper.openWifiSettings(ctx) },
            ),
            LauncherSettingSearchEntry(
                id = "bluetooth",
                title = "Bluetooth Ayarları",
                subtitle = "Android Bağlantı Ayarları",
                onTrigger = { SystemIntentHelper.openBluetoothSettings(ctx) },
            ),
            LauncherSettingSearchEntry(
                id = "battery",
                title = "Pil ve Güç Ayarları",
                subtitle = "Android Sistem Ayarları",
                onTrigger = { SystemIntentHelper.openBatterySettings(ctx) },
            ),
            LauncherSettingSearchEntry(
                id = "storage",
                title = "Depolama Ayarları",
                subtitle = "Android Sistem Ayarları",
                onTrigger = { SystemIntentHelper.openStorageSettings(ctx) },
            ),
        )

        val matchedSettings = allSettings.filter {
            it.title.lowercase().contains(trimmed) || it.subtitle.lowercase().contains(trimmed)
        }

        return SearchResultsBundle(
            apps = matchedApps,
            categories = matchedCategories,
            settingsEntries = matchedSettings,
        )
    }

    fun showBanner(message: String) {
        internalState.update { it.copy(statusBannerMessage = message) }
    }

    fun dismissBanner() {
        internalState.update { it.copy(statusBannerMessage = null) }
    }
}
