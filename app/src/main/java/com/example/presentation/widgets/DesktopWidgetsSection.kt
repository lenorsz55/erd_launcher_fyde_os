package com.example.presentation.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.common.SystemIntentHelper
import com.example.core.theme.ErdPalette
import com.example.core.theme.GlassSurface
import com.example.core.theme.LocalErdVisualConfig
import com.example.data.local.LauncherNoteEntity
import com.example.data.widgets.LauncherAppWidgetHostManager
import com.example.domain.models.LauncherWidgetPlacement
import com.example.domain.models.LauncherWidgetType
import com.example.presentation.home.ErdLauncherUiState
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DesktopWidgetCard(
    placement: LauncherWidgetPlacement,
    index: Int,
    totalCount: Int,
    editMode: Boolean,
    uiState: ErdLauncherUiState,
    widgetHostManager: LauncherAppWidgetHostManager,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onCycleSize: () -> Unit,
    onRemove: () -> Unit,
    onSaveNote: (String, String, Int) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualConfig = LocalErdVisualConfig.current
    val minHeight = if (placement.rowSpan >= 2) 196.dp else 118.dp

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        cornerRadius = 18.dp,
        highlighted = editMode,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (editMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${placement.type.labelTr} (${placement.columnSpan}x${placement.rowSpan})",
                        style = MaterialTheme.typography.labelMedium,
                        color = visualConfig.secondaryAccent,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (index > 0) {
                            IconButton(
                                onClick = onMoveUp,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Yukarı Taşı",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (index < totalCount - 1) {
                            IconButton(
                                onClick = onMoveDown,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "Aşağı Taşı",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = onCycleSize,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AspectRatio,
                                contentDescription = "Boyutlandır",
                                tint = visualConfig.secondaryAccent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Widget'ı Kaldır",
                                tint = ErdPalette.ErrorCoral,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(minHeight),
            ) {
                when (placement.type) {
                    LauncherWidgetType.CLOCK -> ClockWidgetContent(uiState)
                    LauncherWidgetType.CALENDAR -> CalendarWidgetContent()
                    LauncherWidgetType.WEATHER -> WeatherWidgetContent(uiState, onOpenCityPicker)
                    LauncherWidgetType.BATTERY -> BatteryWidgetContent(uiState)
                    LauncherWidgetType.SYSTEM_INFO -> SystemInfoWidgetContent(uiState)
                    LauncherWidgetType.NOTES -> NotesWidgetContent(
                        notes = uiState.notes,
                        onSaveNote = onSaveNote,
                        onDeleteNote = onDeleteNote,
                    )
                    LauncherWidgetType.APP_WIDGET_HOST -> {
                        val widgetId = placement.appWidgetId
                        if (widgetId != null) {
                            AndroidSystemWidgetContent(
                                appWidgetId = widgetId,
                                hostManager = widgetHostManager,
                            )
                        } else {
                            Text(
                                text = "Sistem widget bağlantısı bulunamadı.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErdPalette.ErrorCoral,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockWidgetContent(uiState: ErdLauncherUiState) {
    val visualConfig = LocalErdVisualConfig.current
    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = visualConfig.secondaryAccent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Saat",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = uiState.currentTime,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = uiState.currentDate,
            style = MaterialTheme.typography.bodyMedium,
            color = visualConfig.secondaryAccent,
        )
    }
}

@Composable
private fun CalendarWidgetContent() {
    val today = remember { LocalDate.now() }
    val trLocale = remember { Locale("tr", "TR") }
    val monthName = today.month.getDisplayName(TextStyle.FULL, trLocale)
        .replaceFirstChar { it.uppercase(trLocale) }
    val visualConfig = LocalErdVisualConfig.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = visualConfig.primaryAccent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "$monthName ${today.year}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (-2..3).forEach { offset ->
                val date = today.plusDays(offset.toLong())
                val isToday = offset == 0
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isToday) visualConfig.primaryAccent.copy(alpha = 0.35f)
                            else Color.Transparent
                        )
                        .border(
                            width = if (isToday) 1.dp else 0.dp,
                            color = if (isToday) visualConfig.primaryAccent else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .padding(vertical = 6.dp),
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, trLocale),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherWidgetContent(
    uiState: ErdLauncherUiState,
    onOpenCityPicker: () -> Unit,
) {
    val weather = uiState.weatherState
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenCityPicker),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Cloud,
                contentDescription = null,
                tint = ErdPalette.ElectricBlue,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = weather.cityName,
                style = MaterialTheme.typography.labelMedium,
                color = ErdPalette.ElectricBlue,
            )
        }
        Text(
            text = weather.temperatureCelsius?.let { "$it°C" } ?: "--°C",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = weather.conditionLabel + (weather.windKmh?.let { " • Rüzgar $it km/s" } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BatteryWidgetContent(uiState: ErdLauncherUiState) {
    val context = LocalContext.current
    val status = uiState.systemStatus
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { SystemIntentHelper.openBatterySettings(context) },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.BatteryChargingFull,
                contentDescription = null,
                tint = ErdPalette.SuccessMint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Pil Durumu",
                style = MaterialTheme.typography.labelMedium,
                color = ErdPalette.SuccessMint,
            )
        }
        Text(
            text = "${status.batteryLevel}%",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = if (status.isCharging) "Şarj oluyor • Güç ayarları için dokun" else "Pil kullanımı • Ayarlar için dokun",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SystemInfoWidgetContent(uiState: ErdLauncherUiState) {
    val status = uiState.systemStatus
    val visualConfig = LocalErdVisualConfig.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = null,
                tint = visualConfig.primaryAccent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "${status.deviceModel} • ${status.androidVersion}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = "RAM: ${status.ramUsedMb} / ${status.ramTotalMb} MB",
            style = MaterialTheme.typography.bodyMedium,
            color = visualConfig.secondaryAccent,
        )
        Text(
            text = String.format(
                "Depolama: %.1f / %.1f GB • Wi-Fi: %s",
                status.storageUsedGb,
                status.storageTotalGb,
                if (status.wifiConnected) "Bağlı" else "Kapalı",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NotesWidgetContent(
    notes: List<LauncherNoteEntity>,
    onSaveNote: (String, String, Int) -> Unit,
    onDeleteNote: (Int) -> Unit,
) {
    var noteDraft by remember { mutableStateOf("") }
    val visualConfig = LocalErdVisualConfig.current

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditNote,
                    contentDescription = null,
                    tint = visualConfig.primaryAccent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Masaüstü Notları",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (noteDraft.isNotBlank()) {
                Button(
                    onClick = {
                        onSaveNote("Not", noteDraft, 0)
                        noteDraft = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = visualConfig.primaryAccent),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kaydet")
                }
            }
        }

        OutlinedTextField(
            value = noteDraft,
            onValueChange = { noteDraft = it },
            placeholder = { Text("Hızlı not ekle...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("widget_note_input"),
        )

        notes.take(2).forEach { note ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                IconButton(
                    onClick = { onDeleteNote(note.id) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Notu Sil",
                        tint = ErdPalette.ErrorCoral,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AndroidSystemWidgetContent(
    appWidgetId: Int,
    hostManager: LauncherAppWidgetHostManager,
) {
    val context = LocalContext.current
    val hostView = remember(appWidgetId) {
        hostManager.createHostView(context, appWidgetId)
    }

    if (hostView != null) {
        AndroidView(
            factory = { hostView },
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
        )
    } else {
        Text(
            text = "Android widget yüklenemedi (#$appWidgetId).",
            style = MaterialTheme.typography.bodyMedium,
            color = ErdPalette.TextMutedDark,
        )
    }
}
