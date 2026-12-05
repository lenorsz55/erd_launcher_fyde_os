package com.example.domain.models

enum class LauncherWidgetType(val labelTr: String) {
    CLOCK("Saat"),
    CALENDAR("Takvim"),
    WEATHER("Hava Durumu"),
    BATTERY("Pil Durumu"),
    SYSTEM_INFO("Sistem Bilgileri"),
    NOTES("Notlar"),
    APP_WIDGET_HOST("Android Sistem Widget'ı"),
}

data class LauncherWidgetPlacement(
    val id: String,
    val type: LauncherWidgetType,
    val appWidgetId: Int? = null,
    val columnSpan: Int = 2,
    val rowSpan: Int = 1,
    val pageIndex: Int = 0,
)
