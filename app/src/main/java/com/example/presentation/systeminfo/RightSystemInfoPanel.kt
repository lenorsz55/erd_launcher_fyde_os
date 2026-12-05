package com.example.presentation.systeminfo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.SystemIntentHelper
import com.example.core.theme.ErdPalette
import com.example.core.theme.GlassSurface
import com.example.core.theme.LocalErdVisualConfig
import com.example.presentation.home.ErdLauncherUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RightSystemInfoPanel(
    uiState: ErdLauncherUiState,
    onRefreshWeather: () -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val visualConfig = LocalErdVisualConfig.current
    val status = uiState.systemStatus
    val weather = uiState.weatherState

    val ramFraction = if (status.ramTotalMb > 0L) {
        (status.ramUsedMb.toFloat() / status.ramTotalMb.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val storageFraction = if (status.storageTotalGb > 0f) {
        (status.storageUsedGb / status.storageTotalGb).coerceIn(0f, 1f)
    } else 0f

    GlassSurface(
        modifier = modifier,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Large Digital Clock & Date
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = uiState.currentTime,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = uiState.currentDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = visualConfig.secondaryAccent,
                )
            }

            // Weather Card
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenCityPicker)
                    .testTag("right_weather_card"),
                cornerRadius = 16.dp,
                highlighted = true,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cloud,
                            contentDescription = "Hava Durumu",
                            tint = ErdPalette.ElectricBlue,
                            modifier = Modifier.size(28.dp),
                        )
                        Column {
                            Text(
                                text = weather.temperatureCelsius?.let { "$it°C • ${weather.cityName}" }
                                    ?: weather.cityName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (weather.isLoading) "Güncelleniyor..." else weather.conditionLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }

                    IconButton(
                        onClick = onRefreshWeather,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Hava Durumunu Yenile",
                            tint = visualConfig.secondaryAccent,
                        )
                    }
                }
            }

            // Device Model & Android Version
            GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Smartphone,
                            contentDescription = null,
                            tint = visualConfig.primaryAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = status.deviceModel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = status.androidVersion,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    TelemetryBarRow(
                        icon = Icons.Rounded.Memory,
                        label = "RAM Kullanımı",
                        valueText = "${status.ramUsedMb} / ${status.ramTotalMb} MB",
                        progress = ramFraction,
                        tint = visualConfig.primaryAccent,
                    )

                    TelemetryBarRow(
                        icon = Icons.Rounded.Storage,
                        label = "Depolama",
                        valueText = String.format("%.1f / %.1f GB", status.storageUsedGb, status.storageTotalGb),
                        progress = storageFraction,
                        tint = ErdPalette.ElectricBlue,
                    )

                    TelemetryBarRow(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = if (status.isCharging) "Pil (Şarj Oluyor)" else "Pil Durumu",
                        valueText = "${status.batteryLevel}%",
                        progress = (status.batteryLevel / 100f).coerceIn(0f, 1f),
                        tint = ErdPalette.SuccessMint,
                    )
                }
            }

            // Quick Settings (Real Android System Screens)
            Text(
                text = "Hızlı Ayarlar",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                QuickSettingChip(
                    icon = Icons.Rounded.Wifi,
                    label = if (status.wifiConnected) "Wi-Fi Açık" else "Wi-Fi",
                    active = status.wifiConnected,
                    onClick = { SystemIntentHelper.openWifiSettings(context) },
                )
                QuickSettingChip(
                    icon = Icons.Rounded.Bluetooth,
                    label = if (status.bluetoothEnabled) "BT Açık" else "Bluetooth",
                    active = status.bluetoothEnabled,
                    onClick = { SystemIntentHelper.openBluetoothSettings(context) },
                )
                QuickSettingChip(
                    icon = Icons.Rounded.VolumeUp,
                    label = "Ses",
                    active = false,
                    onClick = { SystemIntentHelper.openSoundSettings(context) },
                )
                QuickSettingChip(
                    icon = Icons.Rounded.Brightness6,
                    label = "Ekran",
                    active = false,
                    onClick = { SystemIntentHelper.openDisplaySettings(context) },
                )
                QuickSettingChip(
                    icon = Icons.Rounded.BatteryChargingFull,
                    label = "Pil",
                    active = status.isCharging,
                    onClick = { SystemIntentHelper.openBatterySettings(context) },
                )
                QuickSettingChip(
                    icon = Icons.Rounded.Storage,
                    label = "Depolama",
                    active = false,
                    onClick = { SystemIntentHelper.openStorageSettings(context) },
                )
                QuickSettingChip(
                    icon = Icons.Rounded.Settings,
                    label = "Sistem",
                    active = false,
                    onClick = { SystemIntentHelper.openSystemSettings(context) },
                )
            }
        }
    }
}

@Composable
private fun TelemetryBarRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    progress: Float,
    tint: androidx.compose.ui.graphics.Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = tint,
            trackColor = tint.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun QuickSettingChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val visualConfig = LocalErdVisualConfig.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (active) visualConfig.primaryAccent.copy(alpha = 0.25f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("quick_setting_$label"),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) visualConfig.secondaryAccent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}
