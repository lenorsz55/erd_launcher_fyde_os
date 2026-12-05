package com.example.presentation.appdrawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.theme.GlassSurface
import com.example.core.theme.LocalErdVisualConfig
import com.example.data.applications.AndroidPackageAppRepository
import com.example.data.widgets.LauncherAppWidgetHostManager
import com.example.domain.models.AppCategory
import com.example.domain.models.AppFolder
import com.example.domain.models.AppInfo
import com.example.presentation.common.AppTileItem
import com.example.presentation.home.ErdLauncherUiState
import com.example.presentation.widgets.DesktopWidgetCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeDesktopWorkspace(
    uiState: ErdLauncherUiState,
    appRepository: AndroidPackageAppRepository,
    widgetHostManager: LauncherAppWidgetHostManager,
    onSwipeUpToDrawer: () -> Unit,
    onSwipeDownToSearch: () -> Unit,
    onDoubleTapStandby: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onFolderClick: (AppFolder) -> Unit,
    onCreateFolderQuick: () -> Unit,
    onSwapPinnedApps: (String, String) -> Unit,
    onOpenAddWidget: () -> Unit,
    onMoveWidget: (String, String) -> Unit,
    onResizeWidget: (String, Int, Int) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onSaveNote: (String, String, Int) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualConfig = LocalErdVisualConfig.current
    val pagerState = rememberPagerState(pageCount = { 2 })
    var reorderAppsMode by remember { mutableStateOf(false) }
    var selectedSwapPkg by remember { mutableStateOf<String?>(null) }
    var editWidgetsMode by remember { mutableStateOf(false) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onDoubleTapStandby() },
                )
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                    },
                    onDragEnd = {
                        if (dragAccum < -110f) {
                            onSwipeUpToDrawer()
                        } else if (dragAccum > 110f) {
                            onSwipeDownToSearch()
                        }
                        dragAccum = 0f
                    },
                )
            },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Desktop Page Indicator + Quick Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val pageNames = listOf("Masaüstü & Klasörler", "Widget Panosu")
                pageNames.forEachIndexed { idx, title ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (active) visualConfig.primaryAccent.copy(alpha = 0.30f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (pagerState.currentPage == 0) {
                    SmallGlassActionChip(
                        icon = Icons.Rounded.CreateNewFolder,
                        label = "Klasör",
                        onClick = onCreateFolderQuick,
                    )
                    SmallGlassActionChip(
                        icon = Icons.Rounded.SwapHoriz,
                        label = if (reorderAppsMode) "Bitti" else "Sırala",
                        highlighted = reorderAppsMode,
                        onClick = {
                            reorderAppsMode = !reorderAppsMode
                            selectedSwapPkg = null
                        },
                    )
                } else {
                    SmallGlassActionChip(
                        icon = Icons.Rounded.Add,
                        label = "Widget Ekle",
                        onClick = onOpenAddWidget,
                    )
                    SmallGlassActionChip(
                        icon = Icons.Rounded.Edit,
                        label = if (editWidgetsMode) "Bitti" else "Düzenle",
                        highlighted = editWidgetsMode,
                        onClick = { editWidgetsMode = !editWidgetsMode },
                    )
                }
            }
        }

        if (reorderAppsMode && pagerState.currentPage == 0) {
            Text(
                text = if (selectedSwapPkg == null) {
                    "Yer değiştirmek için ilk sabitlenmiş uygulamaya dokunun"
                } else {
                    "Şimdi yer değiştirmek istediğiniz ikinci uygulamaya dokunun"
                },
                style = MaterialTheme.typography.labelMedium,
                color = visualConfig.secondaryAccent,
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
        ) { page ->
            when (page) {
                0 -> DesktopAppsAndFoldersPage(
                    uiState = uiState,
                    appRepository = appRepository,
                    reorderMode = reorderAppsMode,
                    selectedSwapPkg = selectedSwapPkg,
                    onAppClick = { app ->
                        if (reorderAppsMode) {
                            val first = selectedSwapPkg
                            if (first == null) {
                                selectedSwapPkg = app.packageName
                            } else {
                                if (first != app.packageName) {
                                    onSwapPinnedApps(first, app.packageName)
                                }
                                selectedSwapPkg = null
                            }
                        } else {
                            onAppClick(app)
                        }
                    },
                    onAppLongClick = onAppLongClick,
                    onFolderClick = onFolderClick,
                )

                else -> DesktopWidgetsBoardPage(
                    uiState = uiState,
                    editMode = editWidgetsMode,
                    widgetHostManager = widgetHostManager,
                    onOpenAddWidget = onOpenAddWidget,
                    onMoveWidget = onMoveWidget,
                    onResizeWidget = onResizeWidget,
                    onRemoveWidget = onRemoveWidget,
                    onSaveNote = onSaveNote,
                    onDeleteNote = onDeleteNote,
                    onOpenCityPicker = onOpenCityPicker,
                )
            }
        }

        // Favorite Dock
        if (uiState.preferences.showDock && uiState.favoriteApps.isNotEmpty()) {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    uiState.favoriteApps
                        .take(uiState.preferences.dockMaxItems)
                        .forEach { app ->
                            AppTileItem(
                                app = app,
                                appRepository = appRepository,
                                iconSize = (uiState.preferences.iconSizeDp - 4).coerceAtLeast(38).dp,
                                showLabel = false,
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app) },
                                modifier = Modifier.width(54.dp),
                            )
                        }
                }
            }
        }
    }
}

