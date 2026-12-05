package com.example.data.settings

import com.example.domain.models.LauncherPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Contract for Stage 6 DataStore persistent launcher customization.
 */
interface PreferencesRepository {
    val preferencesFlow: Flow<LauncherPreferences>
    suspend fun updatePreferences(transform: (LauncherPreferences) -> LauncherPreferences)
}
