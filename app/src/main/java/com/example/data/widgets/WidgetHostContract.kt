package com.example.data.widgets

import com.example.domain.models.LauncherWidgetPlacement
import kotlinx.coroutines.flow.Flow

/**
 * Contract for Stage 5 Android AppWidgetHost & built-in desktop widgets.
 */
interface WidgetHostContract {
    val placedWidgets: Flow<List<LauncherWidgetPlacement>>
    suspend fun addWidget(placement: LauncherWidgetPlacement)
    suspend fun removeWidget(widgetId: String)
}