@Composable
private fun DesktopAppsAndFoldersPage(
    uiState: ErdLauncherUiState,
    appRepository: AndroidPackageAppRepository,
    reorderMode: Boolean,
    selectedSwapPkg: String?,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onFolderClick: (AppFolder) -> Unit,
) {
    val visualConfig = LocalErdVisualConfig.current
    val pinned = uiState.pinnedHomeApps
    val folders = uiState.folders

    LazyVerticalGrid(
        columns = GridCells.Fixed(uiState.preferences.gridColumns.coerceIn(3, 7)),
        contentPadding = PaddingValues(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(folders, key = { "folder_${it.id}" }) { folder ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onFolderClick(folder) }
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .testTag("folder_tile_${folder.id}"),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(uiState.preferences.iconSizeDp.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(visualConfig.primaryAccent.copy(alpha = 0.24f))
                        .border(
                            1.dp,
                            visualConfig.primaryAccent.copy(alpha = 0.65f),
                            RoundedCornerShape(14.dp),
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = folder.name,
                        tint = visualConfig.secondaryAccent,
                        modifier = Modifier.size((uiState.preferences.iconSizeDp * 0.54f).dp),
                    )
                }
                Text(
                    text = "${folder.name} (${folder.appPackages.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        items(pinned, key = { "pinned_${it.packageName}" }) { app ->
            val isSwapSelected = reorderMode && selectedSwapPkg == app.packageName
            Box(
                modifier = if (isSwapSelected) {
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, visualConfig.secondaryAccent, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            ) {
                AppTileItem(
                    app = app,
                    appRepository = appRepository,
                    iconSize = uiState.preferences.iconSizeDp.dp,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) },
                )
            }
        }
    }
}

@Composable
private fun DesktopWidgetsBoardPage(
    uiState: ErdLauncherUiState,
    editMode: Boolean,
    widgetHostManager: LauncherAppWidgetHostManager,
    onOpenAddWidget: () -> Unit,
    onMoveWidget: (String, String) -> Unit,
    onResizeWidget: (String, Int, Int) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onSaveNote: (String, String, Int) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onOpenCityPicker: () -> Unit,
) {
    if (uiState.widgets.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = LocalErdVisualConfig.current.secondaryAccent,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = "Henüz widget eklenmedi.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedButton(onClick = onOpenAddWidget) {
                    Text("Widget Ekle")
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(uiState.widgets, key = { _, item -> item.id }) { index, widget ->
                DesktopWidgetCard(
                    placement = widget,
                    index = index,
                    totalCount = uiState.widgets.size,
                    editMode = editMode,
                    uiState = uiState,
                    widgetHostManager = widgetHostManager,
                    onMoveUp = {
                        if (index > 0) {
                            onMoveWidget(widget.id, uiState.widgets[index - 1].id)
                        }
                    },
                    onMoveDown = {
                        if (index < uiState.widgets.size - 1) {
                            onMoveWidget(widget.id, uiState.widgets[index + 1].id)
                        }
                    },
                    onCycleSize = {
                        val nextRow = if (widget.rowSpan == 1) 2 else 1
                        onResizeWidget(widget.id, widget.columnSpan, nextRow)
                    },
                    onRemove = { onRemoveWidget(widget.id) },
                    onSaveNote = onSaveNote,
                    onDeleteNote = onDeleteNote,
                    onOpenCityPicker = onOpenCityPicker,
                )
            }
        }
    }
}

