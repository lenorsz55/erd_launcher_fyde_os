package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_user_meta")
data class AppUserMetaEntity(
    @PrimaryKey val packageName: String,
    val isFavorite: Boolean = false,
    val isPinnedToHome: Boolean = false,
    val isHidden: Boolean = false,
    val folderId: String? = null,
    val lastLaunchedEpochMs: Long = 0L,
    val sortOrder: Int = 0,
)

@Entity(tableName = "app_folders")
data class AppFolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "launcher_notes")
data class LauncherNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "widget_placements")
data class WidgetPlacementEntity(
    @PrimaryKey val id: String,
    val typeName: String,
    val appWidgetId: Int? = null,
    val columnSpan: Int = 2,
    val rowSpan: Int = 1,
    val pageIndex: Int = 0,
    val sortOrder: Int = 0,
)

@Entity(tableName = "saved_file_bookmarks")
data class SavedFileBookmarkEntity(
    @PrimaryKey val uriString: String,
    val displayName: String,
    val mimeType: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Dao
interface AppMetaDao {
    @Query("SELECT * FROM app_user_meta")
    fun observeAllMeta(): Flow<List<AppUserMetaEntity>>

    @Query("SELECT * FROM app_user_meta WHERE packageName = :packageName LIMIT 1")
    suspend fun getMeta(packageName: String): AppUserMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: AppUserMetaEntity)

    @Query("SELECT * FROM app_folders ORDER BY createdAt ASC")
    fun observeFolders(): Flow<List<AppFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: AppFolderEntity)

    @Query("DELETE FROM app_folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: String)

    @Query("UPDATE app_user_meta SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolderFromApps(folderId: String)
}

@Dao
interface LauncherContentDao {
    @Query("SELECT * FROM launcher_notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<LauncherNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: LauncherNoteEntity)

    @Query("DELETE FROM launcher_notes WHERE id = :id")
    suspend fun deleteNote(id: Int)

    @Query("SELECT * FROM widget_placements ORDER BY pageIndex ASC, sortOrder ASC")
    fun observeWidgets(): Flow<List<WidgetPlacementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWidget(widget: WidgetPlacementEntity)

    @Query("DELETE FROM widget_placements WHERE id = :widgetId")
    suspend fun deleteWidget(widgetId: String)

    @Query("SELECT COUNT(*) FROM widget_placements")
    suspend fun widgetCount(): Int

    @Query("SELECT * FROM saved_file_bookmarks ORDER BY addedAt DESC")
    fun observeFileBookmarks(): Flow<List<SavedFileBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFileBookmark(file: SavedFileBookmarkEntity)

    @Query("DELETE FROM saved_file_bookmarks WHERE uriString = :uriString")
    suspend fun deleteFileBookmark(uriString: String)
}

@Database(
    entities = [
        AppUserMetaEntity::class,
        AppFolderEntity::class,
        LauncherNoteEntity::class,
        WidgetPlacementEntity::class,
        SavedFileBookmarkEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ErdLauncherDatabase : RoomDatabase() {
    abstract fun appMetaDao(): AppMetaDao
    abstract fun launcherContentDao(): LauncherContentDao
}
