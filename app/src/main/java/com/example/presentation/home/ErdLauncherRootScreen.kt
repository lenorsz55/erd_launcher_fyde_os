package com.example.presentation.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.example.core.theme.GlassSurface
import com.example.core.theme.LocalErdVisualConfig
import com.example.domain.models.AppCategory
import com.example.presentation.appdrawer.AppDrawerWorkspace
import com.example.presentation.appdrawer.FavoritesWorkspace
import com.example.presentation.appdrawer.HomeDesktopWorkspace
import com.example.presentation.appdrawer.RecentAppsWorkspace
import com.example.presentation.common.ErdWallpaperBackground
import com.example.presentation.files.FilesWorkspace
import com.example.presentation.search.InstantSearchBarAndResults
import com.example.presentation.settings.PersonalizationSettingsScreen
import com.example.presentation.systeminfo.RightSystemInfoPanel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErdLauncherRootScreen(
    uiState: ErdLauncherUiState,
    viewModel: ErdLauncherViewModel,
    onLaunchSystemWidgetPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualConfig = LocalErdVisualConfig.current
    val snackbarHostState = remember { SnackbarHostState() }
    val searchFocusRequester = remember { FocusRequester() }
    var showQuickFolderDialog by remember { mutableStateOf(false) }
    var newFolderTitle by remember { mutableStateOf("") }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    // Launcher BackHandler: return cleanly to HOME workspace instead of exiting home screen
    BackHandler(
        enabled = uiState.activeSection != NavSection.HOME ||
            uiState.searchQuery.isNotBlank() ||
            uiState.isRightPanelSheetOpen ||
            uiState.isStandbyModeActive,
    ) {
        when {
            uiState.isStandbyModeActive -> viewModel.setStandbyMode(false)
            uiState.isRightPanelSheetOpen -> viewModel.setRightPanelSheetOpen(false)
            uiState.searchQuery.isNotBlank() -> viewModel.updateSearchQuery("")
            uiState.activeSection != NavSection.HOME -> viewModel.selectSection(NavSection.HOME)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ErdWallpaperBackground(
            preset = uiState.preferences.wallpaperPreset,
            customWallpaperPath = uiState.preferences.customWallpaperPath,
            darkMode = uiState.preferences.darkMode,
            modifier = Modifier.fillMaxSize(),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding(),
        ) {
            val showSideRightPanel = maxWidth >= 780.dp
            val defaultNavExpanded = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // A) Üst Durum Çubuğu
                TopStatusBar(
                    uiState = uiState,
                    showRightPanelToggle = !showSideRightPanel,
                    onWeatherClick = { viewModel.setShowWeatherCityDialog(true) },
                    onNotificationsClick = { viewModel.setShowNotificationCenter(true) },
                    onSettingsClick = { viewModel.selectSection(NavSection.SETTINGS) },
                    onRightPanelToggleClick = { viewModel.setRightPanelSheetOpen(true) },
                )

                // B + C + D Main Desktop Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // B) Sol Navigasyon Paneli
                    LeftNavigationPanel(
                        activeSection = uiState.activeSection,
                        expanded = if (defaultNavExpanded) uiState.isNavExpanded else false,
                        onToggleExpand = viewModel::toggleNavExpanded,
                        onSelectSection = viewModel::selectSection,
                    )

                    // C) Orta Uygulama & Çalışma Alanı
                    GlassSurface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        cornerRadius = 22.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            InstantSearchBarAndResults(
                                query = uiState.searchQuery,
                                results = viewModel.computeSearchResults(uiState.searchQuery),
                                appRepository = viewModel.appRepository,
                                onQueryChange = viewModel::updateSearchQuery,
                                onAppClick = viewModel::openApp,
                                onAppLongClick = viewModel::openContextMenu,
                                onCategoryClick = { category: AppCategory ->
                                    viewModel.selectCategory(category)
                                    viewModel.selectSection(NavSection.APPS)
                                    viewModel.updateSearchQuery("")
                                },
                                modifier = Modifier.focusRequester(searchFocusRequester),
                            )

                            val animMs = (220f * visualConfig.animationMultiplier).roundToInt()
                            AnimatedContent(
                                targetState = uiState.activeSection,
                                transitionSpec = {
                                    fadeIn(tween(animMs)) togetherWith fadeOut(tween((animMs * 0.8f).roundToInt()))
                                },
                                label = "center_workspace_section",
                                modifier = Modifier.weight(1f),
                            ) { section ->
                                when (section) {
                                    NavSection.HOME -> HomeDesktopWorkspace(
                                        uiState = uiState,
                                        appRepository = viewModel.appRepository,
                                        widgetHostManager = viewModel.widgetHostManager,
                                        onSwipeUpToDrawer = { viewModel.selectSection(NavSection.APPS) },
                                        onSwipeDownToSearch = { searchFocusRequester.requestFocus() },
                                        onDoubleTapStandby = { viewModel.setStandbyMode(true) },
                                        onAppClick = viewModel::openApp,
                                        onAppLongClick = viewModel::openContextMenu,
                                        onFolderClick = viewModel::openFolder,
                                        onCreateFolderQuick = { showQuickFolderDialog = true },
                                        onSwapPinnedApps = viewModel::swapPinnedApps,
                                        onOpenAddWidget = { viewModel.setShowAddWidgetDialog(true) },
                                        onMoveWidget = viewModel::swapWidgets,
                                        onResizeWidget = viewModel::resizeWidget,
                                        onRemoveWidget = viewModel::removeWidget,
                                        onSaveNote = viewModel::saveNote,
                                        onDeleteNote = viewModel::deleteNote,
                                        onOpenCityPicker = { viewModel.setShowWeatherCityDialog(true) },
                                    )

                                    NavSection.APPS -> AppDrawerWorkspace(
                                        uiState = uiState,
                                        appRepository = viewModel.appRepository,
                                        onSelectCategory = viewModel::selectCategory,
                                        onToggleShowHidden = viewModel::setShowHiddenAppsInDrawer,
                                        onAppClick = viewModel::openApp,
                                        onAppLongClick = viewModel::openContextMenu,
                                    )

                                    NavSection.FAVORITES -> FavoritesWorkspace(
                                        uiState = uiState,
                                        appRepository = viewModel.appRepository,
                                        onAppClick = viewModel::openApp,
                                        onAppLongClick = viewModel::openContextMenu,
                                    )

                                    NavSection.RECENT -> RecentAppsWorkspace(
                                        uiState = uiState,
                                        appRepository = viewModel.appRepository,
                                        onAppClick = viewModel::openApp,
                                        onAppLongClick = viewModel::openContextMenu,
                                    )

                                    NavSection.FILES -> FilesWorkspace(
                                        fileBookmarks = uiState.fileBookmarks,
                                        onAddFileBookmark = viewModel::addFileBookmark,
                                        onRemoveFileBookmark = viewModel::removeFileBookmark,
                                        onShowMessage = viewModel::showBanner,
                                    )

                                    NavSection.SETTINGS -> PersonalizationSettingsScreen(
                                        uiState = uiState,
                                        onSelectWallpaper = viewModel::setWallpaperPreset,
                                        onCustomWallpaperPicked = viewModel::saveCustomWallpaperFromUri,
                                        onSelectAccent = viewModel::setAccentPreset,
                                        onToggleDarkMode = viewModel::setDarkMode,
                                        onIconSizeChange = viewModel::setIconSize,
                                        onGridColumnsChange = viewModel::setGridColumns,
                                        onTransparencyChange = viewModel::setPanelTransparency,
                                        onAnimationSpeedChange = viewModel::setAnimationSpeed,
                                        onFontScaleChange = viewModel::setFontScale,
                                        onToggleShowDock = viewModel::setShowDock,
                                        onDockMaxItemsChange = viewModel::setDockMaxItems,
                                        onOpenAddWidget = { viewModel.setShowAddWidgetDialog(true) },
                                        onUnhideApp = viewModel::toggleHidden,
                                    )
                                }
                            }
                        }
                    }

                    // D) Sağ Bilgi Paneli (Tablets / Wide Landscape)
                    if (showSideRightPanel) {
                        RightSystemInfoPanel(
                            uiState = uiState,
                            onRefreshWeather = { viewModel.refreshWeather() },
                            onOpenCityPicker = { viewModel.setShowWeatherCityDialog(true) },
                            modifier = Modifier
                                .width(276.dp)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
        )

        // Compact screen Right Info Panel Sheet
        if (uiState.isRightPanelSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.setRightPanelSheetOpen(false) },
            ) {
                RightSystemInfoPanel(
                    uiState = uiState,
                    onRefreshWeather = { viewModel.refreshWeather() },
                    onOpenCityPicker = { viewModel.setShowWeatherCityDialog(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        // Context Menu, Folder, Widgets, Weather City, Notifications, Quick Folder Dialogs
        uiState.contextMenuApp?.let { app ->
            AppContextMenuDialog(
                app = app,
                folders = uiState.folders,
                appRepository = viewModel.appRepository,
                onDismiss = { viewModel.openContextMenu(null) },
                onLaunch = { viewModel.openApp(app) },
                onToggleFavorite = { viewModel.toggleFavorite(app.packageName) },
                onTogglePinned = { viewModel.togglePinnedToHome(app.packageName) },
                onToggleHidden = { viewModel.toggleHidden(app.packageName) },
                onMoveToFolder = { folderId -> viewModel.moveAppToFolder(app.packageName, folderId) },
                onCreateFolderWithApp = { name -> viewModel.createFolder(name, app.packageName) },
            )
        }

        uiState.activeFolder?.let { folder ->
            FolderContentDialog(
                folder = folder,
                allApps = uiState.visibleApps,
                appRepository = viewModel.appRepository,
                onDismiss = { viewModel.openFolder(null) },
                onLaunchApp = viewModel::openApp,
                onLongClickApp = viewModel::openContextMenu,
                onDeleteFolder = { viewModel.deleteFolder(folder.id) },
            )
        }

        if (uiState.showAddWidgetDialog) {
            AddWidgetDialog(
                onDismiss = { viewModel.setShowAddWidgetDialog(false) },
                onAddBuiltInWidget = { type -> viewModel.addBuiltInWidget(type, pageIndex = 1) },
                onPickAndroidSystemWidget = {
                    viewModel.setShowAddWidgetDialog(false)
                    onLaunchSystemWidgetPicker()
                },
            )
        }

        if (uiState.showWeatherCityDialog) {
            WeatherCityPickerDialog(
                currentCity = uiState.weatherState.cityName,
                searchResults = uiState.citySearchResults,
                onSearchQuery = viewModel::searchWeatherCities,
                onSelectCity = viewModel::selectWeatherCity,
                onUseDeviceLocation = viewModel::updateWeatherFromDeviceLocation,
                onDismiss = { viewModel.setShowWeatherCityDialog(false) },
            )
        }

        if (uiState.showNotificationCenter) {
            NotificationCenterDialog(
                uiState = uiState,
                onDismiss = { viewModel.setShowNotificationCenter(false) },
            )
        }

        if (showQuickFolderDialog) {
            AlertDialog(
                onDismissRequest = { showQuickFolderDialog = false },
                title = { Text("Yeni Klasör Oluştur") },
                text = {
                    OutlinedTextField(
                        value = newFolderTitle,
                        onValueChange = { newFolderTitle = it },
                        placeholder = { Text("Klasör adı (ör. İş, Oyunlar)...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showQuickFolderDialog = false }) { Text("İptal") }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (newFolderTitle.isNotBlank()) {
                                viewModel.createFolder(newFolderTitle)
                                newFolderTitle = ""
                                showQuickFolderDialog = false
                            }
                        }
                    ) { Text("Oluştur") }
                },
            )
        }

        if (uiState.isStandbyModeActive) {
            StandbyLockOverlay(
                currentTime = uiState.currentTime,
                currentDate = uiState.currentDate,
                onWakeUp = { viewModel.setStandbyMode(false) },
            )
        }
    }
}