@Composable
fun AppDrawerWorkspace(
    uiState: ErdLauncherUiState,
    appRepository: AndroidPackageAppRepository,
    onSelectCategory: (AppCategory) -> Unit,
    onToggleShowHidden: (Boolean) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualConfig = LocalErdVisualConfig.current
    val baseList = if (uiState.showHiddenAppsInDrawer) {
        uiState.installedApps
    } else {
        uiState.visibleApps
    }
    val filteredApps = remember(baseList, uiState.selectedCategory) {
        if (uiState.selectedCategory == AppCategory.ALL) baseList
        else baseList.filter { it.category == uiState.selectedCategory }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Yüklü Uygulamalar (${filteredApps.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (uiState.hiddenApps.isNotEmpty()) {
                SmallGlassActionChip(
                    icon = if (uiState.showHiddenAppsInDrawer) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    label = if (uiState.showHiddenAppsInDrawer) "Gizlileri Sakla" else "Gizliler (${uiState.hiddenApps.size})",
                    highlighted = uiState.showHiddenAppsInDrawer,
                    onClick = { onToggleShowHidden(!uiState.showHiddenAppsInDrawer) },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppCategory.entries.forEach { category ->
                val selected = category == uiState.selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category.labelTr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = visualConfig.primaryAccent.copy(alpha = 0.35f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.testTag("category_chip_${category.name.lowercase()}"),
                )
            }
        }

        if (filteredApps.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Text(
                    text = "Bu kategoride yüklü uygulama bulunamadı.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(uiState.preferences.gridColumns.coerceIn(3, 7)),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filteredApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                    AppTileItem(
                        app = app,
                        appRepository = appRepository,
                        iconSize = uiState.preferences.iconSizeDp.dp,
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) },
                    )
                }
            }
        }
    }
}

@Composable
fun FavoritesWorkspace(
    uiState: ErdLauncherUiState,
    appRepository: AndroidPackageAppRepository,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Favori Uygulamalar (${uiState.favoriteApps.size})",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (uiState.favoriteApps.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Herhangi bir uygulamaya uzun basarak favorilere ekleyebilirsiniz.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(uiState.preferences.gridColumns.coerceIn(3, 7)),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(uiState.favoriteApps, key = { it.packageName }) { app ->
                    AppTileItem(
                        app = app,
                        appRepository = appRepository,
                        iconSize = uiState.preferences.iconSizeDp.dp,
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) },
                    )
                }
            }
        }
    }
}

@Composable
fun RecentAppsWorkspace(
    uiState: ErdLauncherUiState,
    appRepository: AndroidPackageAppRepository,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Son Kullanılanlar (${uiState.recentApps.size})",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (uiState.recentApps.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = LocalErdVisualConfig.current.secondaryAccent,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ERD Launcher üzerinden uygulama açtığınızda burada listelenir.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(uiState.preferences.gridColumns.coerceIn(3, 7)),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(uiState.recentApps, key = { it.packageName }) { app ->
                    AppTileItem(
                        app = app,
                        appRepository = appRepository,
                        iconSize = uiState.preferences.iconSizeDp.dp,
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallGlassActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val visualConfig = LocalErdVisualConfig.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (highlighted) visualConfig.primaryAccent.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) Color.White else visualConfig.secondaryAccent,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
