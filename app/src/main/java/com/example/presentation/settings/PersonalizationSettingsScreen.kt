package com.example.presentation.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.common.SystemIntentHelper
import com.example.core.theme.ErdPalette
import com.example.core.theme.GlassSurface
import com.example.core.theme.LocalErdVisualConfig
import com.example.domain.models.AnimationSpeed
import com.example.domain.models.ThemeAccentPreset
import com.example.domain.models.WallpaperPreset
import com.example.presentation.home.ErdLauncherUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalizationSettingsScreen(
    uiState: ErdLauncherUiState,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onCustomWallpaperPicked: (Uri) -> Unit,
    onSelectAccent: (ThemeAccentPreset) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onIconSizeChange: (Int) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onAnimationSpeedChange: (AnimationSpeed) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onToggleShowDock: (Boolean) -> Unit,
    onDockMaxItemsChange: (Int) -> Unit,
    onOpenAddWidget: () -> Unit,
    onUnhideApp: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val visualConfig = LocalErdVisualConfig.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onCustomWallpaperPicked(uri)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = "ERD Launcher Kişiselleştirme & Ayarlar",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        // Default Launcher Card
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, highlighted = true) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (uiState.isDefaultLauncher) "Varsayılan Ana Ekran: ERD Launcher" else "Varsayılan Ana Ekran Ayarlı Değil",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "ERD Technology • v1.0 • Hızlı • Güvenli • Özgür",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = { SystemIntentHelper.openHomeSettings(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = visualConfig.primaryAccent),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_default_home_button"),
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Seç")
                    }
                }
            }
        }

        // Wallpapers & Theme
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Duvar Kâğıdı & Tema",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WallpaperPreset.entries
                            .filter { it != WallpaperPreset.CUSTOM_PHOTO }
                            .forEach { preset ->
                                FilterChip(
                                    selected = prefs.wallpaperPreset == preset,
                                    onClick = { onSelectWallpaper(preset) },
                                    label = { Text(preset.title) },
                                )
                            }
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pick_custom_wallpaper_button"),
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Galeriden Duvar Kâğıdı Seç")
                    }

                    Text(
                        text = "Vurgu Rengi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeAccentPreset.entries.forEach { accent ->
                            FilterChip(
                                selected = prefs.accentPreset == accent,
                                onClick = { onSelectAccent(accent) },
                                label = { Text(accent.title) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (prefs.darkMode) "Koyu Mod Aktif" else "Açık Mod Aktif",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Switch(
                            checked = prefs.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("dark_mode_switch"),
                        )
                    }
                }
            }
        }

        // Grid, Icons, Glass Transparency, Font & Animation
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Görünüm, Izgara & Animasyonlar",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        text = "İkon Boyutu: ${prefs.iconSizeDp} dp",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Slider(
                        value = prefs.iconSizeDp.toFloat(),
                        onValueChange = { onIconSizeChange(it.roundToInt()) },
                        valueRange = 40f..72f,
                        modifier = Modifier.testTag("icon_size_slider"),
                    )

                    Text(
                        text = "Uygulama Izgarası: ${prefs.gridColumns} sütun",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (3..7).forEach { cols ->
                            FilterChip(
                                selected = prefs.gridColumns == cols,
                                onClick = { onGridColumnsChange(cols) },
                                label = { Text("$cols Sütun") },
                            )
                        }
                    }

                    Text(
                        text = "Panel Şeffaflığı: ${(prefs.panelTransparency * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Slider(
                        value = prefs.panelTransparency,
                        onValueChange = onTransparencyChange,
                        valueRange = 0.30f..0.92f,
                        modifier = Modifier.testTag("panel_transparency_slider"),
                    )

                    Text(
                        text = "Yazı Boyutu Ölçeği: ${String.format("%.2fx", prefs.fontScale)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Slider(
                        value = prefs.fontScale,
                        onValueChange = onFontScaleChange,
                        valueRange = 0.85f..1.25f,
                        modifier = Modifier.testTag("font_scale_slider"),
                    )

                    Text(
                        text = "Animasyon Hızı",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AnimationSpeed.entries.forEach { speed ->
                            FilterChip(
                                selected = prefs.animationSpeed == speed,
                                onClick = { onAnimationSpeedChange(speed) },
                                label = { Text(speed.title) },
                            )
                        }
                    }
                }
            }
        }

        // Dock & Widgets
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Dock & Widget Düzenleme",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Alt Favori Dock Çubuğu",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Switch(
                            checked = prefs.showDock,
                            onCheckedChange = onToggleShowDock,
                        )
                    }
                    if (prefs.showDock) {
                        Text(
                            text = "Maksimum Dock Öğesi: ${prefs.dockMaxItems}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4, 5, 6, 7, 8).forEach { count ->
                                FilterChip(
                                    selected = prefs.dockMaxItems == count,
                                    onClick = { onDockMaxItemsChange(count) },
                                    label = { Text("$count") },
                                )
                            }
                        }
                    }
                    Button(
                        onClick = onOpenAddWidget,
                        colors = ButtonDefaults.buttonColors(containerColor = visualConfig.primaryAccent),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Widget Ekle / Yönet")
                    }
                }
            }
        }

        // Hidden Apps
        if (uiState.hiddenApps.isNotEmpty()) {
            item {
                GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Gizli Uygulamalar (${uiState.hiddenApps.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        uiState.hiddenApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .clickable { onUnhideApp(app.packageName) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = "Göster",
                                        tint = ErdPalette.ElectricBlue,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Göster", color = ErdPalette.ElectricBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        // System Settings Shortcuts
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Android Sistem Ayarları",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(onClick = { SystemIntentHelper.openWifiSettings(context) }) {
                            Icon(Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Wi-Fi")
                        }
                        OutlinedButton(onClick = { SystemIntentHelper.openBluetoothSettings(context) }) {
                            Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bluetooth")
                        }
                        OutlinedButton(onClick = { SystemIntentHelper.openSoundSettings(context) }) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ses")
                        }
                        OutlinedButton(onClick = { SystemIntentHelper.openDisplaySettings(context) }) {
                            Icon(Icons.Rounded.Brightness6, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekran")
                        }
                        OutlinedButton(onClick = { SystemIntentHelper.openBatterySettings(context) }) {
                            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pil")
                        }
                        OutlinedButton(onClick = { SystemIntentHelper.openStorageSettings(context) }) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Depolama")
                        }
                        OutlinedButton(onClick = { SystemIntentHelper.openSystemSettings(context) }) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sistem")
                        }
                    }
                }
            }
        }
    }
}
