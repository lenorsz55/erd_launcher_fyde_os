package com.example.presentation.home

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.core.common.SystemIntentHelper
import com.example.core.theme.ErdPalette
import com.example.core.theme.LocalErdVisualConfig
import com.example.data.applications.AndroidPackageAppRepository
import com.example.data.weather.CityResultDto
import com.example.domain.models.AppFolder
import com.example.domain.models.AppInfo
import com.example.domain.models.LauncherWidgetType
import com.example.presentation.common.AppTileItem

@Composable
fun AppContextMenuDialog(
    app: AppInfo,
    folders: List<AppFolder>,
    appRepository: AndroidPackageAppRepository,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePinned: () -> Unit,
    onToggleHidden: () -> Unit,
    onMoveToFolder: (String?) -> Unit,
    onCreateFolderWithApp: (String) -> Unit,
) {
    var newFolderName by remember { mutableStateOf("") }
    var showFolderInput by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = app.label) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${app.category.labelTr} • ${app.packageName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp),
                )

                DialogActionRow(
                    icon = Icons.Rounded.OpenInNew,
                    label = "Uygulamayı Başlat",
                    onClick = {
                        onLaunch()
                        onDismiss()
                    },
                )
                DialogActionRow(
                    icon = Icons.Rounded.Star,
                    label = if (app.isFavorite) "Favorilerden Çıkar" else "Favorilere Ekle",
                    onClick = {
                        onToggleFavorite()
                        onDismiss()
                    },
                )
                DialogActionRow(
                    icon = Icons.Rounded.PushPin,
                    label = if (app.isPinnedToHome) "Ana Ekrandan Kaldır" else "Ana Ekrana Ekle",
                    onClick = {
                        onTogglePinned()
                        onDismiss()
                    },
                )
                DialogActionRow(
                    icon = Icons.Rounded.CreateNewFolder,
                    label = "Klasöre Taşı / Yeni Klasör",
                    onClick = { showFolderInput = !showFolderInput },
                )

                if (showFolderInput) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 6.dp),
                    ) {
                        folders.forEach { folder ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onMoveToFolder(folder.id)
                                        onDismiss()
                                    }
                                    .padding(8.dp),
                            ) {
                                Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(folder.name)
                            }
                        }
                        if (app.folderId != null) {
                            TextButton(
                                onClick = {
                                    onMoveToFolder(null)
                                    onDismiss()
                                }
                            ) {
                                Text("Klasörden Çıkar")
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedTextField(
                                value = newFolderName,
                                onValueChange = { newFolderName = it },
                                placeholder = { Text("Yeni klasör adı") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = {
                                    if (newFolderName.isNotBlank()) {
                                        onCreateFolderWithApp(newFolderName)
                                        onDismiss()
                                    }
                                }
                            ) {
                                Text("Oluştur")
                            }
                        }
                    }
                }

                DialogActionRow(
                    icon = Icons.Rounded.VisibilityOff,
                    label = if (app.isHidden) "Gizlemeyi Kaldır" else "Uygulamayı Gizle",
                    onClick = {
                        onToggleHidden()
                        onDismiss()
                    },
                )
                DialogActionRow(
                    icon = Icons.Rounded.Info,
                    label = "Uygulama Bilgisi",
                    onClick = {
                        appRepository.openAppInfo(app.packageName)
                        onDismiss()
                    },
                )
                if (!app.isSystemApp) {
                    DialogActionRow(
                        icon = Icons.Rounded.Delete,
                        label = "Kaldır",
                        tint = ErdPalette.ErrorCoral,
                        onClick = {
                            appRepository.requestUninstallApp(app.packageName)
                            onDismiss()
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Kapat") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FolderContentDialog(
    folder: AppFolder,
    allApps: List<AppInfo>,
    appRepository: AndroidPackageAppRepository,
    onDismiss: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLongClickApp: (AppInfo) -> Unit,
    onDeleteFolder: () -> Unit,
) {
    val folderApps = remember(folder, allApps) {
        allApps.filter { it.packageName in folder.appPackages }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = folder.name) },
        text = {
            if (folderApps.isEmpty()) {
                Text("Bu klasörde henüz uygulama yok. Uygulama ikonlarına uzun basarak klasöre taşıyabilirsiniz.")
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 320.dp),
                ) {
                    folderApps.forEach { app ->
                        AppTileItem(
                            app = app,
                            appRepository = appRepository,
                            iconSize = 48.dp,
                            onClick = {
                                onLaunchApp(app)
                                onDismiss()
                            },
                            onLongClick = { onLongClickApp(app) },
                            modifier = Modifier.width(74.dp),
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDeleteFolder) {
                Text("Klasörü Sil", color = ErdPalette.ErrorCoral)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tamam") }
        },
    )
}

@Composable
fun AddWidgetDialog(
    onDismiss: () -> Unit,
    onAddBuiltInWidget: (LauncherWidgetType) -> Unit,
    onPickAndroidSystemWidget: () -> Unit,
) {
    val visualConfig = LocalErdVisualConfig.current
    val builtInTypes = listOf(
        LauncherWidgetType.CLOCK,
        LauncherWidgetType.CALENDAR,
        LauncherWidgetType.WEATHER,
        LauncherWidgetType.BATTERY,
        LauncherWidgetType.SYSTEM_INFO,
        LauncherWidgetType.NOTES,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Masaüstü Widget Ekle") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "ERD Dahili Widget'ları",
                    style = MaterialTheme.typography.labelMedium,
                    color = visualConfig.secondaryAccent,
                )
                builtInTypes.forEach { type ->
                    DialogActionRow(
                        icon = Icons.Rounded.Add,
                        label = type.labelTr,
                        onClick = { onAddBuiltInWidget(type) },
                    )
                }

                Button(
                    onClick = onPickAndroidSystemWidget,
                    colors = ButtonDefaults.buttonColors(containerColor = visualConfig.primaryAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Android Sistem Widget'ı Seç (AppWidgetHost)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        },
    )
}

@Composable
fun WeatherCityPickerDialog(
    currentCity: String,
    searchResults: List<CityResultDto>,
    onSearchQuery: (String) -> Unit,
    onSelectCity: (CityResultDto) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onUseDeviceLocation()
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hava Durumu Konumu ($currentCity)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        onSearchQuery(it)
                    },
                    placeholder = { Text("Şehir ara (ör. Ankara, İzmir)...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedButton(
                    onClick = {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cihaz Konumunu Kullan")
                }

                Column(
                    modifier = Modifier.heightIn(max = 200.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    searchResults.forEach { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectCity(city) }
                                .padding(10.dp),
                        ) {
                            Text(
                                text = listOfNotNull(city.name, city.country).joinToString(", "),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Kapat") }
        },
    )
}

@Composable
fun NotificationCenterDialog(
    uiState: ErdLauncherUiState,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bildirim & Durum Özeti") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (uiState.isDefaultLauncher) {
                        "• ERD Launcher şu anda varsayılan ana ekran uygulaması."
                    } else {
                        "• ERD Launcher henüz varsayılan HOME uygulaması olarak seçilmedi."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "• Pil: %${uiState.systemStatus.batteryLevel} (${if (uiState.systemStatus.isCharging) "Şarj oluyor" else "Pil gücü"})",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "• Ağ: ${if (uiState.systemStatus.wifiConnected) "Wi-Fi bağlı" else "Wi-Fi bağlı değil"} • Bluetooth: ${if (uiState.systemStatus.bluetoothEnabled) "Açık" else "Kapalı"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "• Hava Durumu: ${uiState.weatherState.cityName} — ${uiState.weatherState.temperatureCelsius?.let { "$it°C, " } ?: ""}${uiState.weatherState.conditionLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!uiState.isDefaultLauncher) {
                    Button(
                        onClick = {
                            SystemIntentHelper.openHomeSettings(context)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Varsayılan Launcher Yap")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tamam") }
        },
    )
}

@Composable
fun StandbyLockOverlay(
    currentTime: String,
    currentDate: String,
    onWakeUp: () -> Unit,
) {
    val context = LocalContext.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF0040714))
            .clickable(onClick = onWakeUp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Bekleme Modu",
                tint = ErdPalette.ElectricBlue,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = currentTime,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
            )
            Text(
                text = currentDate,
                style = MaterialTheme.typography.titleMedium,
                color = ErdPalette.TextSecondaryDark,
            )
            Text(
                text = "Uyanmak için ekrana dokunun",
                style = MaterialTheme.typography.bodyMedium,
                color = ErdPalette.TextMutedDark,
            )
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(
                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) {
                    }
                },
            ) {
                Text("Sistem Ekran Kilidi (Erişilebilirlik Ayarları)")
            }
        }
    }
}

@Composable
private fun DialogActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}
