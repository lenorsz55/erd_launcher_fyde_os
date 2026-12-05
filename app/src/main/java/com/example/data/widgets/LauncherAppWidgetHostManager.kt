package com.example.data.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.data.local.LauncherContentDao
import com.example.data.local.LauncherNoteEntity
import com.example.data.local.WidgetPlacementEntity
import com.example.domain.models.LauncherWidgetPlacement
import com.example.domain.models.LauncherWidgetType
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LauncherAppWidgetHostManager(
    private val context: Context,
    private val contentDao: LauncherContentDao,
) : WidgetHostContract {

    companion object {
        const val APP_WIDGET_HOST_ID = 1024
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetHost: AppWidgetHost = AppWidgetHost(context.applicationContext, APP_WIDGET_HOST_ID)

    init {
        scope.launch {
            if (contentDao.widgetCount() == 0) {
                seedDefaultWidgets()
            }
        }
    }

    fun startListening() {
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
        }
    }

    fun stopListening() {
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
        }
    }

    fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deallocateWidgetId(appWidgetId: Int) {
        try {
            appWidgetHost.deleteAppWidgetId(appWidgetId)
        } catch (_: Exception) {
        }
    }

    fun createPickWidgetIntent(appWidgetId: Int): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
    }

    fun getProviderInfo(appWidgetId: Int): AppWidgetProviderInfo? =
        appWidgetManager.getAppWidgetInfo(appWidgetId)

    fun createHostView(context: Context, appWidgetId: Int): AppWidgetHostView? {
        val info = appWidgetManager.getAppWidgetInfo(appWidgetId) ?: return null
        return appWidgetHost.createView(context, appWidgetId, info).apply {
            setAppWidget(appWidgetId, info)
            updateAppWidgetSize(Bundle(), 200, 120, 360, 240)
        }
    }

    override val placedWidgets: Flow<List<LauncherWidgetPlacement>> =
        contentDao.observeWidgets().map { list ->
            list.map { entity ->
                LauncherWidgetPlacement(
                    id = entity.id,
                    type = LauncherWidgetType.entries.firstOrNull { it.name == entity.typeName }
                        ?: LauncherWidgetType.CLOCK,
                    appWidgetId = entity.appWidgetId,
                    columnSpan = entity.columnSpan,
                    rowSpan = entity.rowSpan,
                    pageIndex = entity.pageIndex,
                )
            }
        }

    val notesFlow: Flow<List<LauncherNoteEntity>> = contentDao.observeNotes()

    override suspend fun addWidget(placement: LauncherWidgetPlacement) = withContext(Dispatchers.IO) {
        val count = contentDao.widgetCount()
        contentDao.upsertWidget(
            WidgetPlacementEntity(
                id = placement.id,
                typeName = placement.type.name,
                appWidgetId = placement.appWidgetId,
                columnSpan = placement.columnSpan,
                rowSpan = placement.rowSpan,
                pageIndex = placement.pageIndex,
                sortOrder = count,
            )
        )
    }

    suspend fun resizeWidget(widgetId: String, columnSpan: Int, rowSpan: Int) =
        withContext(Dispatchers.IO) {
            val currentList = placedWidgets
            // Direct update via upsert by preserving current entity fields
            contentDao.observeWidgets().collectOnce { entities ->
                val target = entities.firstOrNull { it.id == widgetId } ?: return@collectOnce
                contentDao.upsertWidget(
                    target.copy(
                        columnSpan = columnSpan.coerceIn(1, 2),
                        rowSpan = rowSpan.coerceIn(1, 2),
                    )
                )
            }
        }

    suspend fun swapWidgetOrder(idA: String, idB: String) = withContext(Dispatchers.IO) {
        contentDao.observeWidgets().collectOnce { entities ->
            val mutable = entities.toMutableList()
            val idxA = mutable.indexOfFirst { it.id == idA }
            val idxB = mutable.indexOfFirst { it.id == idB }
            if (idxA >= 0 && idxB >= 0) {
                val itemA = mutable[idxA]
                val itemB = mutable[idxB]
                contentDao.upsertWidget(itemA.copy(sortOrder = idxB))
                contentDao.upsertWidget(itemB.copy(sortOrder = idxA))
            }
        }
    }

    override suspend fun removeWidget(widgetId: String) = withContext(Dispatchers.IO) {
        contentDao.observeWidgets().collectOnce { entities ->
            val target = entities.firstOrNull { it.id == widgetId }
            if (target?.appWidgetId != null) {
                deallocateWidgetId(target.appWidgetId)
            }
            contentDao.deleteWidget(widgetId)
        }
    }

    suspend fun saveNote(title: String, content: String, existingId: Int = 0) =
        withContext(Dispatchers.IO) {
            contentDao.upsertNote(
                LauncherNoteEntity(
                    id = existingId,
                    title = title.trim().ifEmpty { "Hızlı Not" },
                    content = content.trim(),
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }

    suspend fun deleteNote(noteId: Int) = withContext(Dispatchers.IO) {
        contentDao.deleteNote(noteId)
    }

    private suspend fun seedDefaultWidgets() {
        val defaults = listOf(
            WidgetPlacementEntity(
                id = UUID.randomUUID().toString(),
                typeName = LauncherWidgetType.CLOCK.name,
                columnSpan = 1,
                rowSpan = 1,
                pageIndex = 0,
                sortOrder = 0,
            ),
            WidgetPlacementEntity(
                id = UUID.randomUUID().toString(),
                typeName = LauncherWidgetType.WEATHER.name,
                columnSpan = 1,
                rowSpan = 1,
                pageIndex = 0,
                sortOrder = 1,
            ),
            WidgetPlacementEntity(
                id = UUID.randomUUID().toString(),
                typeName = LauncherWidgetType.SYSTEM_INFO.name,
                columnSpan = 2,
                rowSpan = 1,
                pageIndex = 0,
                sortOrder = 2,
            ),
            WidgetPlacementEntity(
                id = UUID.randomUUID().toString(),
                typeName = LauncherWidgetType.NOTES.name,
                columnSpan = 2,
                rowSpan = 1,
                pageIndex = 1,
                sortOrder = 3,
            ),
        )
        defaults.forEach { contentDao.upsertWidget(it) }
    }

    private suspend fun <T> Flow<T>.collectOnce(block: suspend (T) -> Unit) {
        val value = firstOrNull()
        if (value != null) {
            block(value)
        }
    }
}
