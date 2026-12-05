package com.example.data.applications

import com.example.domain.models.AppInfo
import kotlinx.coroutines.flow.Flow

/**
 * Contract for Stage 3 real PackageManager application discovery & management.
 */
interface AppRepository {
    fun observeInstalledApps(): Flow<List<AppInfo>>
    suspend fun refreshInstalledApps()
    suspend fun launchApp(packageName: String, activityName: String): Boolean
    suspend fun toggleFavorite(packageName: String)
    suspend fun toggleHidden(packageName: String)
}
